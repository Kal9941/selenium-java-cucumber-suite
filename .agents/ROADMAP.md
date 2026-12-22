# ROADMAP.md — Status, Prioritized Backlog and Coordination · selenium-java-cucumber-suite

> **Updated:** 2026-12-21 · **How to read:** hot down to `<!-- end-hot -->` — §1 numbers, §2 backlog table (title + 1 line), §3 pointer, §4 multi-session. Cold: §5 body of each item (`Grep "#### P1-04"`). Validation and delivery history: `LOGS.md`.

## 1. Status
- **109 tests** — login 12 · inventory 5 · cart 6 · checkout 5 · special users 14 · API 7 · unit 60 (same source as `PROJECT_CONTEXT.md` §1); 193 executions across 3 browsers + API + unit.
- Active exceptions (`@wip`, skipped, intentionally red): none.
- Version: **v1.0** delivered: green locally and on CI on Chrome, Firefox and Edge (run 48618862797); **v2.0** delivered: API mock mode (P1-02, PR #1) and special users (P1-01, PR #2), both merged to `main` on 2026-12-11; CI 6/6 green (run 48714146081); release v2.0.0. **v3.0** in progress: "extract the most from Selenium", P1-03..P1-09 in order, one PR each; plan in §5 "v3.0 plan". P1-03 delivered (PR #4, 2026-12-21); next P1-04.

---

## 2. Active prioritized backlog
> One line per item: priority in the ID (`P0` infra/stability · `P1` pending rule/feature · `P2` continuous improvement), title, 1-line summary and where the body is (§5, cold). A delivered item leaves this table and becomes ≤ 3 lines in `LOGS.md` §2.

| ID | Item | Summary | Detail |
|---|---|---|---|
| P1-04 | v3 · Active BiDi on SauceDemo | intercept/mock/fail requests (was P2-05), preload script, emulation, print PDF, screenshots | §5 P1-04 |
| P1-05 | v3 · Advanced interaction on SauceDemo | Actions API keyboard/mouse, relative locators, windows and tabs | §5 P1-05 |
| P1-06 | v3 · Selenium Grid | `RemoteWebDriver` + Docker Compose grid, session video, CI job (was P2-01) | §5 P1-06 |
| P1-07 | v3 · Selenium capabilities feature | selenium.dev test pages: Shadow DOM, iframes, drag and drop, upload/download, virtual authenticator | §5 P1-07 |
| P1-08 | v3 · Accessibility and visual checks | axe-core for Selenium + screenshot baselines (was P2-02) | §5 P1-08 |
| P1-09 | v3 · Published Allure report | Allure HTML with history on GitHub Pages, linked from README (was P2-04) | §5 P1-09 |
| P2-06 | P1-03 follow-ups | stale `rNN` outputs, `--report` target, a vacuous test, `Actions` lines, `run.ps1 api --repeat` | §5 P2-06 |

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


### 🟡 P1 — Pending rules and features

#### v3.0 plan
- Goal (operator, 2026-12-11): extract the most from Selenium 4. Every item shows a native Selenium capability with a scenario that fails without it.
- Targets: SauceDemo stays the main app; features SauceDemo lacks run on the official Selenium test pages `https://www.selenium.dev/selenium/web/*` (12 pages answered 200 on 2026-12-11).
- Order = table order, one PR each: observability first (helps diagnose the rest), Grid before the capabilities feature (remote upload/download need it), Allure last.
- Every item: measure on the real target per browser first (`[R-REAL]`); a capability a browser lacks is excluded by a documented tag rule, never a silent skip; `@wip` until operator validation; counts and inventory synced per delivery.

#### P1-04 · Active BiDi on SauceDemo
- Network interception (was P2-05): `Network.addIntercept` + `provideResponse`/`failRequest`: fail the product images, slow or fail a static asset, prove the UI behavior; payloads from real captures.
- `script.addPreloadScript` (e.g. capture dialogs or errors before page scripts run, replacing the `window.__dialogs` injection), `browsingContext.print` of the order confirmation (PDF checked for the order text), element and full-page screenshots, viewport/device emulation (side menu on a narrow viewport).
- Measure BiDi support per browser first: Chrome, Firefox and Edge differ on emulation and print.

#### P1-05 · Advanced interaction on SauceDemo
- Actions API: keyboard-only login and checkout (Tab/Enter), hover, scroll by wheel to the footer.
- Relative locators (`RelativeLocator.with(...).below/toRightOf`): price next to name, button below price, against the catalog oracle.
- Windows and tabs: footer social links open new tabs; switch, assert URL, close, return (`WindowType.TAB` for a new tab too). Measure the link targets first.

#### P1-06 · Selenium Grid
- `DriverFactory` remote branch (`-Dgrid.url`); `docker-compose.yml` with hub + chrome/firefox/edge nodes; session video recording; managed downloads enabled (`se:downloadsEnabled`).
- CI job running the UI suite against the compose grid (was P2-01); local runs stay the default.

#### P1-07 · Selenium capabilities feature
- New `selenium-capabilities.feature` on selenium.dev pages: `web-form.html` (every input type), `shadowRootPage.html` (`getShadowRoot`), `iframes.html` (frame switching), `dragAndDropTest.html` and `mouse_interaction.html` (Actions), `upload.html` (`LocalFileDetector` on Grid), `downloads/download.html` (Grid managed downloads), `virtual-authenticator.html` (`HasVirtualAuthenticator`, Chromium only, measure Firefox).
- Third-party pages: record their behavior in `AGENTS.md` §4 like SauceDemo; any page change is an operator decision, not a weaker assertion.

#### P1-08 · Accessibility and visual checks
- `com.deque.html.axe-core:selenium` on each main SauceDemo page with a severity threshold (was P2-02); visual baselines per browser from element/full-page screenshots with a tolerance; `visual_user` must fail the baseline.

#### P1-09 · Published Allure report
- Generate the Allure HTML from `target/allure-results` in CI and publish it with history on GitHub Pages; link it from the README (was P2-04). Last item: it shows the command logs, PDFs and screenshots of P1-03..P1-08.

### 🟢 P2 — Continuous improvement

#### P2-06 · P1-03 follow-ups
- Minor findings of the PR #4 final review (2026-12-21), deferred on purpose:
  - a longer earlier run leaves stale `target/cucumber/rNN` and `reports/failures/<label>-rNN`: clear `r*` before repetition 1;
  - `--report` with `--repeat` opens the last repetition: open the first failed `rNN`;
  - `RepeatPlanTest.shouldForgetTheCachedLogin` passes without a cached login: rename it or seed the cache;
  - `Actions.perform` lines render `Sequence@hash` and never collapse: render collections as `[n actions]`;
  - `.\run.ps1 api … --repeat` not run live yet.
