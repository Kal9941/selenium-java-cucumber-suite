# ROADMAP.md — Status, Prioritized Backlog and Coordination · selenium-java-cucumber-suite

> **Updated:** 2026-12-10 · **How to read:** hot down to `<!-- end-hot -->` — §1 numbers, §2 backlog table (title + 1 line), §3 pointer, §4 multi-session. Cold: §5 body of each item (`Grep "#### P1-01"`). Validation and delivery history: `LOGS.md`.

## 1. Status
- **73 tests** — login 12 · inventory 5 · cart 6 · checkout 5 · API 7 · unit 38 (same source as `PROJECT_CONTEXT.md` §1); 129 executions across 3 browsers + API + unit.
- Active exceptions (`@wip`, skipped, intentionally red): none.
- Version: **v1.0** delivered: green locally and on CI on Chrome, Firefox and Edge (run 48618862797); v2.0: API mock mode delivered (P1-02), special users (P1-01) next.

---

## 2. Active prioritized backlog
> One line per item: priority in the ID (`P0` infra/stability · `P1` pending rule/feature · `P2` continuous improvement), title, 1-line summary and where the body is (§5, cold). A delivered item leaves this table and becomes ≤ 3 lines in `LOGS.md` §2.

| ID | Item | Summary | Detail |
|---|---|---|---|
| P1-01 | Special SauceDemo users | cover `problem_user`, `error_user`, `performance_glitch_user`, `visual_user` | §5 P1-01 |
| P2-01 | Selenium Grid execution | `RemoteWebDriver` against a Docker Compose grid, same suite, `-Dgrid.url` | §5 P2-01 |
| P2-02 | Accessibility and visual checks | axe-core for Selenium + screenshot baselines | §5 P2-02 |
| P2-03 | Flakiness repetition harness | run one scenario N times in one JVM, each repetition with its own artifacts | §5 P2-03 |
| P2-04 | Published Allure report | generate the Allure HTML in CI and publish it (GitHub Pages) | §5 P2-04 |
| P2-05 | BiDi network interception | Selenium 4 BiDi mocks of SauceDemo browser traffic + error injection | §5 P2-05 |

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

<!-- end-hot -->

## 5. Backlog item details (cold — full body of each ID in table §2)
> Open with `Grep "#### <ID>"`. When an item changes: the body changes here; the table row only if title/summary changed.

### 🔴 P0 — Infrastructure and stability


### 🟡 P1 — Pending rules and features

#### P1-01 · Special SauceDemo users
- Measure each user's glitch on the real target first (`[R-REAL]`), then assert the glitch as known behavior, not as a failure.

### 🟢 P2 — Continuous improvement

#### P2-01 · Selenium Grid execution
- `DriverFactory` gains a remote branch (`-Dgrid.url`); a `docker-compose.yml` with hub + chrome/firefox/edge nodes; CI job using the compose services.

#### P2-02 · Accessibility and visual checks
- `com.deque.html.axe-core:selenium` on each main page with a severity threshold; screenshot baselines per browser with a tolerance.

#### P2-03 · Flakiness repetition harness
- Cucumber has no `--repeat-each`: a JUnit Platform launcher that selects one scenario N times, or a Maven profile looping it, each repetition with a suffix in its artifact names.

#### P2-04 · Published Allure report
- Generate the Allure HTML from `target/allure-results` in CI and publish it with history; link it from the README.

#### P2-05 · BiDi network interception
- Selenium 4 BiDi `addIntercept` + `provideResponse` to mock SauceDemo browser traffic and inject errors (static assets, failed requests); payloads from real captures.
- Dropped from v2 (operator decision 2026-12-10): SauceDemo is client-side only, so the API mock covered the hermetic goal.
