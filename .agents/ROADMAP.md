# ROADMAP.md — Status, Prioritized Backlog and Coordination · selenium-java-cucumber-suite

> **Updated:** 2026-12-23 · **How to read:** hot down to `<!-- end-hot -->` — §1 numbers, §2 backlog table (title + 1 line), §3 pointer, §4 multi-session. Cold: §5 body of each item (`Grep "#### <ID>"`). Validation and delivery history: `LOGS.md`.

## 1. Status
- **155 tests** — login 12 · inventory 5 · cart 6 · checkout 5 · special users 14 · browser control 6 · advanced interaction 11 · Selenium capabilities 9 · accessibility 7 · visual 4 · API 7 · unit 69 (same source as `PROJECT_CONTEXT.md` §1); 312 executions across 3 browsers + API + unit. <!-- R-COUNT --> <!-- R-COUNT: API --> <!-- R-COUNT: unit -->
- Active exceptions (`@wip`, skipped, intentionally red): none.
- Version: **v1.0** delivered: green locally and on CI on Chrome, Firefox and Edge (run 48618862797); **v2.0** delivered: API mock mode (P1-02, PR #1) and special users (P1-01, PR #2), both merged to `main` on 2026-12-11; CI 6/6 green (run 48714146081); release v2.0.0. **v3.0** delivered: "extract the most from Selenium", P1-03..P1-09 (PRs #4, #11, #13, #14, #17, #19 and #20), 2026-12-21 to 2026-12-23; `main` run 51257389381 green; release v3.0.0. Backlog empty.

---

## 2. Active prioritized backlog
> One line per item: priority in the ID (`P0` infra/stability · `P1` pending rule/feature · `P2` continuous improvement), title, 1-line summary and where the body is (§5, cold). A delivered item leaves this table and becomes ≤ 3 lines in `LOGS.md` §2.

| ID | Item | Summary | Detail |
|---|---|---|---|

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

### 🟢 P2 — Continuous improvement
