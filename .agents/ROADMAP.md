# ROADMAP.md — Status, Prioritized Backlog and Coordination · selenium-java-cucumber-suite

> **Updated:** 2026-12-23 · **How to read:** hot down to `<!-- end-hot -->` — §1 numbers, §2 backlog table (title + 1 line), §3 pointer, §4 multi-session. Cold: §5 body of each item (`Grep "#### P1-08"`). Validation and delivery history: `LOGS.md`.

## 1. Status
- **140 tests** — login 12 · inventory 5 · cart 6 · checkout 5 · special users 14 · browser control 6 · advanced interaction 11 · Selenium capabilities 9 · API 7 · unit 65 (same source as `PROJECT_CONTEXT.md` §1); 275 executions across 3 browsers + API + unit.
- Active exceptions (`@wip`, skipped, intentionally red): none.
- Version: **v1.0** delivered: green locally and on CI on Chrome, Firefox and Edge (run 48618862797); **v2.0** delivered: API mock mode (P1-02, PR #1) and special users (P1-01, PR #2), both merged to `main` on 2026-12-11; CI 6/6 green (run 48714146081); release v2.0.0. **v3.0** in progress: "extract the most from Selenium", P1-03..P1-09, one PR each; plan in §5 "v3.0 plan". P1-03 (PR #4, 2026-12-21), P1-04 (PR #11, 2026-12-22), P1-05 (PR #13), P1-09 (PR #14), P1-06 (PR #17) and P1-07 (PR #19, all 2026-12-23) delivered; next P1-08.

---

## 2. Active prioritized backlog
> One line per item: priority in the ID (`P0` infra/stability · `P1` pending rule/feature · `P2` continuous improvement), title, 1-line summary and where the body is (§5, cold). A delivered item leaves this table and becomes ≤ 3 lines in `LOGS.md` §2.

| ID | Item | Summary | Detail |
|---|---|---|---|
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

### 🟡 P1 — Pending rules and features

#### v3.0 plan
- Goal (operator, 2026-12-11): extract the most from Selenium 4. Every item shows a native Selenium capability with a scenario that fails without it.
- Targets: SauceDemo stays the main app; features SauceDemo lacks run on the official Selenium test pages `https://www.selenium.dev/selenium/web/*` (12 pages answered 200 on 2026-12-11).
- Order = table order, one PR each: observability first (helps diagnose the rest), Grid before the capabilities feature (remote upload/download need it). Allure (P1-09) was moved ahead of the Grid by the operator on 2026-12-23: the report is rebuilt on every `main` push.
- Every item: measure on the real target per browser first (`[R-REAL]`); a capability a browser lacks is excluded by a documented tag rule, never a silent skip; `@wip` until operator validation; counts and inventory synced per delivery.

#### P1-08 · Accessibility and visual checks
- `com.deque.html.axe-core:selenium` on each main SauceDemo page with a severity threshold (was P2-02); visual baselines per browser from BiDi element/full-page screenshots (measured on the 3 browsers in P1-04) with a tolerance; `visual_user` must fail the baseline.

### 🟢 P2 — Continuous improvement
