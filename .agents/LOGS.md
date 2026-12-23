# LOGS.md — Validation, Delivery and Removal History · selenium-java-cucumber-suite

> Write-only log, never read whole: look up by `Grep` (scenario title, issue, PR, backlog id). Rules live in `AGENTS.md`; status in `ROADMAP.md`.
> **What goes where:** §1 = one line per event (validation, sign-off, revalidation, closed request, fix or rule change outside the backlog) · §2 = only delivered **backlog items** (≤ 3 lines; detail stays in the PR/commit) · §3 = undated or pre-ACF history. Every §1/§2 entry starts with `- YYYY-MM-DD`, newest first; lines ≤ 600 characters (the lint checks all of it).

## 1. Validation log (newest first)
> One line per event, newest first: `- <YYYY-MM-DD> (<session>) · <file/ids> · Issue/PR · result`.
- 2026-12-23 (Selenium) · `selenium.yml` · PR #15 · browser cold start on CI: files read in the background, version step only for the job's own browser; causes and timings in `AGENTS.md` §1.8.
- 2026-12-23 (Selenium) · P1-09 Allure report · PR #14 · first publish by `main` run 51236611466, Pages enabled, live report with 191 results.
- 2026-12-22 (Selenium) · `AGENTS.md` §1.8 · PR #8 · merge command changed from rebase to squash, matching §6.3; docs lint green.
- 2026-12-22 (Selenium) · `selenium.yml`, `scripts/ci-warm-up-maven.sh` · PR #7 · CI jobs failed on the Maven download (runs 51136908507, 51140196816, 51143418549): wrapper cached by `setup-java@v6`, mirror fallback; pinned URL, mirror and both-down cases checked locally.
- 2026-12-22 (acf) · `.agents/` · operator request · ACF v2.9.0: the lint requires a Reading map row for each cold section and counts `[HOT]` in backticks; guard, watcher and `pre-commit` fixes.
- 2026-12-22 (acf) · `.agents/`, `.github/` · operator request · ACF v2.8.0: merge policy `auto-on-green`, `main` only through squash PRs, commit messages checked on CI; sibling repositories renamed.
- 2026-12-22 (acf) · `.agents/` · operator request · ACF v2.7.0: `ask-destructive.js` no longer asks when nothing is lost (temporary folders, build output, local database reset, text); `[R-DESTRUCT]` adjusted; docs lint green.
- 2026-12-21 (acf) · `.agents/` · operator request · ACF v2.6.0: new common rules (`[R-RESULT]`, `[R-TESTGUARD]`, `[R-DESTRUCT]`, `[R-REUSE]`, `[R-DEPS]`), profile rules revised, `guards/` added; docs lint green.
- 2026-12-21 (acf) · `.agents/`, `scripts/lint-agents.js` · operator request · ACF v2.5.0: linter and skills from the templates, new `[R-FRESH]` and `[R-COUNT]`; docs lint green.
- 2026-12-21 (Selenium) · P1-03 command log + repetition harness · PR #4 · operator-validated after merge; CI run 50857206576 6/6 green; unit 60/60, `cart.feature` [chrome], provoked failure and `--repeat` via `./run` / `.\run.ps1` checked locally.
- 2026-12-11 (selenium suit) · `special-users.feature` 14/14 [chrome, firefox, edge] · PR #2 · operator-validated, `@wip` removed; CI run 48714146081 6/6 green after rerunning the chrome job (wrapper download failure, §1.8).
- 2026-12-10 (selenium suit) · `.agents/` aligned with ACF dce06ec (English framework) · no issue · skills `init-project-context` / `update-context` / `pre-commit` from the templates, marker `<!-- end-hot -->`, tag `[HOT]`, new `lint-agents.js`; lint green.
- 2026-12-10 (selenium suit) · `run` + `run.ps1` runner shortcut · no issue · bash and PowerShell: menu (UI › feature, API › scenario), titles with quotes/%/parentheses, unknown title refused (exit 2), failure path exit 1 with the label in the summary.
- 2026-12-10 (initial) · CI run 48617899005 · no issue · gates, API and Firefox green; Chrome never ran (Maven download failed), Edge 28× DRIVER_SESSION (browser exited at startup). Also found: a UI scenario whose browser never started was labeled `[api]` → project now comes from the `@ui` tag.
- 2026-12-10 (initial) · full regression · no issue · unit 26/26, API 7/7, UI 28/28 on Chrome (36 s), Firefox (73 s) and Edge (48 s); no failure artifact.
- 2026-12-10 (initial) · failure tooling (`FailureClassifier`, `refineWithTrace`, `LocatorFromError`, `FailureTrace`, `FailureArtifacts`) · no issue · throwaway `zz-tool-check` feature (deleted) produced 12 real failures on Chrome 158 / REST Assured: all 9 categories classified correctly after 3 fixes found by the check (browser error page → NAVIGATION_NETWORK, unescaped W3C selector, element-reference locator shape) and English JVM locale for schema messages. Messages pinned in `unit/*Test.java` (26 tests).
- 2026-12-10 (initial) · `login.feature` 12/12, `inventory.feature` 5/5, `cart.feature` 6/6, `checkout.feature` 5/5 [chrome] · no issue · first run per feature, isolated.
- 2026-12-10 (initial) · `users.feature` 7/7 [api] · no issue · first run; schemas written from `curl` measurements of each route.

## 2. Executive delivery log (newest first)
> A delivered backlog item becomes ≤ 3 lines here (date, PR, result, coverage) — `AGENTS.md` `[R-SYNC]`.
- 2026-12-23 · P0-02 Allure button in the README · PR #18 · badge to the live report under the summary line, same standard as `cypress-bdd-suite` (PR #28 there); rule added to `[R-README]`.
- 2026-12-23 · P1-06 Selenium Grid · PR #17 · `docker-compose.yml` (hub + 3 nodes per browser), `-Dgrid.url`, `--grid` in both runners, video of failed sessions only, managed downloads on, CI job on Chrome; `browser-control` + `advanced-interaction` 17/17 [chrome], 16/17 [firefox, edge] with one failure provoked to prove the video; +2 unit tests (131 total).
- 2026-12-23 · P1-09 published Allure report · PR #14 · CI job `report` merges the results of every job and publishes them with history on GitHub Pages; `browser` parameter on every `@ui` result, without it 191 results showed as 73; no test change (129 total).
- 2026-12-23 · P1-05 advanced interaction on SauceDemo · PR #13 · `advanced-interaction.feature` 11/11 [chrome, firefox, edge]: keyboard-only login, cart and checkout, hover, wheel, relative locators, social links in new tabs, cart and logout across tabs; each case seen failing under sabotage; 2 keyboard defects of the app documented (`AGENTS.md` §4.1); +11 tests (129 total); operator-validated.
- 2026-12-22 · P1-04 active BiDi on SauceDemo · PR #11 · `browser-control.feature` 6/6 [chrome, firefox, edge]: images 503, telemetry unreachable, offline cart, phone screen (columns, menu), order PDF; each assertion seen failing with its BiDi feature off; `DialogSpy` (preload script) replaced the injected dialog spy; +6 tests (118 total); operator-validated; CI 48/48 UI on each browser, `main` run 51158129118 green.
- 2026-12-22 · P2-06 P1-03 follow-ups · PR #10 · `--repeat` clears the `rNN` of earlier runs, `--report` opens the first failed repetition, `Actions` lines render `[n actions]` and collapse, the login-cache test seeds the cache; +3 unit tests (112 total); `.\run.ps1 api … --repeat` and both runners checked live.
- 2026-12-21 · P1-03 command observability · PR #4 (rebase-merged) · `CommandLog` (`EventFiringDecorator` + `WebDriverListener`): last 50 commands in the failure artifacts, polls collapsed, secrets masked, +5.6 % overhead; `-Prepeat` / `--repeat N` runs one scenario N times in one JVM with per-repetition artifacts and reports; +22 unit tests (109 total); operator-validated.
- 2026-12-11 · P1-01 special SauceDemo users · PR #2 (rebase-merged after #1) · `special-users.feature` 14 scenarios prove the problem, error, performance glitch and visual users' glitches with BiDi evidence and geometry; green on Chrome, Firefox and Edge; operator-validated.
- 2026-12-10 · P1-02 hermetic API mock mode · PR #1 · `-Dmocks=true` / `./run api --mock` serve `/users` from `MockUsersFilter` (fixture recorded with `-Precord-mocks`); CI job `api-mock`.
- 2026-12-10 · P0-01 first green CI · commit f729377, run 48618862797 · 5/5 jobs green (gates, API 7, UI 28 on chrome/firefox/edge); repository public at Kal9941/selenium-java-cucumber-suite.

## 3. Historical notes
- 2026-12-10 · Project created as the Selenium + Java + Cucumber counterpart of `playwright-e2e-portfolio` (same SauceDemo + JSONPlaceholder scope, same scenario titles, same failure tooling).
