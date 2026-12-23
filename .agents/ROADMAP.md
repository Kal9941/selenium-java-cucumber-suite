# ROADMAP.md — Status, Prioritized Backlog and Coordination · selenium-java-cucumber-suite

> **Updated:** 2026-12-23 · **How to read:** hot down to `<!-- end-hot -->` — §1 numbers, §2 backlog table (title + 1 line), §3 pointer, §4 multi-session. Cold: §5 body of each item (`Grep "#### P1-06"`). Validation and delivery history: `LOGS.md`.

## 1. Status
- **129 tests** — login 12 · inventory 5 · cart 6 · checkout 5 · special users 14 · browser control 6 · advanced interaction 11 · API 7 · unit 63 (same source as `PROJECT_CONTEXT.md` §1); 247 executions across 3 browsers + API + unit.
- Active exceptions (`@wip`, skipped, intentionally red): none.
- Version: **v1.0** delivered: green locally and on CI on Chrome, Firefox and Edge (run 48618862797); **v2.0** delivered: API mock mode (P1-02, PR #1) and special users (P1-01, PR #2), both merged to `main` on 2026-12-11; CI 6/6 green (run 48714146081); release v2.0.0. **v3.0** in progress: "extract the most from Selenium", P1-03..P1-09, one PR each; plan in §5 "v3.0 plan". P1-03 (PR #4, 2026-12-21), P1-04 (PR #11, 2026-12-22), P1-05 (PR #13) and P1-09 (PR #14, both 2026-12-23) delivered; next P1-06.

---

## 2. Active prioritized backlog
> One line per item: priority in the ID (`P0` infra/stability · `P1` pending rule/feature · `P2` continuous improvement), title, 1-line summary and where the body is (§5, cold). A delivered item leaves this table and becomes ≤ 3 lines in `LOGS.md` §2.

| ID | Item | Summary | Detail |
|---|---|---|---|
| P0-02 | Allure button in the README | portfolio standard (operator, 2026-12-23): one clickable badge to the live report, alone under the summary line | §5 P0-02 |
| P1-06 | v3 · Selenium Grid | `RemoteWebDriver` + Docker Compose grid, session video, CI job (was P2-01) | §5 P1-06 |
| P1-07 | v3 · Selenium capabilities feature | selenium.dev test pages: Shadow DOM, iframes, drag and drop, upload/download, virtual authenticator | §5 P1-07 |
| P1-08 | v3 · Accessibility and visual checks | axe-core for Selenium + screenshot baselines (was P2-02) | §5 P1-08 |

---

## 3. Delivery log
> Lives in `LOGS.md` §2 (write-only; look up by Grep). A new delivery: ≤ 3 lines there, never here.

---

## 4. Uncommitted changes per session (multi-session coordination, `AGENTS.md` `[R-MULTI]`)
> When a file is done in a turn, record it here. Before preparing a commit, read this table. Delete a line in the same commit that carries its files (`[R-FRESH]`).

| Session | When (ISO) | Files | Summary |
|---|---|---|---|
| | | | |

---

<!-- end-hot -->

## 5. Backlog item details (cold — full body of each ID in table §2)
> Open with `Grep "#### <ID>"`. When an item changes: the body changes here; the table row only if title/summary changed.

### 🔴 P0 — Infrastructure and stability
#### P0-02 · Allure button in the README
- Request of the operator on 2026-12-23, from `cypress-bdd-suite` (PR #28), where the standard is live. The report itself is already published here: only the README changes.
- Do: put this line alone, right under the summary line (`> **N tests ...`) and before the first `---`; there is no badge today, only text links:
  `[![Allure Report](https://img.shields.io/badge/Allure%20report-view%20live%20%E2%86%92-FF6A00?style=for-the-badge)](https://kal9941.github.io/selenium-java-cucumber-suite/)`
- Same size as the other badges, left aligned: a bigger centered button was refused by the operator.
- Done when: the button opens the live report from the README on GitHub, and `[R-README]` in `AGENTS.md`, if present, describes it.

### 🟡 P1 — Pending rules and features

#### v3.0 plan
- Goal (operator, 2026-12-11): extract the most from Selenium 4. Every item shows a native Selenium capability with a scenario that fails without it.
- Targets: SauceDemo stays the main app; features SauceDemo lacks run on the official Selenium test pages `https://www.selenium.dev/selenium/web/*` (12 pages answered 200 on 2026-12-11).
- Order = table order, one PR each: observability first (helps diagnose the rest), Grid before the capabilities feature (remote upload/download need it). Allure (P1-09) was moved ahead of the Grid by the operator on 2026-12-23: the report is rebuilt on every `main` push.
- Every item: measure on the real target per browser first (`[R-REAL]`); a capability a browser lacks is excluded by a documented tag rule, never a silent skip; `@wip` until operator validation; counts and inventory synced per delivery.

#### P1-06 · Selenium Grid
- `DriverFactory` remote branch (`-Dgrid.url`); `docker-compose.yml` with hub + chrome/firefox/edge nodes; session video recording; managed downloads enabled (`se:downloadsEnabled`).
- CI job running the UI suite against the compose grid (was P2-01); local runs stay the default.

#### P1-07 · Selenium capabilities feature
- New `selenium-capabilities.feature` on selenium.dev pages: `web-form.html` (every input type), `shadowRootPage.html` (`getShadowRoot`), `iframes.html` (frame switching), `dragAndDropTest.html` and `mouse_interaction.html` (Actions), `upload.html` (`LocalFileDetector` on Grid), `downloads/download.html` (Grid managed downloads), `virtual-authenticator.html` (`HasVirtualAuthenticator`, Chromium only, measure Firefox).
- Third-party pages: record their behavior in `AGENTS.md` §4 like SauceDemo; any page change is an operator decision, not a weaker assertion.

#### P1-08 · Accessibility and visual checks
- `com.deque.html.axe-core:selenium` on each main SauceDemo page with a severity threshold (was P2-02); visual baselines per browser from BiDi element/full-page screenshots (measured on the 3 browsers in P1-04) with a tolerance; `visual_user` must fail the baseline.

### 🟢 P2 — Continuous improvement
