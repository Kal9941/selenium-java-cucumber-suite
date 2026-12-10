# ROADMAP.md — Status, Prioritized Backlog and Coordination · selenium-java-cucumber-suite

> **Updated:** 2026-12-10 · **How to read:** hot down to `<!-- fim-quente -->` — §1 numbers, §2 backlog table (title + 1 line), §3 pointer, §4 multi-session. Cold: §5 body of each item (`Grep "#### P1-01"`). Validation and delivery history: `LOGS.md`.

## 1. Status
- **61 tests** — login 12 · inventory 5 · cart 6 · checkout 5 · API 7 · unit 26 (same source as `PROJECT_CONTEXT.md` §1); 117 executions across 3 browsers + API + unit.
- Active exceptions (`@wip`, skipped, intentionally red): none.
- Version: **v1.0** in progress (foundation: POM, Cucumber, 4 UI domains, API contracts, failure tooling, CI). First full regression green on Chrome, Firefox and Edge (2026-12-10); CI pending.

---

## 2. Active prioritized backlog
> One line per item: priority in the ID (`P0` infra/stability · `P1` pending rule/feature · `P2` continuous improvement), title, 1-line summary and where the body is (§5, cold). A delivered item leaves this table and becomes ≤ 3 lines in `LOGS.md` §2.

| ID | Item | Summary | Detail |
|---|---|---|---|
| P0-01 | First green CI run | publish the repository and get `selenium.yml` green on the 3 browsers | §5 P0-01 |
| P1-01 | Special SauceDemo users | cover `problem_user`, `error_user`, `performance_glitch_user`, `visual_user` | §5 P1-01 |
| P1-02 | Hermetic mock mode | Strategy-pattern mocks on WebDriver BiDi network interception, born from real measurements | §5 P1-02 |
| P2-01 | Selenium Grid execution | `RemoteWebDriver` against a Docker Compose grid, same suite, `-Dgrid.url` | §5 P2-01 |
| P2-02 | Accessibility and visual checks | axe-core for Selenium + screenshot baselines | §5 P2-02 |
| P2-03 | Flakiness repetition harness | run one scenario N times in one JVM, each repetition with its own artifacts | §5 P2-03 |
| P2-04 | Published Allure report | generate the Allure HTML in CI and publish it (GitHub Pages) | §5 P2-04 |

---

## 3. Delivery log
> Lives in `LOGS.md` §2 (write-only; look up by Grep). A new delivery: ≤ 3 lines there, never here.

---

## 4. Uncommitted changes per session (multi-session coordination, `AGENTS.md` `[R-MULTI]`)
> When a file is done in a turn, record it here. Before preparing a commit, read this table. After the commit, delete the lines it covers.

| Session | When (ISO) | Files | Summary |
|---|---|---|---|
| | | | |

---

<!-- fim-quente -->

## 5. Backlog item details (cold — full body of each ID in table §2)
> Open with `Grep "#### <ID>"`. When an item changes: the body changes here; the table row only if title/summary changed.

### 🔴 P0 — Infrastructure and stability

#### P0-01 · First green CI run
- The local regression is green on the 3 browsers (`LOGS.md` §1); publish, watch the first `selenium.yml` run and fix anything CI-only (Linux paths, headless fonts, browser versions).

### 🟡 P1 — Pending rules and features

#### P1-01 · Special SauceDemo users
- Measure each user's glitch on the real target first (`[R-REAL]`), then assert the glitch as known behavior, not as a failure.

#### P1-02 · Hermetic mock mode
- Selenium 4 BiDi `Network.addIntercept` + `provideResponse` as the transport; a `BaseMock` Strategy per route; `-Dmocks=true`.
- SauceDemo is client-side only, so mocks mainly target its static assets and error injection; the payloads come from real captures.

### 🟢 P2 — Continuous improvement

#### P2-01 · Selenium Grid execution
- `DriverFactory` gains a remote branch (`-Dgrid.url`); a `docker-compose.yml` with hub + chrome/firefox/edge nodes; CI job using the compose services.

#### P2-02 · Accessibility and visual checks
- `com.deque.html.axe-core:selenium` on each main page with a severity threshold; screenshot baselines per browser with a tolerance.

#### P2-03 · Flakiness repetition harness
- Cucumber has no `--repeat-each`: a JUnit Platform launcher that selects one scenario N times, or a Maven profile looping it, each repetition with a suffix in its artifact names.

#### P2-04 · Published Allure report
- Generate the Allure HTML from `target/allure-results` in CI and publish it with history; link it from the README.
