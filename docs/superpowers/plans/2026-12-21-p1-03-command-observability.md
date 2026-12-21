# P1-03 · Command observability Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Record every WebDriver command of a UI scenario (shown only on failure) and add a one-JVM, sequential repetition harness (`-Prepeat`, `./run … --repeat N`).

**Architecture:** A `CommandLog` (`WebDriverListener`) is attached per scenario through Selenium's `EventFiringDecorator` in `UiSession`; the failure pipeline reads it and keeps using the raw driver. `RepeatScenario` (Surefire, `-Prepeat`) drives the JUnit Platform Launcher N times over the Cucumber engine, suffixing the session label and clearing the login cache per repetition.

**Tech Stack:** Java 21, Selenium 4.54 (`org.openqa.selenium.support.events`), Cucumber 8.1 on JUnit Platform 6.1, Jupiter + AssertJ, Maven Wrapper.

**Spec:** `docs/superpowers/specs/2026-12-21-p1-03-command-observability-design.md`

## Global Constraints

- Compiler `-Xlint:all -Werror`: no warning survives; justify any `@SuppressWarnings`.
- Comments, names, commit messages in English (`[R-LANG]`); Conventional Commits, no AI attribution (`[R-COMMIT]`).
- **No commit or push without the operator's express approval for it** (`[R-COMMITOK]`). Work on branch `feat/p1-03-command-observability`; the "Commit" steps below are prepared, then held until approval.
- 3 scenarios run in parallel: no static mutable state in the command log.
- Failure output only: last **50** lines; ring buffer cap **200** distinct (merged) lines.
- Password / `SAUCE_PASSWORD` never appear in any log line (`Sanitize.maskSecrets`, `***` for `type=password`).
- `[R-RUN]`: run one feature or one scenario on one browser; never the whole UI suite or 3 browsers unless the operator asks.
- Throwaway files are `zz-*` / `Zz*Steps.java` tagged `@zz`, deleted in the same task (`[R-SCRATCH]`).

## Review Focus

1. A wait that times out (500 ms polling, 10 s) must collapse into one line, not push real steps out of the last 50 → `CommandLogTest.shouldCollapseConsecutiveIdenticalEntries` (Task 2).
2. Diagnostics run after a failure (trace, DOM probe, page source, screenshot) must not appear in the command log → manual check in Task 3 step 6 + `FailureArtifacts` uses `rawDriver()`.
3. `--repeat` with no scenario title and no feature must refuse to run instead of repeating the whole UI suite → `RepeatPlanTest.shouldRefuseWithoutAFilter` (Task 4).
4. Two scenarios in parallel must never share log lines → `CommandLogTest.shouldKeepInstancesIsolated` (Task 2).
5. A failed repetition's Cucumber HTML must survive later green repetitions → `RepeatPlanTest.shouldWriteReportsPerRepetition` (Task 4).

---

### Task 1: Measure the decorator on the real browsers (gate)

**Files:**
- Create (then delete): `src/test/resources/features/zz-command-log.feature`, `src/test/java/io/github/kal9941/saucedemo/steps/ZzCommandLogSteps.java`

**Interfaces:**
- Consumes: `UiSession.driver()`, `BrowserEventRecorder`, `DomProbe`, `LoginPage`, `InventoryPage`.
- Produces: a go/no-go note (not code) recorded in `AGENTS.md` §4.2 in Task 5.

- [ ] **Step 1:** Write a `@ui @zz` scenario: log in as standard user, add one product, open the cart. Its steps wrap `ui.driver()` with `new EventFiringDecorator<>(WebDriver.class, new WebDriverListener() {})` and, on the decorated driver, check `instanceof` + one call each for `JavascriptExecutor`, `TakesScreenshot`, `HasBiDi`, `Interactive`, and that `ui.recorder()` still recorded at least one network event after the login.
- [ ] **Step 2:** Run it on each browser: `./mvnw test -Pui -Dbrowser=<chrome|firefox|edge> -Dcucumber.filter.tags=@zz -Dsession.label=zz-cmdlog`. Expected: PASS on all 3.
- [ ] **Step 3:** Overhead: run `cart.feature` 3× on chrome without and 3× with a throwaway decoration in `UiSession.start` (reverted right after); compare median wall time from the Surefire summary. Expected: slowdown ≤ 10 %.
- [ ] **Step 4:** Delete both zz files and revert any throwaway change; `git status --short` shows nothing of Task 1.
- [ ] **Step 5:** If any cast fails, BiDi stops recording, or slowdown > 10 %: **stop and ask the operator** (`[R-DIAG]`, fallback to propose: a property to disable the log). Otherwise record the measured numbers for Task 5.

### Task 2: `CommandLog` listener

**Files:**
- Create: `src/test/java/io/github/kal9941/saucedemo/diagnostics/CommandLog.java`
- Test: `src/test/java/io/github/kal9941/saucedemo/unit/CommandLogTest.java`

**Interfaces:**
- Produces:
  - `public final class CommandLog implements WebDriverListener`
  - `public static final int REPORTED = 50; static final int CAPACITY = 200;`
  - `public CommandLog()` and `public CommandLog(LongSupplier nanoClock)` (tests inject time)
  - `public void record(String command, String target, String args, long durationMs, String result)` — pure entry point; listener callbacks call it
  - `public List<String> lastLines()` — at most `REPORTED` rendered lines, oldest first
  - `public String render()` — `lastLines()` joined with `\n`
  - Line format: `#%03d +%dms %s %s%s %dms %s` → seq, offset from first record, command, target, ` ×N` when merged, total duration, result (`OK` or exception simple name). Args, when present, go after the target in quotes, masked.

- [ ] **Step 1: Write the failing tests** in `CommandLogTest` (Jupiter + AssertJ, `@DisplayName("Should …")`, clock = fake `LongSupplier`):
  - `shouldRenderOneLinePerCommand`: `record("click", "[data-test=\"login-button\"]", null, 38, "OK")` at +1234 ms → `lastLines()` equals `List.of("#001 +1234ms click [data-test=\"login-button\"] 38ms OK")` (offset measured from the log's creation).
  - `shouldCollapseConsecutiveIdenticalEntries`: 20× `record("findElement", "[data-test=\"checkout\"]", null, 500, "NoSuchElementException")` → one line ending `×20 10000ms NoSuchElementException`; a different command in between breaks the merge.
  - `shouldMaskSecrets`: `record("sendKeys", "#password", "secret_sauce", 5, "OK")` → line contains no `secret_sauce` (uses `Sanitize.maskSecrets`).
  - `shouldReportOnlyTheLast50OfAtMost200`: 250 distinct records → `lastLines()` has 50 lines, first is `#201`.
  - `shouldRenderErrorsBySimpleName`: result `"org.openqa.selenium.StaleElementReferenceException: stale…"` passed through the listener's `onError` path renders `StaleElementReferenceException`.
  - `shouldKeepInstancesIsolated`: two instances, records in one never appear in the other.
- [ ] **Step 2:** Run `./mvnw test -Punit -Dtest=CommandLogTest`. Expected: compilation FAIL (`CommandLog` missing).
- [ ] **Step 3: Implement `CommandLog`.** Listener callbacks used: `beforeAnyWebDriverCall` / `afterAnyWebDriverCall`, `beforeAnyWebElementCall` / `afterAnyWebElementCall`, `afterFindElement` / `afterFindElements` (remember element → `By` in a `WeakHashMap`, synchronized), `onError`. Duration = nanoClock delta between before/after, kept per thread (`ThreadLocal` start). Target for element calls = remembered `By` text, else the part after `->` of `element.toString()`. `sendKeys` into an element whose `type` is `password` → args `***`; read `type` from the **unwrapped** element (`WrapsElement`) so the check is not logged. Buffer = `ArrayDeque` capped at `CAPACITY`, synchronized.
- [ ] **Step 4:** Run `./mvnw test -Punit -Dtest=CommandLogTest`. Expected: 6 tests PASS.
- [ ] **Step 5: Commit (after operator approval):** `feat(diagnostics): add per-scenario WebDriver command log`.

### Task 3: Wire the log into the scenario and the failure artifacts

**Files:**
- Modify: `src/test/java/io/github/kal9941/saucedemo/context/UiSession.java`
- Modify: `src/test/java/io/github/kal9941/saucedemo/hooks/Hooks.java`
- Modify: `src/test/java/io/github/kal9941/saucedemo/diagnostics/FailureArtifacts.java`
- Test: `src/test/java/io/github/kal9941/saucedemo/unit/FailureLogFormatTest.java` (new)

**Interfaces:**
- Consumes: `CommandLog` (Task 2).
- Produces:
  - `UiSession.driver()` → decorated driver; `UiSession.rawDriver()` → undecorated; `UiSession.commands()` → `CommandLog`.
  - `FailureArtifacts.UiContext(WebDriver driver, BrowserEventRecorder recorder, CommandLog commands)` — `driver` is the **raw** driver.
  - Diagnosis JSON field `commands` (`List<String>`), `last-failure.log` block `Last commands:` after `Action:`, attachment `commands.log` (`text/plain`).

- [ ] **Step 1: Write the failing test** `FailureLogFormatTest.shouldListTheLastCommandsInTheLog`: a record map with `commands = List.of("#001 +0ms get https://www.saucedemo.com 120ms OK")` → `FailureArtifacts.format(record)` contains `"Last commands:\n  #001 +0ms get https://www.saucedemo.com 120ms OK"`; a record without `commands` has no `Last commands:` line.
- [ ] **Step 2:** Run `./mvnw test -Punit -Dtest=FailureLogFormatTest`. Expected: FAIL.
- [ ] **Step 3:** `UiSession.start`: raw driver → `BrowserEventRecorder.start(raw)` → `driver = new EventFiringDecorator<>(WebDriver.class, commands).decorate(raw)`; `quit()` quits the raw driver. `Hooks.recordFailure` builds `UiContext(ui.rawDriver(), ui.recorder(), ui.commands())`. `FailureArtifacts.record` adds `commands` (when the list is non-empty), attaches `commands.log`; `format` prints the block indented 2 spaces. If Task 1 found a cast that needs the raw driver elsewhere, route that call to `rawDriver()`.
- [ ] **Step 4:** Run `./mvnw test -Punit`. Expected: all unit tests PASS (38 + Task 2 + this one).
- [ ] **Step 5:** Run one feature: `./mvnw test -Pui -Dbrowser=chrome -Dcucumber.features=src/test/resources/features/ui/cart.feature`. Expected: 6 scenarios PASS, no `commands.log` produced.
- [ ] **Step 6:** Throwaway `zz-command-log-failure.feature` (`@ui @zz @authenticated`, waits for a `data-test` that does not exist). Run it on chrome. Expected: FAIL with `reports/failures/zz-cmdlog/last-failure.log` holding a `Last commands:` block whose last line is a collapsed `findElement … ×N … TimeoutException|NoSuchElementException`, no `executeScript` from the DOM probe and no `getScreenshotAs` lines, no password; `failure-diagnosis.json` has `commands`. Delete the zz files.
- [ ] **Step 7: Commit (after operator approval):** `feat(diagnostics): attach the last WebDriver commands to failure artifacts`.

### Task 4: Repetition harness (`-Prepeat`, `--repeat`)

**Files:**
- Modify: `src/test/java/io/github/kal9941/saucedemo/diagnostics/Session.java`
- Modify: `src/test/java/io/github/kal9941/saucedemo/driver/AuthSession.java`
- Create: `src/test/java/io/github/kal9941/saucedemo/RepeatPlan.java` (pure: validation, label, report paths, tally)
- Create: `src/test/java/io/github/kal9941/saucedemo/RepeatScenario.java` (Jupiter wrapper that runs the launcher)
- Modify: `pom.xml`, `run`, `run.ps1`
- Test: `src/test/java/io/github/kal9941/saucedemo/unit/RepeatPlanTest.java`

**Interfaces:**
- Consumes: `RunCucumberTest` glue value, `FailureListener` per-label behavior.
- Produces:
  - `Session.setRepetition(int n)` (0 = none) and `Session.label()` → `<base>-r%02d` while `n > 0`; `volatile`.
  - `AuthSession.reset()` — clears `cached` and sets `capturedAt = Instant.EPOCH` (synchronized).
  - `record RepeatPlan(int times, String nameFilter, String features)` with `static RepeatPlan from(Map<String,String> props)` (keys `repeat`, `cucumber.filter.name`, `cucumber.features`; throws `IllegalArgumentException` with a message naming `--repeat`), `String reportDir(int n)` → `target/cucumber/r%02d`, `Map<String,String> launcherConfig(int n)` (includes `cucumber.execution.parallel.enabled=false` and the per-repetition `cucumber.plugin`), `static String tally(int times, List<Integer> failed, Function<Integer,String> folder)`.
  - Tally format: `repeat 30: passed 28 · failed 2 → r07, r19` followed by one `  rNN: reports/failures/<label>/last-failure.log` line per failure; all green → `repeat 30: passed 30 · failed 0`.

- [ ] **Step 1: Write the failing tests** in `RepeatPlanTest`:
  - `shouldRefuseWithoutAFilter`: `from(Map.of("repeat","5"))` throws, message contains `--repeat`.
  - `shouldRefuseLessThanOne`: `repeat=0` throws.
  - `shouldWriteReportsPerRepetition`: `launcherConfig(7).get("cucumber.plugin")` contains `html:target/cucumber/r07/report.html` and `junit:target/cucumber/r07/junit.xml`, keeps `summary`, Allure and `FailureListener` plugins; `parallel.enabled` is `false`.
  - `shouldFormatTheTally`: `tally(30, List.of(7,19), n -> "reports/failures/x-r%02d".formatted(n))` starts with `repeat 30: passed 28 · failed 2 → r07, r19`.
  - `shouldSuffixTheSessionLabel`: after `Session.setRepetition(7)`, `Session.label()` ends with `-r07`; `setRepetition(0)` restores the base (reset in `@AfterEach`).
  - `shouldForgetTheCachedLogin`: via `AuthSession.reset()` then a package-visible `AuthSession.hasCachedSession()` → `false`.
- [ ] **Step 2:** Run `./mvnw test -Punit -Dtest=RepeatPlanTest`. Expected: compilation FAIL.
- [ ] **Step 3:** Implement `Session`, `AuthSession.reset()`, `RepeatPlan`. Note: `Session.failuresDir()` / `traceDir()` must read the current `label()`, not a cached path.
- [ ] **Step 4:** Run `./mvnw test -Punit -Dtest=RepeatPlanTest`. Expected: 6 PASS.
- [ ] **Step 5:** Implement `RepeatScenario` (one `@Test`): `RepeatPlan.from(System.getProperties())`; for n in 1..times: `Session.setRepetition(n)`, `AuthSession.reset()`, build `LauncherDiscoveryRequestBuilder.request().selectors(selectPackage("features")).filters(includeEngines("cucumber")).configurationParameters(plan.launcherConfig(n))` plus glue `io.github.kal9941.saucedemo.steps,io.github.kal9941.saucedemo.hooks` and the incoming `cucumber.filter.tags` / name / features; execute with a `SummaryGeneratingListener`; a repetition fails when `getTotalFailureCount() > 0`, or when it found 0 tests (fail fast: "filter matched no scenario"). Print `tally`, then `assertThat(failed).isEmpty()`. Check `FailureListener` for static state kept across launcher runs (errors map, run-start cleanup); clear it at each run start if needed so repetition N never sees N-1's errors. Add `org.junit.platform:junit-platform-launcher` (test scope, BOM version) to `pom.xml` if it is not already on the test classpath.
- [ ] **Step 6:** `pom.xml` profile `repeat`: `<test>RepeatScenario</test>`, `<cucumber.filter.tags>@ui and not @wip</cucumber.filter.tags>`, property `repeat` default `1` passed via `systemPropertyVariables` (also forward `cucumber.filter.name` and `cucumber.features`).
- [ ] **Step 7:** `run` and `run.ps1`: option `--repeat <n>` (positive integer, else `die`) for `ui` and `api`; requires a scenario or a feature (`die "--repeat needs a scenario title or a feature"`); maps to `-Prepeat -Drepeat=<n>` (and `-Dcucumber.filter.tags=@api and not @wip` for `api`); refuses `all` browsers; documented in the header comment next to `--label`.
- [ ] **Step 8:** Run `./run ui chrome "Should keep the cart" --repeat 3` (and the PowerShell twin once). Expected: 3 repetitions, `repeat 3: passed 3 · failed 0`, folders `target/cucumber/r01..r03/`, each repetition logs in through the UI (cache cleared).
- [ ] **Step 9:** Run `./mvnw test -Punit`. Expected: all PASS.
- [ ] **Step 10: Commit (after operator approval):** `feat(runner): add a one-JVM repetition harness (-Prepeat, --repeat)`.

### Task 5: Docs sync and final checks

**Files:**
- Modify: `.agents/AGENTS.md` (§1.2.1, §1.3, §1.7, §4.2, §5), `.agents/PROJECT_CONTEXT.md` (§1, §3, §10.6), `.agents/ROADMAP.md` (§1, §4), `README.md`

- [ ] **Step 1:** `AGENTS.md`: §1.7 add rows `CommandLog` (`commands.log`, `Last commands:` block) and `--repeat`; §1.2.1 replace the shell loop with `./run ui <browser> "<title>" --repeat N` (+ `-Prepeat` form; login cache cleared per repetition; reports in `target/cucumber/rNN/`); §1.3 add `--repeat` to the run options; §4.2 record Task 1 measurements (casts, BiDi, overhead), dated 2026-12-21; §5 add `commands.log` to the artifacts list.
- [ ] **Step 2:** `PROJECT_CONTEXT.md` §1 and §10.6: new unit count (38 + new tests, counted with `./mvnw test -Punit` output) and the 87 total updated; §3 add `RepeatScenario`, `RepeatPlan`, `CommandLog`. `ROADMAP.md` §1 same counts. README: summary line, Executive Summary, Test Distribution total, Failure Diagnostics (command log), Getting Started (`--repeat`), following `[R-README]`; tell the operator the ACF table and the profile README need the new count.
- [ ] **Step 3:** Run `node scripts/lint-agents.js` and `./mvnw test -Punit`. Expected: lint green, all unit tests PASS; `grep -rn "@wip\|@zz" src/test/resources/features/` empty; no `zz-*` file.
- [ ] **Step 4:** Update `ROADMAP.md` §4 with the files of this work. P1-03 stays in §2/§5 until the operator validates; on validation it moves to `LOGS.md` §2 (≤ 3 lines).
- [ ] **Step 5: Commit + PR (after operator approval):** `docs: document the command log and the repetition harness`; PR `feat: P1-03 command observability` to `main`, merge stays manual.
