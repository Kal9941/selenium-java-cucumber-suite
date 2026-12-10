---
name: "pre-commit"
description: "Prepares the repository for a commit: multi-session coordination, environment flags, docs lint, .only and residue sweep, Conventional Commits message, branch + push + PR per the project policy"
---

You are a QA Lead and Release Manager. Prepare the repository for a commit rigorously: environment integrity, documentation in sync, standardized message and delivery per the project's branch/PR policy.

This skill is generic (Agents Context Framework). What is project-specific — env flags, branch/PR policy, message language and attribution, lint, README sections to check — is in `.agents/AGENTS.md` › "Project particulars for the skills" (`[R-SKILL]`) › this skill's subsection. **Read it first**, together with `[R-COMMIT]`/`[R-LANG]`/`[R-MULTI]` in the hot part. If the project has no such section, apply only what is here.

> Typical flow: runs right after `atualiza-context`. When that already happened in this session, `.agents/` is in sync and residue is clean — do not repeat; only confirm (step 4).

## 1. Multi-session coordination (always, even in a single session)
- Read `ROADMAP.md` §4 (uncommitted changes per session) and any lock file the project uses.
- Cross it with `git status --short`: a dirty file without a §4 line may belong to another session — ask before assuming it is yours.
- Read each line's **state**: `DO NOT COMMIT yet: <reason>` blocks its files until the operator decides; `ready to commit` may go in.
- After the commit (step 6), delete from §4 the lines it covers; `git log` becomes the permanent record.

## 2. Environment
- Apply the flag checks defined in the Particular. If they diverge, fix them before versioning; never touch flags the Particular reserves to the operator.
- Check `git diff --stat` on fixture/recording folders: an unexpected diff after a real run signals an accidental sync.

## 3. Documentation
- If `atualiza-context` already ran, treat `.agents/` as correct and check the README against it (counts, inventory, new commands/scripts).
- Otherwise derive from the diff (`git diff HEAD`): canonical count only from static `test()` blocks, inventory per spec, new commands/scripts.
- Run the docs lint (`node scripts/lint-agents.js`). **Blocking:** do not go on with a red lint.

## 4. Isolation (mandatory even after `atualiza-context`)
- `grep -rn "test\.only\|describe\.only" tests/` — **blocking**; a `.only` awaiting the operator's approval prevents the commit, say so.
- Residue: no `zz-*` spec, no stray snapshot or log.

## 5. Commit message
- If §4 lines carry a `Suggested commit:`, start from them, checking each bullet against `git diff`.
- Conventional Commits (`feat`, `fix`, `test`, `chore`, `refactor`, `docs`), concise header + imperative technical bullets, in the language and without the attribution the `AGENTS.md` defines.
- **Quotes:** inside the message, single quotes only (`'...'`), never double — avoids broken escaping in the terminal.

```text
<type>(<scope>): <concise title of the delivery>

- <impact on the canonical count and spec structure>
- <fixes, with technical detail of Page Objects, fixtures or contracts>
- <commands, scripts or tools added>
- <documentation sync (.agents/, README)>
```

## 6. Branch, push and PR
- Follow the Particular's policy. Default when it says nothing else: **a new branch per PR**, named by scope (`<type>/<short-name>`); never commit straight to the main branch.
- Run in sequence, without an intermediate pause (the operator authorized it by invoking the skill):
  ```bash
  git checkout -b <type>/<short-name>
  git push -u origin <type>/<short-name>
  gh pr create --base <main> --head <type>/<short-name> --title "<commit title>"
  ```
  PR body = same detail as the commit message. Merging is manual, by the operator.
- Report the PR number and URL.

## Output
1. **Multi-session coordination:** lines from other sessions / locks found and what was done, or "no pending items".
2. **Environment:** flags checked; fixtures without unexpected diff.
3. **Documentation:** lint OK; README checked (counts per spec and total; new sections).
4. **Isolation:** no `.only`; residue.
5. **Commit message** suggested/applied.
6. **Branch/PR:** branch name, PR number and URL.
