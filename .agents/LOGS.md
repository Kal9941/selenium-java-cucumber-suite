# LOGS.md — Validation, Delivery and Removal History · selenium-java-cucumber-suite

> Write-only log, never read whole: look up by `Grep` (scenario title, issue, PR, backlog id). Rules live in `AGENTS.md`; status in `ROADMAP.md`.

## 1. Validation log (newest first)
> One line per event, newest first: `- <YYYY-MM-DD> (<session>) · <file/ids> · Issue/PR · result`.
- 2026-12-10 (initial) · full regression · no issue · unit 26/26, API 7/7, UI 28/28 on Chrome (36 s), Firefox (73 s) and Edge (48 s); no failure artifact.
- 2026-12-10 (initial) · failure tooling (`FailureClassifier`, `refineWithTrace`, `LocatorFromError`, `FailureTrace`, `FailureArtifacts`) · no issue · throwaway `zz-tool-check` feature (deleted) produced 12 real failures on Chrome 158 / REST Assured: all 9 categories classified correctly after 3 fixes found by the check (browser error page → NAVIGATION_NETWORK, unescaped W3C selector, element-reference locator shape) and English JVM locale for schema messages. Messages pinned in `unit/*Test.java` (26 tests).
- 2026-12-10 (initial) · `login.feature` 12/12, `inventory.feature` 5/5, `cart.feature` 6/6, `checkout.feature` 5/5 [chrome] · no issue · first run per feature, isolated.
- 2026-12-10 (initial) · `users.feature` 7/7 [api] · no issue · first run; schemas written from `curl` measurements of each route.

## 2. Executive delivery log (newest first)
> A delivered backlog item becomes ≤ 3 lines here (date, PR, result, coverage) — `AGENTS.md` `[R-SYNC]`.

## 3. Historical notes
- 2026-12-10 · Project created as the Selenium + Java + Cucumber counterpart of `playwright-e2e-portfolio` (same SauceDemo + JSONPlaceholder scope, same scenario titles, same failure tooling).
