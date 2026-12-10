---
name: "inicia-contexto-projeto"
description: "Starts the project context by reading only the hot part of .agents/ (rules, state and indexes); lessons, history and inventory stay on demand through the Reading map"
---

You are opening a work session in this repository. Load the minimum that changes the next turn's action and nothing else: the rest is opened on demand, when a flow requires it.

This skill is generic (Agents Context Framework). Everything project-specific (session registration, environment flags, report format) lives in `.agents/AGENTS.md`, section **"Project particulars for the skills"** (`[R-SKILL]`), read in step 1. If the project has no such section, follow only what is here.

## File convention (hot/cold pattern)
- Each `.agents/` file has the `<!-- fim-quente -->` marker alone on a line. **Hot** = everything above it. **Cold** = everything below, section numbering preserved, opened with `Grep` on the heading (`^### 3.3`) followed by `Read` from that line to the next heading.
- A section below the marker whose heading ends with `[QUENTE]` is also read at opening (e.g. an index that routes searches).
- The "Reading map" at the top of each file has a **"Read when"** column: that is the trigger to open a cold section. No trigger, no read.
- `LOGS.md` is write-only: never read at opening; looked up by `Grep` of issue/PR/test/date.

## Steps
1. **`.agents/AGENTS.md`** — read from the top to the marker line (exclusive). If the file has no marker, read it whole and say in the report that the project is not on the hot/cold pattern yet. Find the Particulars section and **execute first** what this skill's subsection asks, before any other reading.
2. **`.agents/ROADMAP.md`** and **`.agents/PROJECT_CONTEXT.md`** — read down to the marker, plus the `[QUENTE]` sections below it (`Grep '^##.*\[QUENTE\]'`; read from the heading to the next heading of equal or higher level). If a part exceeds the read limit, read it in chunks (offset/limit) until 100% of the hot part is covered; never stop at a truncated slice.
3. **Never read at opening:** cold sections without `[QUENTE]`, `LOGS.md`, line-by-line inventories, delivery logs.
4. **Measure the real state, not only the documented one:** the `.only`/`.skip` grep the `AGENTS.md` defines; leftover diagnostic files; `git status --short`. Any divergence between docs and code goes into the report.
5. **Load the active rules** from the hot `AGENTS.md`: discipline checklist, diagnostic budget, `.only`/`.skip` lifecycle, test execution, multi-session, docs sync. Map the canonical counts (`PROJECT_CONTEXT.md` §1, `ROADMAP.md` §1) and the coverage index (`PROJECT_CONTEXT.md` §10.0).

## Confirmation report (compact, without dumping what was read)
- 🔖 **Session:** what the Particular asks (session label, other active sessions). Omit if the project is single-session.
- ✅ **Files read:** file and line range (e.g. `AGENTS.md` 1–160, up to the marker; `PROJECT_CONTEXT.md` 1–95 + §10.0).
- 📌 **Test state:** canonical total and per spec (§1), active `.only`/`.skip` **measured** in the code, dirty tree (`git status`).
- 🚨 **Active critical items:** only the P0/P1 titles of the backlog table (`ROADMAP.md` §2); the body stays cold.
- Finish with: *"Full context loaded and operating rules active. Ready for the next command."*
