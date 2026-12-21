# P1-03 · Command observability — design

> Date: 2026-12-21 · Backlog: `.agents/ROADMAP.md` §5 P1-03 (v3.0, first item) · Status: draft for operator approval

## 1. Intent

v3.0 goal (operator, 2026-12-11): extract the most from Selenium 4. P1-03 comes first because it
helps diagnose every later v3 item. It has two parts:

1. **Command log**: every WebDriver command a UI scenario sends (name, target locator, duration,
   result) is recorded per scenario with Selenium's native `EventFiringDecorator` +
   `WebDriverListener`. When the scenario fails, the last commands go into the failure artifacts.
2. **Repetition harness** (was P2-03): run one scenario N times in one JVM, sequentially, each
   repetition with its own artifact namespace, and print a pass/fail tally at the end. Replaces
   the shell loop documented in `AGENTS.md` §1.2.1 as the way to hunt intermittent failures.

## 2. Goals, non-goals, anti-goals

**Goals**
- Command log covers every command, including those sent outside page objects (`AuthSession`,
  steps that use the driver through `UiSession`).
- On failure only (operator decision 2026-12-21): last 50 commands in `last-failure.log`, in
  `failure-diagnosis.json` (`commands` field) and as an Allure / Cucumber attachment
  `commands.log`.
- `./run ui "<title>" --repeat 30` (bash and PowerShell) and
  `./mvnw test -Prepeat -Drepeat=30 -Dbrowser=… -Dcucumber.filter.name="…"`.
- Repetitions run one at a time (operator decision 2026-12-21).
- Unit tests pin the log line format, secret masking, the ring-buffer cap and the harness's
  selection/tally logic.

**Non-goals**
- No new Cucumber scenario: canonical UI/API counts stay; only the unit count grows.
- No command log in passing scenarios' reports.
- No repeat job in CI.
- No change to BiDi capture (`BrowserEventRecorder`), which is P1-04's territory.

**Anti-goals** (failure even if it works)
- The listener changes scenario behavior or timing in a way that turns a green scenario red, or
  breaks BiDi capture / the DOM probe / screenshots.
- A password or `SAUCE_PASSWORD` value appears in any log line.
- Diagnostic commands run by the failure pipeline (trace, probe, screenshot) flood the log and
  push out the scenario's own commands.
- Parallel scenarios mixing their commands in one log.

## 3. Constraints

- Compiler `-Xlint:all -Werror`: no raw types, no unchecked casts without a justified
  `@SuppressWarnings`.
- 3 scenarios run in parallel (`junit-platform.properties`): the log is per `UiSession`
  instance, never static.
- `Session.LABEL` is `static final`, resolved once per JVM: the harness needs a per-repetition
  suffix, so `Session` must change.
- Surefire runs Cucumber only through `RunCucumberTest` and excludes the standalone `cucumber`
  engine (`pom.xml`); `-Prepeat` must not make a scenario run twice per repetition.
- `[R-REAL]`: before any production code, measure on the real browsers (see §6 step 1).
- `[R-LANG]`/`[R-COMMIT]`: English comments, Conventional Commits, no AI attribution; commit and
  PR only with operator approval (`[R-COMMITOK]`).

## 4. Approaches considered

**Command log**
| Option | Trade-off | Verdict |
|---|---|---|
| `EventFiringDecorator` + `WebDriverListener` | native Selenium 4, sees every command; wraps the driver in a proxy (must prove casts still work) | **chosen** (roadmap text, v3 goal) |
| Logging inside page objects (`UiComponent`) | no proxy risk; misses commands outside pages, not a Selenium capability | rejected |
| CDP/BiDi protocol log | browser-specific, low-level noise | rejected |

**Repetition harness** (operator picked option 1, 2026-12-21)
| Option | Trade-off | Verdict |
|---|---|---|
| 1. `-Prepeat` profile: Surefire runs one class that drives the JUnit Platform Launcher N times | inherits Surefire's argLine (English, UTF-8) and engine exclusion; nested launcher | **chosen** |
| 2. `exec-maven-plugin` main | new plugin, JVM flags duplicated by hand | rejected |
| 3. Shell loop in `./run` | trivial; one JVM per repetition (~10 s each), not "one JVM" | rejected |

## 5. Design

### 5.1 Command log

- **`diagnostics/CommandLog`** (new): implements `WebDriverListener`. One instance per
  `UiSession`. Keeps a bounded ring buffer (cap 200 entries, report last 50). Each entry:
  sequence number, offset from scenario start (ms), command name, target, masked arguments,
  duration (ms), result (`OK` or exception simple name + first message line, truncated).
- **Target resolution**: elements are described by the `By` they were found with (record it in
  `afterFindElement` / `afterFindElements`, weak identity map element → locator); fall back to
  the element's `toString` locator part when unknown.
- **Masking**: every rendered line passes through `Sanitize.maskSecrets`; `sendKeys` into an
  element whose `type` attribute is `password` is rendered as `***` without reading the value.
  The type check must not itself be logged (read it from the raw element, see below).
- **Line format** (pinned by unit test, exact spacing is the builder's call):
  `#012 +1234ms click [data-test="login-button"] 38ms OK`
- **Collapsing repeats** (designer's call, 2026-12-21): implicit wait is zero and `UiComponent`
  polls through `WebDriverWait` every 500 ms, so a wait that times out would emit ~20 identical
  `findElement` + `NoSuchElementException` entries and push the scenario's real steps out of the
  last 50. Consecutive entries with the same command, target and result are merged into one
  line with a count and the summed duration:
  `#031 +5012ms findElement [data-test="checkout"] ×20 10012ms NoSuchElementException`.
  The ring buffer stores merged entries, so the cap counts distinct lines.
- **Wiring** (`UiSession.start`): create the raw driver with `DriverFactory.create`, start
  `BrowserEventRecorder` on the **raw** driver, then decorate:
  `new EventFiringDecorator<>(WebDriver.class, commandLog).decorate(raw)`. `UiSession.driver()`
  returns the decorated driver (pages, steps, `AuthSession` see it); `UiSession.rawDriver()`
  returns the raw one.
- **Failure pipeline**: `FailureArtifacts.UiContext` gets the raw driver (so trace, DOM probe,
  page source and screenshot are not logged) plus the `CommandLog`. `record(...)` adds
  `commands` (list of rendered lines) to the diagnosis JSON, a "Last commands" block to
  `last-failure.log` via `format(...)`, and attaches `commands.log` (`text/plain`).
- **Decision taken from the measurement in §6 step 1**: if a cast the suite needs fails on the
  decorated proxy (`JavascriptExecutor`, `TakesScreenshot`, `HasBiDi`, `Interactive`), that code
  path uses `rawDriver()`; document the finding in `AGENTS.md` §4.2.

### 5.2 Repetition harness

- **`Session`**: keep the base label as today; add a repetition suffix
  (`Session.forRepetition(int)` or equivalent) so `label()` returns `<base>-r07` during
  repetition 7. Thread-safe (`volatile`). Default behavior unchanged when no repetition runs.
- **`RepeatScenario`** (new, under the root package, name does **not** end in `Test` so the
  default `**/*Test.java` include never picks it up; selected only by the profile, same pattern
  as `RecordUsersFixture`): a Jupiter test method that
  - requires `repeat` ≥ 1 and a name filter (`cucumber.filter.name`) or a feature path, failing
    fast with a clear message otherwise (protects `[R-RUN]`: never repeat the whole suite);
  - for i in 1..N: sets the repetition suffix, builds a `LauncherDiscoveryRequest` selecting the
    `cucumber` engine over the `features` package with the same glue as `RunCucumberTest`,
    the incoming filters, `cucumber.execution.parallel.enabled=false`, and `cucumber.plugin`
    overridden so the HTML and JUnit reports go to `target/cucumber/rNN/` (designer's call: the
    fixed paths in `junit-platform.properties` would let the last repetition overwrite the
    failing one's report; Allure keeps all repetitions in `target/allure-results`); before each
    repetition it clears the `AuthSession` login cache (operator decision 2026-12-21: every
    repetition replays a fresh run, UI login included); executes it with a
    `SummaryGeneratingListener`; records pass/fail and the failure artifact folder;
  - prints the tally (`repeat 30: passed 28 · failed 2 → r07, r19` with each folder path) and
    fails the Surefire test if any repetition failed.
- **`pom.xml`**: profile `repeat` with `<test>RepeatScenario</test>`, tags `@ui and not @wip`
  by default, `repeat` property default `1`.
- **`run` / `run.ps1`**: `--repeat <n>` option for `ui` (and `api`), mapped to `-Prepeat
  -Drepeat=<n>`; requires a scenario title or a feature; prints the Maven command like the other
  options. Both scripts change together (`AGENTS.md` §1.3).
- **`AuthSession`**: new reset method (clears the static cached cookie and its timestamp),
  called only by the harness; unit-tested.
- **`FailureListener`**: already cleans/consolidates per label at run start/end; with the
  suffix, each repetition gets its own `reports/failures/<base>-rNN/`. Verify it is not a
  static singleton that keeps state across nested launcher runs; reset if it is.

### 5.3 Tests

- `unit/CommandLogTest`: line format, masking (known secret in args, password field),
  collapsing of consecutive identical entries, ring-buffer cap and "last 50" slice, error result rendering, parallel isolation (two
  instances).
- `unit/RepeatScenarioTest` or tests on a pure helper: argument validation (missing filter,
  repeat < 1), tally formatting, label suffix (`Session`), per-repetition report paths,
  `AuthSession` reset.
- No browser in unit tests; the listener is exercised by calling its callbacks directly.

## 6. Delivery steps (for the plan)

1. **Measure first** (`[R-REAL]`, `[R-SCRATCH]`): a throwaway `zz-command-log.feature` +
   `ZzCommandLogSteps` (`@zz`) that decorates the driver and runs login + one cart action on
   Chrome, Firefox and Edge: confirm the casts listed in §5.1 on the proxy, that BiDi events
   still arrive, and the overhead (feature duration before/after, 3 runs each, median). Delete
   the scratch files. Exit criterion (designer's call): every cast works, BiDi events arrive, and
   the median slowdown is ≤ 10 %; otherwise stop and ask (`[R-DIAG]`), with "disable the log by
   property" as the fallback to propose.
2. `CommandLog` + unit tests → wiring in `UiSession` / `FailureArtifacts`.
3. Provoke one failure in a scratch feature to check the three outputs (log, JSON, attachment)
   and that the trace commands are absent from the log; delete it.
4. `Session` suffix + `RepeatScenario` + profile + `run`/`run.ps1` + unit tests; run
   `--repeat 3` on one scenario per browser.
5. `./mvnw test -Punit`, one UI feature on one browser (`[R-RUN]`), `node scripts/lint-agents.js`.
6. Docs `[R-SYNC]`: `AGENTS.md` §1.7 (tools table), §1.2.1 (replace the shell loop with
   `--repeat`), §5 (artifacts); `PROJECT_CONTEXT.md` §1 and §10.6 (unit count), §3 (new files);
   `ROADMAP.md` §1; README (architecture, failure diagnostics, test distribution, summary line).
   On operator validation: item leaves `ROADMAP.md` §2/§5 → `LOGS.md` §2.

## 7. Left to the builder

- Exact column spacing of the log line; ring-buffer data structure.
- Whether `RepeatScenario` logic lives in one class or a pure helper + thin Jupiter wrapper.
- Naming of the `Session` suffix API.
