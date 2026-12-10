---
name: "atualiza-context"
description: "Syncs .agents/ at the end of a session on the hot/cold pattern: lessons go to the cold section of their topic, backlog as table + body, history in LOGS.md; cleans residue and runs the docs lint"
---

You are a Documentation Engineer and QA Lead. Critically review this session's history and **incrementally** update the `.agents/` files, respecting the hot/cold pattern: the hot part (above `<!-- fim-quente -->`) only grows when a rule changes the action of **every** turn; everything else goes into the cold section of its topic or into `LOGS.md`.

This skill is generic (Agents Context Framework). Project-specific rules (which counts, which README, which lint) are in `.agents/AGENTS.md` › "Project particulars for the skills" (`[R-SKILL]`) › this skill's subsection — read it first, together with `[R-DOC]` and `[R-SYNC]` in the hot part.

## Containment guidelines (zero noise)
- **No conversational history:** no attempts, wrong commands or step-by-step. Only the final consolidated rule/fact.
- **Surgical edits:** change only the needed blocks; never rewrite a whole file, duplicate a heading or create a generic section.
- **Fact, not deduction:** only what was actually measured, decided or handled in the session.
- **Rewrite in place:** a superseded rule is replaced; never stack "Update (date)" under the old one.
- **Short lines, one fact in one place:** respect the lint ceilings; never repeat a fact in two files — the second one only points (`see X §n`).
- **Before writing to `LOGS.md`:** `Grep` the issue/PR number and the test title; if an entry exists, complete it, never create a second one.

## 1. Residue cleanup (mandatory)
Remove what does not belong in the repository: loose dumps/snapshots, `*.tmp`, `*.log`, orphan reports, throwaway diagnostic specs (`zz-*`, `test-temp.*`, `draft_*`), editor backups (`*~`, `*.bak`, `.DS_Store`). Check `git status` before and after.

## 2. Where each thing goes
| What the session produced | Goes to | Format |
|---|---|---|
| Technical lesson (selector, timing, app behavior, diagnostic technique) | **cold section** of the topic in `AGENTS.md` — find it through the Reading map | 1 line: symptom → cause → rule, date `YYYY-MM-DD`, issue/PR. Topic without a section → create the cold section **and** its row in the map |
| New discipline rule, asked by the operator, valid for every turn | **hot** part of `AGENTS.md` (checklist §0 or governance table) | 1 line. The only thing that justifies growing the hot part |
| System fact (route contract, access rule, business rule, schema) | matching cold section of `PROJECT_CONTEXT.md` | table row; never narrative |
| Test created/changed/removed | `PROJECT_CONTEXT.md` §1 (count) + §10.x (row with `L:` checked by Grep); `ROADMAP.md` §1 (count); README if the Particular says so | same text in both inventories |
| New backlog item | `ROADMAP.md` §2 (table) **+** §5 (body) | table: `\| <PRIO>-NN \| title \| 1-line summary \| §5 <ID> \|`; body: `#### <ID> · title` + detail |
| Changed backlog item | `ROADMAP.md` §5 (body) | table only if title/summary changed |
| Delivered / validated item | leaves §2 and §5 → `LOGS.md` §2 | ≤ 3 lines: date, issue/PR, result, tests |
| Validation (`.only` removed after "ok"), revalidation, re-enabled `.skip` | `LOGS.md` §1 | 1 line, newest on top |
| Current `.only`/`.skip` state | `ROADMAP.md` §1 | state only, no history |
| Change to a hook, skill, agent script or test architecture | cold section of `AGENTS.md` for the topic + README (agents/architecture section) | 1 line each |

## 3. Closing the session
1. Grep `.only` in the files touched by **this** session — an already validated `.only` goes; one pending an "ok" stays and is cited in the report. Never touch another session's or the operator's `.only`/`.skip`.
2. Own line in `ROADMAP.md` §4 (session, ISO timestamp, files, 1-line summary) covering everything this run changed, with the state: `ready to commit` or `DO NOT COMMIT yet: <reason>`, and a `Suggested commit:` line.
3. Run the docs lint (`node scripts/lint-agents.js`). If it fails, fix it before finishing — never leave it for the commit.

## Output
Summarized diff per file, separating **hot** from **cold**:
- **Residue removed:** list or "none".
- **AGENTS.md:** rules (hot) and lessons (cold, with the section) added/rewritten.
- **PROJECT_CONTEXT.md:** counts, inventory rows, system facts.
- **ROADMAP.md:** new/changed items (IDs), delivered (moved), §1 and §4.
- **LOGS.md:** entries added.
- **Lint:** result.
