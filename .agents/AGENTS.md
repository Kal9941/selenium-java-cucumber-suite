# AGENTS.md — Agent Operating Rules · selenium-java-cucumber-suite

> **Updated:** 2026-12-23 · **ACF template:** v2.11.0, QA profile · **Stable anchors:** `[R-*]` = rule, `[F-*]` = flow — cite the anchor, never "item N". · **Always-check list:** §0 `[R-CHECK]`.
> **One home per fact:** rules and lessons → this file · system, contracts and inventory → `PROJECT_CONTEXT.md` · status and backlog → `ROADMAP.md` · what already happened → `LOGS.md`.
> **How to read:** hot down to `<!-- end-hot -->` (the `init-project-context` skill reads only that); the rest is cold, opened on demand via the **Reading map** below. Section numbers are kept on both sides.
> **Framework:** [Agents Context Framework](https://github.com/Kal9941/agents-context-framework). File names, the `<!-- end-hot -->` marker and skill names are ACF protocol tokens and stay verbatim. §0 is ported from `cypress-enterprise-suite` through `playwright-e2e-suite`; anchor map in §0.4 (cold).

## Reading map (on demand)
> **Hot** = everything above `<!-- end-hot -->`. **Cold** = sections below the marker, original numbering; open with `Grep '^#+ <no.>'` → `Read` from that line to the next heading. The "Read when" column is the trigger: no trigger, no read.

| Section (cold) | Answers | Read when |
|---|---|---|
| §0.4 Anchor map | which Cypress/Playwright rule each anchor ports, and which were left out | comparing with the sibling suites; a rule seems missing |
| §1.2.1 Diagnostic techniques | how to measure before assuming (trace, probes, throwaway features) | opening any investigation; `[F-FAIL]` |
| §1.7 `[R-TOOLS]` | failure trace, inspector, snapshots and run commands | before picking a selector on a new screen; reading any failure |
| §1.8 `[R-REPO]` | Java/Maven setup, GitHub publishing, CI layout, machine pitfalls | first run on a machine; a push or CI change; a build fails before any test |
| §2.3 Failure signatures | what each recurring message/symptom means | `[F-FAIL]`, with the failure log at hand |
| §3.2 `[R-BDD]` | Gherkin and step-definition conventions | writing or reviewing a `.feature` or a step class |
| §3.4 `[R-SCHEMA]` | contract rules per route | before touching `src/test/resources/schemas/` or an API step |
| §3.5 `[R-SEL]` | selectors, documented exceptions, explicit waits | before picking a selector; "not found" / "not displayed" errors |
| §3.6 `[R-AFP]` | assertions that pass without proving anything | writing or reviewing an assertion |
| §3.7 `[R-MOCK]` | how the API mock behaves, how its fixture is refreshed | `-Dmocks=true`; a mock/real API mismatch; touching `api/mocks/` |
| §4.x `[R-UI]` | how SauceDemo and the browsers really behave, incl. measured app defects | the task touches that screen; before assuming behavior |
| §5 `[R-ERR]` | failure categories, trace refinement, artifacts, reporters | reading a failure; changing a plugin or the classifier |
| §7 `[R-README]` | public README standard: title, badges, section order, author, license | before editing `README.md`; a test count, tool version or CI change |
| `PROJECT_CONTEXT.md` §6+ | business rules, contracts, inventory | see that file's map |
| `ROADMAP.md` §5 | full body of each backlog item | picking an item from table §2 (`Grep "#### <ID>"`) |
| §6.2–§6.3 `[R-SKILL]` | project specifics of `update-context` and `pre-commit` | when that skill runs (it opens its own subsection with `Grep '^### 6.2'` / `'^### 6.3'`) |
| `LOGS.md` (Grep by issue/PR/id) | what was validated, how, and what was removed on purpose | operator cites an issue/PR; `[F-CREATE]` step 1; a validated scenario breaks |

---

## 0. Core directives — always check `[R-CHECK]`
Operating discipline checklist, not testing technique (that is §1–§5). Valid for **every** turn, not only when the operator asks.

| When | Check |
|---|---|
| Planning the turn: 2+ tasks, none depending on another's result `[R-AGENTS]` | **Delegate each independent task to a subagent, all in the same message so they run in parallel**, instead of doing them in series. Rules: (1) only independent, non-trivial tasks — what the next action needs, or fits in 1–2 Grep/Read calls, stays in the main conversation; (2) self-contained briefing (goal, files, what was ruled out, narrow scope) — the subagent cannot see the chat; (3) a subagent never decides: `[R-DIAG]`, `[R-PLAN]`, `[R-WIP]` bind it too, and two subagents never edit the same file; (4) its result is input, not truth: verify before stating it to the operator; (5) a run against a real target by a subagent counts in the same `[R-DIAG]` budget; (6) auditing several features: **one subagent per feature**, all in one message. |
| First action of every session `[R-START]` | **Every session starts by invoking the `init-project-context` skill**, before reading an issue, investigating or editing, even when the operator opens with a direct request. A session that started without it (direct request, resume, compacted context) invokes it in its 1st turn, before acting. |
| Any mention of a skill (`update-context`, `pre-commit`, `init-project-context`) `[R-SKILL-MANUAL]` | **Never suggest, offer or invoke a skill on your own** — not at the end of a turn, not as "next steps", not as "after your ok I run it": the operator runs skills manually. "validated"/"ok" only authorizes removing `@wip` and syncing docs (`[R-WIP]`, `[R-SYNC]`). Only exception: `[R-START]`. |
| Answering about an issue `[R-ISSUE]` | First line `Issue <repo>#<n> —`, with the number **the operator stated in the chat**, never inferred from pasted text. No number stated → ask (`[R-ASK]`) before doing anything. |
| Reading an issue or PR (link or number) `[R-READ]` | Read the body **and every comment** (`gh issue view <n> --json body,comments`, same for `gh pr view`) and the linked PRs: decisions and measurements live in the comments and change the contract. |
| Needing an operator decision (choice, plan approval, data only they have) `[R-ASK]` | **Always use the question tool (`AskUserQuestion`), never a loose question in the reply text.** 1–4 questions per call, every decision of the turn in the same call; 2–4 options each, recommended first with "(Recommended)"; `multiSelect` when choices do not exclude each other. Covers `[R-PLAN]`, the `[R-DIAG]` check-in, a missing issue number and any "may I proceed?". The tool's answer is the decision. |
| Before coding | `[R-EVID]`: real trace/DOM/error first, never guess a selector or command; `[R-CRIT]`: assess the operator's technical suggestion before implementing it blindly. |
| Writing any comment (code, `.agents/`, commit) `[R-LANG]` | **English**, without exception (operator decision, 2026-12-10). |
| Writing a commit message or PR description `[R-COMMIT]` | Conventional Commits in English. **Never** an AI attribution (`Co-Authored-By: Claude …`, "Generated with Claude Code"), even if a tool or template suggests it. |
| Reporting a test or gate run | `[R-RESULT]`: command + passed / failed / skipped / flaky / not run. Zero tests executed, or fewer than expected, is not a pass |
| Changing, skipping or deleting an existing test | `[R-TESTGUARD]`: only when the requirement changed or the test itself is proven wrong (`[R-CAUSE]`); name the test and the reason in the summary. Never delete, loosen, skip or special-case one to go green; if test and spec conflict, stop and ask |
| Before a destructive or irreversible operation (drop, `reset --hard`, force-push, bulk delete, resource destroy) | `[R-DESTRUCT]`: the operator's OK for that exact target, in **any** environment; look at what will be lost first. An OK for one target does not cover the next. No need to ask when nothing is lost: temporary folders, build output, throwaways this session created, a local database rebuilt from migrations and seed |
| Before writing a function, component, page object, step or helper | `[R-REUSE]`: search for an existing one and extend it; a replacement removes what it replaces in the same change |
| Adding a dependency | `[R-DEPS]`: only if the current stack cannot do it; confirm the exact name in the official registry, pin it, commit the lockfile, name it in the summary |
| Fixing a failure | `[R-DIAG]`: same presumed cause 2× in a row or 3 fix attempts on the same scenario → stop and `[R-ASK]`, never insist alone; `[R-CAUSE]`: separate a product bug from a test bug before "fixing". |
| Writing or changing a test count anywhere | `[R-COUNT]` §1.5: the line ends with `<!-- R-COUNT -->`; after a change, `Grep 'R-COUNT'` and update every anchored line in the same turn |
| Closing the turn (any scenario created/changed) | `[R-WHO]` proactive: cite each scenario (`[R-TEST-ID]`) without being asked; `[R-SYNC]` in the same turn: `PROJECT_CONTEXT.md` (§1, §10) + `ROADMAP.md` (§1, §4) + `README.md`; delivery footer (§1.3). |
| Checking the backlog, or any turn that touches a `ROADMAP.md` item `[R-BACKLOG]` | Keep `ROADMAP.md` true to reality in the same turn: (1) a **done** item leaves §2 and §5 and becomes ≤ 3 lines in `LOGS.md` §2; (2) an **outdated** item is rewritten in place; (3) only what was verified (`gh`, code, `LOGS.md`) is written; (4) table §2 and body §5 change together. |
| Touching `.env` or run flags | Never edit the operator's `.env` — overrides go on the command line (`-Dbase.url=…`, `-Dbrowser=…`). |
| Closing a turn that changed a status, a session row or a file copied from ACF | `[R-FRESH]`: no fact outlives its source. (1) `ROADMAP.md` §1 and the backlog text match what `LOGS.md` just received, then the `Updated` date changes; (2) a §4 row leaves in the commit that carries its files; (3) linter, skills and the ACF version in this header change together. The docs lint blocks on each of them |
| Operator asks for status or a checklist | `[R-CHECKLIST]`: re-read `ROADMAP.md` on disk, never answer from conversation memory |
| Any `git commit` or push | `[R-COMMITOK]`: only with the operator's express approval for that commit; branch, PR and merge follow §6.3 |
| Before every commit | `[R-PRIVATE]`: no `.env`, credential, token or personal data tracked or staged (`git status` + `.gitignore`) |

### 0.1 Maintaining this base `[R-DOC]`
- **Single source of truth = `.agents/`.** Other agent files (`CLAUDE.md`, `.cursorrules`…) are not project policy; on conflict, `.agents/` wins.
- **Hot × cold:** each file has the `<!-- end-hot -->` marker. Above it, only what changes the next turn's action for any task; below it, lookup via map/Grep, numbering preserved. A new lesson goes **into the cold section of its topic**, never into the hot part. Every numbered cold section has its row in the Map, with a "Read when": write or delete both together.
- New lesson = 1 line in the owning section (symptom → cause → rule), dated `YYYY-MM-DD`, with issue/PR. A superseded rule is rewritten in place; never stack "Update (date)".
- **Short lines:** `node scripts/lint-agents.js` fails on an over-long line, a hot part above its ceiling, a missing marker or drift (`[R-FRESH]`).
- **Upgrading ACF:** read the framework's `CHANGELOG.md` above this file's version, copy `lint-agents.js`, `skills/` and `guards/`, then change the version in this header, all in the same commit.
- Generic tool names (Grep, Read, Bash, `node`, `./mvnw`), never IDE-specific ones.
- **Profiles (ACF 2.2.0):** §0 holds the rules of every turn; the `<!-- QA -->` blocks (§0.2, §3.3–§3.6) are for test suites, the `<!-- DEV -->` blocks (§0.3, §3.7) for code that ships. This project is QA.
- **`LOGS.md`:** §1 = one dated line per event (validation, sign-off, closed request, fix or rule change outside the backlog); §2 = only delivered backlog items, ≤ 3 lines each; §3 = undated or pre-ACF history. Newest first; the lint checks dates, order, size and that a delivered item left the backlog table.

<!-- QA -->
### 0.2 QA profile — always check `[R-CHECK-QA]`
| When | Check |
|---|---|
| Starting or validating a new story/issue `[R-WIP]` | First step of the turn: `grep -rn "@wip" src/test/resources/features/` on **this session's** files. A `@wip` the operator already validated → remove it now, before adding new ones; never wait for the operator to notice. `@wip` is this suite's `.only`: new scenarios carry it until validated, and the default run excludes it. |
| Own `@wip` without "validated" `[R-LOCK]` | Locks the session: do not write, change or run another scenario, even for a new issue. New issue → 1st action: `[R-ASK]` with each pending item ("validated" / "still pending"). Never assume validation. |
| Before writing or mocking a new/changed scenario `[R-REAL]` | **Measure on the real target first** (SauceDemo / JSONPlaceholder, with the failure trace and inspector, §1.7, or `curl` for the API) and only then decide what to assert. Selectors, shape, timing and schemas are **born from the measurement**, never from an assumption. **Expected result:** from the requirement or the operator; the demo targets have no written requirement, so a measured value there is a "characterization" and says so. Measured ≠ required → `[R-FINDING]`. |
| An issue or request lists tests to write `[R-TRIAGE]` | No scenario is written before the `[F-TRIAGE]` triage (§2.6) is approved through `[R-ASK]`. Each one states the risk it covers, with negative and boundary cases and no duplicates. |
| A throwaway diagnostic is needed `[R-SCRATCH]` | Write it as `src/test/resources/features/zz-<topic>.feature` (+ `steps/Zz<Topic>Steps.java`) tagged `@zz`, or a script in the session scratch folder, **outside the canonical suite**; delete it in the same turn; a `zz-*` file is never committed. |
| Creating/changing a scenario | `[R-NAME]` ("Should …"), `[R-POM]`, `[R-BDD]`, `[R-WIP]` mandatory on every new scenario, with the delivery footer (§1.3) — never remove the `@wip` without the operator's explicit "ok". |
| A scenario needs a name, user or value `[R-POM]` `[R-DATA]` | Use the shared modules (`config/Env.java`, `data/Users.java`, `Product.java`, `Factories.java`, `SecurityPayloads.java`), never a hard-coded string in a step body. |
| A scenario would depend on specific data `[R-TIMELESS]` | **Block and rewrite**: no scenario is tied to a fixed record. Order: (1) **create** the data in the scenario (factories); (2) **discover** it at run time (catalog oracle, list endpoint); (3) prove the **relative rule**, never a boundary measured on one day; (4) no data available → skip with a reason, never red and never a fallback id. Fixed ids only for what never changes (`999_999` as "not found"). Each scenario passes alone and in any order and resets shared state **before** it starts. |
| Citing a scenario in a reply, report or doc `[R-TEST-ID]` | Always with its feature: `<file> › <Feature> › <Scenario> [browser|api]`, e.g. `cart.feature › Shopping cart › Should keep the cart after a page reload [firefox]`. Never the title alone. |
| Running tests `[R-RUN]` | Isolate: one feature or one scenario on one browser (§1.3). **Never the whole suite or the 3 browsers without the operator's explicit request for a regression.** Flakiness hunt = the isolated scenario in a loop (§1.2.1) with `-Dsession.label=<topic>`. A change to a shared page object, step or fixture also runs its dependents, or lists them as not run (`[R-SCOPE]`). |
| Choosing a selector | `[R-SEL]` (§3.5): follow the selector hierarchy there; never a static wait. A locator changed after a failure points to the **same** element and purpose, confirmed on the real screen; self-healing tools obey `[R-TESTGUARD]` |
| Writing an assertion | `[R-AFP]` (§3.6): assert the effect the user cares about, not only the message. Before sign-off, see the main assertion **fail** once, revert, quote the failure. An absence check first proves the right screen; no main assertion only inside an `if` |
| A test fails and then passes with no change | `[R-FLAKY]`: it is flaky, not passed: report it and find the cause (often the product). Never add a retry, wait or timeout as the fix; repeat only to measure |
| A test finds a product defect | `[R-CAUSE]`, `[R-FINDING]`: report it with evidence (`[R-REPORT]`); never bend the test to the bug or skip it to go green. A known defect keeps asserting the **required** behavior, as an expected failure linked to the record. Exception: the deliberate glitches of the SauceDemo users are the subject under test, asserted as they are and labeled |
| Planning coverage | `[R-COVERAGE]`: every feature in the `PROJECT_CONTEXT.md` inventory maps to a test or to an explicit, dated gap |
<!-- /QA -->

---

## 1. Agent governance

### 1.1 Conduct `[R-GOV]`
| Anchor | Rule |
|---|---|
| `R-EVID` | Before coding: trace, real error, real code. Never guess. Missing input → `[R-ASK]`. |
| `R-CRIT` | Critically assess every technical suggestion; if a more robust approach exists, present it before implementing. |
| `R-PLAN` | Architecture changes only with explicit approval (`[R-ASK]`). Pre-authorized: syncing docs after a change (`[R-SYNC]`). |
| `R-DELTA` | A fix is the smallest diff; refactoring is a separate proposal, never in the same diff as the fix. |
| `R-CAUSE` | Separate product defects from test/environment defects; never force a green run. |
| `R-INCR` | Discovered a behavior, contract or fragility → record it in `.agents/` in the same turn, `[R-DOC]` format. |
| `R-WHO` | Every turn summary names what was created/changed (file, `[R-TEST-ID]`) without being asked. |

### 1.2 Diagnostic budget `[R-DIAG]`
| Trigger | Limit | Action when reached |
|---|---|---|
| Same presumed root cause | 2 attempts in a row | stop and escalate (`[R-ASK]`) |
| Fix attempts on the same target | 3, even with new evidence | ask: continue, rescope or declare unfeasible |
| Expensive investigation (loops, several browsers) | state the estimate up front | proactive check-in when exceeded |
| Reading/searching without a hypothesis | 5 to 8 calls per turn | stop, report the diagnosis and align |
- Measurement techniques: **§1.2.1**, on demand. Evidence comes from the failure trace (§1.7) before any hypothesis.

### 1.3 Execution and delivery footer `[R-RUN]`
- Java 21 is required; `./mvnw` (or `mvnw.cmd`) downloads Maven 3.10.3 on first use. No global Maven.
- Operator shortcut: `./run` (bash) / `.\run` (PowerShell) — menu or `./run ui firefox cart`, `./run ui "<title>" --show`, `--repeat N` (§1.2.1); it prints the Maven command. `./run all` / `all all` are regressions: same `[R-RUN]` limit. Change both scripts together.
- One scenario: `./mvnw test -Pui -Dbrowser=chrome -Dcucumber.filter.name="^Should keep the cart"`. One feature: `-Dcucumber.features=src/test/resources/features/ui/cart.feature` (prints an expected Cucumber warning about discovery selectors).
- By layer: `./mvnw test -Punit` (framework self-tests, no browser) · `-Papi` (`-Dmocks=true` / `./run api --mock`: no network, `[R-MOCK]` · fixture: `-Precord-mocks`) · `-Pui -Dbrowser=chrome|firefox|edge`. Watch the browser: add `-Dheadless=false`. On the Selenium Grid: `./run ui <browser> --grid`.
- **Delivery footer** (every turn that created/changed a scenario): (1) file, line and `[R-TEST-ID]` of each scenario; (2) `grep` result for `@wip` in the touched features; (3) the command for the operator to watch it (`-Dheadless=false`); (4) commit-style summary; (5) issues validated in the session.

### 1.4 Multi-session `[R-MULTI]`
- Single-operator repository: no locks. Artifacts are namespaced by `SESSION_LABEL` (§5), so two terminals never overwrite each other's `last-failure.*`. Before committing, read `ROADMAP.md` §4.

### 1.5 Documentation sync `[R-SYNC]`
- Created/changed/removed a scenario → same turn: `PROJECT_CONTEXT.md` §1 (counts) and §10 (inventory); every line `Grep 'R-COUNT'` finds: `ROADMAP.md` §1, README summary line, Executive Summary and test distribution table, following `[R-README]` (§7).
- **Canonical count `[R-COUNT]`:** one per test case (each `Scenario` or `Examples` row, each `@Test` or `@ParameterizedTest` case) of every type: UI, API and the framework's unit tests, with one subtotal per type; browsers, devices and mock mode are executions, always labeled as such, with no anchor.
  - Source: the Total row of `PROJECT_CONTEXT.md` §1 (tests only). After adding or removing a test, recount in the code: the lint compares the documents with each other, not with the code.
  - Anchors: a line that states the total, in any `.md`, ends with `<!-- R-COUNT -->` (in a table, inside the last cell); one that states a type, with `<!-- R-COUNT: <type> -->` (`UI`, `API`, `unit`). New mention of the count = its anchor in the same edit.
  - Never write the count in code blocks, diagrams or `pom.xml`. History (`LOGS.md`) keeps the number of its day, with no anchor.
- Backlog item delivered → leaves `ROADMAP.md` §2/§5 and becomes ≤ 3 lines in `LOGS.md` §2.
- Change to a skill, hook, plugin, the classifier or the failure tooling → README (architecture section) and §1.7/§5 here, same turn.

---

## 2. Canonical flows

### 2.1 Create or change a scenario `[F-CREATE]`
0. **Check the map** and open the cold sections of the topic before any step.
1. **Does it exist?** Grep `PROJECT_CONTEXT.md` §10 and `LOGS.md` (removed on purpose is not recreated).
2. **Measure on the real target** (`[R-REAL]`): `ui.inspector().element(...)` / `snapshot(...)` (§1.7) or `curl` instead of guessing selectors, texts or payloads.
3. **Write** following §3: Page Object / Service Object first, then the step, then the Gherkin, tagged `@wip` (`[R-WIP]`).
4. **Validate** the single scenario (`[R-RUN]`) → `./mvnw test -Punit` → docs `[R-SYNC]` → delivery footer (§1.3).

### 2.2 Fix a failure `[F-FAIL]`
0. Read the evidence **in this order**: `reports/failures/<label>/last-failure.log` → `reports/trace/last.json` (locator probes, page state, BiDi events) → `last-failure-dom.html` → `last-failure.png` (§5).
1. Use the category already computed by the classifier (§5); first step per category in §2.3.
2. Smallest fix `[R-DELTA]` → validate only the target (in a loop if it was intermittent) → report `[R-REPORT]`.

### 2.4 Failure report to the operator `[R-REPORT]`
Mandatory: (1) category; (2) evidence (artifact path + the decisive field); (3) probable root cause (1 to 3 ranked hypotheses); (4) proposed action; (5) side effects. "It seems that…" is not allowed.

### 2.6 Test triage `[F-TRIAGE]`
1. List every test the issue/request asks for, one line each.
2. Classify each: **automate (UI)** · **automate (API)** · **already covered** (Grep §10, cite `[R-TEST-ID]`) · **not reproducible** on the public target (say why) · **manual only**.
3. Submit the table through `[R-ASK]` (`multiSelect` for the ones to automate). Write only what was approved.

---

## 3. Writing standards

### 3.1 Structure `[R-POM]`
- Locators and actions live only in `pages/*` (UI) and `api/*` (API). Step classes never call `driver.findElement` or build a `By`.
- Steps receive state only through PicoContainer (`context/UiSession`, `context/ApiSession`): one instance per scenario, so parallel scenarios never share a driver.
- Step bodies follow Arrange-Act-Assert; scenario titles start with "Should" (`[R-NAME]`) and match the Playwright suite's test titles 1:1.
- Authenticated features are tagged `@authenticated` (the hook restores the shared session); only `login.feature` starts logged out.

---

## 6. Project specifics for the skills `[R-SKILL]`
> The skills in `.agents/skills/` are generic: what is specific to this repository lives here, and each skill reads its subsection before acting.

### 6.1 `init-project-context`
1. No session registration (single operator). Report the `SESSION_LABEL` in use if the operator set one.
2. Besides the hot part of the 3 files, read `PROJECT_CONTEXT.md` §10.0 (index, marked `[HOT]`).
3. In the report: measured state (`git status`, `grep -rn "@wip\|@zz" src/test/resources/features/`), leftover `zz-*` files, `java -version`, P0/P1 titles from `ROADMAP.md` §2 only.
- §6.2 and §6.3 live in the cold part: only their skill reads them.

---

<!-- end-hot -->

# On-demand sections (cold) — open via the map; original numbering preserved

### 6.2 `update-context` (cold: read by the skill itself)
- Counts in `PROJECT_CONTEXT.md` §1 and in every line with an `[R-COUNT]` anchor; inventory in §10.x; README test distribution table.
- Validation → `LOGS.md` §1 (1 line). Delivery → `LOGS.md` §2 (≤ 3 lines).
- Residue: `src/test/resources/features/zz-*.feature`, `steps/Zz*Steps.java`, `reports/snapshots/`, stray `*.log`.
- Before closing: `./mvnw test -Punit` (compiles everything with `-Werror`); `node scripts/lint-agents.js`.

### 6.3 `pre-commit` (cold: read by the skill itself)
- Environment flags: `MOCKS=true` makes the API layer hermetic; confirm it is not set by accident (`[R-MOCK]`).
- **Branches:** the main branch is `main` and changes only through a pull request. A large feature (several items or sessions) gets one feature branch that collects the work; everything else is a short branch and its PR at once. Names: `<type>/<short-name>`.
- **Merge policy:** `auto-on-green` (operator, 2026-12-22): the agent merges when CI is green; a PR with no CI check waits for the operator.
- **Merge:** squash, with the PR title as the commit title, and the branch is deleted. Never merge a red PR, one in conflict or one with a pending review or question.
- Message: Conventional Commits, English, no AI attribution (`[R-COMMIT]`); single quotes inside the message.
- Blocking checks: `node scripts/lint-agents.js` green; `./mvnw test -Punit` green; no `@wip`, no `@zz` and no `zz-*` file.

### 0.4 Anchor map to the sibling suites
| Here | Playwright suite (`cypress-enterprise-suite`) | Note |
|---|---|---|
| `R-AGENTS`, `R-START`, `R-SKILL-MANUAL`, `R-ISSUE`, `R-REAL`, `R-RUN`, `R-DIAG`, `R-BACKLOG`, `R-COMMIT` | same names (`R-AGENTES`, `R-INICIO`, …) | `R-RUN` uses Maven profiles instead of Playwright projects |
| `R-WIP` | `R-ONLY` | Cucumber has no `.only`: a `@wip` tag excluded by default plays its role |
| `R-LOCK` · `R-TRIAGE` · `R-READ` · `R-ASK` · `R-TIMELESS` · `R-TEST-ID` · `R-LANG` | same (`R-TRAVA` · `R-TRIAGEM` · `R-LEITURA` · `R-PERGUNTA` · `R-ATEMPORAL` · `R-TESTE-ID` · `R-COMENT`) | `R-LANG` is English by operator decision |
| `R-SCRATCH` | `R-SCRATCH` (`R-LOCK-ZZ`) | throwaway `zz-*` feature + steps tagged `@zz` |
| — | `R-MULTI` locks, `R-MONITOR`, `sessions.json` | not applicable: single operator |
| — | `R-FRONT`, `R-BACKEND`, `R-BANCO` | not applicable: no own frontend, backend or database |
| — | `R-ENVCHECK` | the only flag is `MOCKS` (`-Dmocks`), see §3.7 `[R-MOCK]` |

### 1.2.1 Measurement and diagnostic techniques `[R-DIAG]` (cold)
- Read `reports/trace/last.json` → `locatorsInError[].samples[].hiddenReasons` and `page.bodyClass` before any hypothesis about a hidden/missing element. (2026-12-10)
- Real failure messages for a new classifier rule: a throwaway `zz-*` feature that provokes the failure on the real target (`[R-SCRATCH]`); copy the message into `unit/FailureClassifierTest` and delete the feature. (2026-12-10)
- Intermittent failure: `./run ui <browser> "<title>" --repeat 30` (or `./mvnw test -Prepeat -Drepeat=30 -Dcucumber.filter.name="…"`): one JVM, one repetition at a time, login cache cleared per repetition, artifacts in `<label>-rNN`, reports in `target/cucumber/rNN/` (earlier `rNN` are cleared first; `--report` opens the first failed one), tally at the end. Needs a title or a feature. (2026-12-21, P1-03)
- A name filter that matches nothing still counts scenarios as "found" on the JUnit Platform: judge a run by tests **started** (`RepeatPlan.verdict`). (2026-12-21)
- `[R-SCRATCH]` cleanup includes `target/test-classes/`: deleted `zz-*` sources leave their compiled feature behind, and it runs on the next `@zz` selection. (2026-12-21)
- Same selection on the 3 browsers at once: one copy of the project per browser, outside the repository, because runs share `target/` and `reports/`. Sabotage checks (`[R-AFP]`) also go in a copy, never in the working tree. (2026-12-22, P1-04)

### 1.7 Inspection and diagnostic tools `[R-TOOLS]`
Use them when a new screen appears or an element must be identified without DevTools and without forcing artificial failures.
| Tool | Use |
|---|---|
| `ui.inspector().element(by, "label")` (in a step) | prints and attaches `inspect-<label>.json`: count, Selenium's displayed/enabled verdicts and the DOM probe (data-test, size, display/visibility/opacity, `hiddenReasons`, `coveredBy`, `clippedBy`, attributes) |
| `ui.inspector().snapshot("id")` | full sanitized document in `reports/snapshots/snapshot_<ts>_<id>.html` |
| `ui.inspector().html(by, "id")` | outerHTML of one component in `reports/snapshots/element_<ts>_<id>.html` |
| `reports/trace/last.json` (`diagnostics/FailureTrace.java`) | written on every UI failure: browser and version, page state (url, readyState, focus, body class, reduced motion), BiDi network/console/page errors and, **for each locator quoted in the error**, count, Selenium's verdicts and the DOM probe. One copy per scenario in `reports/trace/<SESSION_LABEL>/` |
| `reports/failures/<SESSION_LABEL>/` | `last-failure.log/.json/.png`, `last-failure-dom.html`, `entries/`, and `failures.log/.json` consolidated at the end of the run |
| Allure / Cucumber HTML | the same artifacts attached to the scenario (Allure: "Tear down" of the scenario); `target/cucumber/report.html` |
| `reports/failures/<SESSION_LABEL>/last-failure.log` → `Last commands:` (`diagnostics/CommandLog.java`) | the last 50 WebDriver commands of a failed UI scenario (locator, duration, result; repeated polls collapsed `×N`, also cycles of up to 3 commands such as findElement + isDisplayed; passwords and text typed into a field whose type cannot be read `***`); also in `failure-diagnosis.json` (`commands`) and attached as `commands.log` |
| `./run … --repeat N` / `-Prepeat` (`RepeatScenario`) | one scenario or feature N times in one JVM; tally `repeat N: passed … · failed … → rNN` |
| `node scripts/lint-agents.js` | validate `.agents/` against the ACF hot/cold rules |
- `inspector()` calls are diagnostic: never left in a committed step. (2026-12-10)
- The DOM probe (`src/test/resources/diagnostics/dom-probe.js`) is the same logic as the Playwright suite's `domProbe.ts`: change both together. (2026-12-10)

### 1.8 Repository, CI and machine setup `[R-REPO]`
- Java was not installed on the operator's machine: Temurin 21 via `winget install EclipseAdoptium.Temurin.21.JDK` sets the machine `JAVA_HOME`; an already-open shell must export it (`JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-21…"`). (2026-12-10)
- Maven Wrapper 3.3.4 `only-script`: `.mvn/wrapper/maven-wrapper.properties` pins Maven 3.10.3 with `distributionSha256Sum`. `mvnw` is LF + executable, `mvnw.cmd` CRLF (`.gitattributes`). (2026-12-10)
- The compiler runs with `-Xlint:all -Werror`: any warning breaks the build on purpose. (2026-12-10)
- Push rejected with `refusing to allow an OAuth App to create or update workflow … without workflow scope` → the operator runs `gh auth refresh -h github.com -s workflow` (interactive, never by the agent). (2026-12-10, sibling suite)
- CI = `.github/workflows/selenium.yml`: quality gates (unit + docs lint) → API job + API mock job (`-Dmocks=true`, unreachable URL) + UI matrix chrome/firefox/edge on `ubuntu-latest`, which ships the 3 browsers; Selenium Manager fetches the drivers. (2026-12-10)
- Artifacts `junit-*`: the JUnit XML of each job, kept 90 days as the history of each test; the other artifacts leave in 14. (2026-12-24)
- Job `grid`: the UI scenarios on Chrome through `docker-compose.yml`; its artifact is `grid-chrome`, outside the `reports-*` pattern, or the published report would read them as retries. (2026-12-23, P1-06)
- Job `report` (push to `main` only): merges `target/allure-results` of every job, carries `history/` over from the `gh-pages` branch and publishes https://kal9941.github.io/selenium-java-cucumber-suite/ . The report is **public**: whatever a scenario attaches is published, so secrets stay masked (`Sanitize`). (2026-12-23, P1-09)
- `wget: Failed to fetch … apache-maven-3.10.3-bin.zip` before any test: `repo1.maven.org` refused that runner, and retries from the same runner failed too (9 of 182 warm-ups, 2026-12-10 to 12-22). `setup-java@v4` cached only `~/.m2/repository` → `setup-java@v6` also caches the wrapper's Maven, and `scripts/ci-warm-up-maven.sh` falls back to a mirror (same SHA-256) and logs the real download error. If both refuse: `gh run rerun <id> --failed`. The mirror path was checked locally only, not yet on CI. (2026-12-22, PR #7)
- Log of one CI job: `gh api --allow-escape-sequences repos/<owner>/<repo>/actions/jobs/<job-id>/logs`; without the flag the output came back empty. (2026-12-22, PR #7)
- CI run 48617899005: Edge on Ubuntu 24.04 exited at startup in all 28 scenarios (`SessionNotCreatedException … Chrome instance exited`) → the UI job relaxes `kernel.apparmor_restrict_unprivileged_userns` (keeps the browser sandbox; no `--no-sandbox` in code). (2026-12-10)
- The workflow triggers only on push/PR to `main`: a PR stacked on another branch, or a base change after the push, runs no CI → `gh workflow run selenium.yml --ref <branch>`; the checks attach to the commit and show on the PR. (2026-12-11, PR #2)
- CI cold start: the first browser launch on a fresh runner took 12–40 s on Edge and Firefox (then 0.5–2 s), and the first 3 scenarios paid it. Not the driver: the image ships the 3 drivers, and bypassing Selenium Manager changed nothing (run 51237955615). It is the cold disk: reading the browser's files in the background at job start cut Edge from 43/52 s to 20/23 s and Firefox from 38/31 s to 26/24 s until 3 launches were done; Chrome had no clear gain (run 51238325185, 2 runs each). (2026-12-23)
- The Firefox job sets the length of the CI: over 4 runs, opening (3–5 s) and closing (~1 s) one browser per scenario took 64–67 % of the scenario time, against 38–49 % on Chrome and Edge. The runner itself varies: the same steps summed 96 to 164 s, so compare phases, not the job total. (2026-12-23, PR #15)
- `-DargLine=…` on the Maven command line is ignored: the pom sets `<argLine>` explicitly. A per-run value for the forked JVM goes as a `-D` user property (Surefire forwards it) or an environment variable. An XML comment in `pom.xml` cannot contain `--` (the POM stops parsing). (2026-12-21, P1-03)
- `run.ps1` stays ASCII-only: it has no BOM and Windows PowerShell 5.1 reads it as ANSI. (2026-12-21, P1-03)
- PRs merge with `gh pr merge <n> --squash --delete-branch` (§6.3; linear `main`, no merge commits). Squash merge rewrites SHAs: a stacked branch moves with `git rebase --onto origin/main <old-base>` + `--force-with-lease` + `gh pr edit <n> --base main`; deleting merged local branches needs `git branch -D`. (2026-12-22, PR #8)

### 2.3 Failure signatures (Grep the log/error)
| Symptom | Probable cause |
|---|---|
| `ELEMENT_NOT_ACTIONABLE … hidden attribute on div.bm-menu-wrap` | SauceDemo side-menu race (§4.1); `HeaderComponent.openMenu()` must wait for the settled state |
| `NAVIGATION_NETWORK Page never loaded: … (net::ERR_…)` while the error says "element not found" | `driver.get` does not throw on Chrome with BiDi (§4.2); check `BASE_URL` / connectivity |
| `ELEMENT_NOT_FOUND` on every `@authenticated` scenario | login in `AuthSession` failed or SauceDemo changed the `session-username` cookie |
| `Contract violation [GET /users] … additionalProperties` | JSONPlaceholder added a field; schemas are strict on purpose (§3.4) |
| `DRIVER_SESSION SessionNotCreatedException` | browser/driver mismatch or browser missing; read the Selenium Manager lines in the output |
| `DRIVER_SESSION … Chrome instance exited` on every scenario, CI only | Chromium sandbox blocked by AppArmor on Ubuntu 24.04 (§1.8) |
| The same feature runs twice in one Maven call | the standalone `cucumber` engine was not excluded in Surefire (`excludeJUnit5Engines`, §5) |
| Schema violation messages in Portuguese | Surefire `argLine` lost `-Duser.language=en` (§5) |

### 3.2 Gherkin and steps `[R-BDD]`
- Business language in the feature (product names, user roles, visible option labels); selectors, URLs and payload values stay in Java. (2026-12-10)
- A value Gherkin cannot carry faithfully (whitespace-only, 1,000 chars) goes to a named data module (`SecurityPayloads`) and the feature references it by name: table cells are trimmed. (2026-12-10)
- `{product}` parameter type and the product data table resolve names through `Product.byName`, so a typo fails at the step, not as a missing element. (2026-12-10)
- One step = one intent; no step asserts and acts at once, except confirming the action registered (e.g. the selected sort option). (2026-12-10)

### 3.4 Contract rules per route `[R-SCHEMA]`
| Route / context | Required — pitfall |
|---|---|
| All `/users` schemas | `additionalProperties: false` at every level: an extra field is a contract violation, not noise |
| Draft-07 with networknt 3 | `format: email` **is asserted** (pinned by `ContractsTest`); every violation is listed, not only the first |
| `POST /users` | echoes the payload + new `id`; nothing is persisted (fake API) |
| `PATCH /users/:id` | returns the full user merged with the patch |

### 3.5 Selectors and synchronization `[R-SEL]`
- Hierarchy: (1) `[data-test=…]` via `UiComponent.testId`; (2) `By.id` when no `data-test` exists (Selenium has no role locator); (3) nothing else. CSS chains and XPath are forbidden.
- Documented exceptions: `By.id("react-burger-menu-btn")` (no data-test) and `.bm-menu-wrap` (third-party container), both only in `HeaderComponent`. (2026-12-10)
- Selenium test pages (`pages/testpages/`) have no `data-test`: id, then field name, then the tag of a custom element (`custom-checkbox-element`) and `button[type="submit"]` of the web form, which has neither. (2026-12-23, P1-07)
- Implicit wait is zero; only explicit waits (`WebDriverWait`, 10 s) and `Eventually` for values that update asynchronously. `Thread.sleep` is forbidden in pages and steps.
- Never keep a `WebElement` across a navigation, reload or React re-render: re-locate (`STALE_ELEMENT`). (2026-12-10)

### 3.6 Anti-false-positive `[R-AFP]`
- No assertion only inside an `if`; no bare "is displayed" when the content matters — assert text/count/value.
- Negative paths are asserted explicitly (badge gone, URL without `inventory`), never inferred from the absence of an error.
- Security payloads also assert that no JavaScript dialog opened: a spy on `alert/confirm/prompt` **and** no native alert present.
- Money is compared with `BigDecimal.isEqualByComparingTo`, never as floating point. (2026-12-10)
- Reference images (`visual.feature`) are rewritten only after looking at `difference.png` and with the operator's ok: `./mvnw test -Pui -Dbrowser=<browser> -Dupdate.baselines=true -Dcucumber.filter.name="Should match the reference"`, once per browser. A recording run compares nothing: run again without the flag. (2026-12-23, P1-08)

### 3.7 Hermetic API mock `[R-MOCK]`
- The mock (`api/mocks/MockUsersFilter`, enabled by `-Dmocks=true` / `./run api --mock`) reproduces the **measured** behavior of the real API, quirks included (`PROJECT_CONTEXT.md` §8), never an idealized one. (2026-12-10)
- A route the mock does not know fails loudly, never a silent default; the filter never calls the network. (2026-12-10)
- The mode is always visible: `API mode: mock|real` in the run log and an `api-mode` attachment + Allure parameter on every `@api` scenario. (2026-12-10)
- The fixture `src/test/resources/mocks/users.json` is refreshed only with `-Precord-mocks` (contract checked first), never edited by hand. (2026-12-10)
- The real-API CI job stays next to `api-mock`: it is what catches drift between the fixture and JSONPlaceholder. (2026-12-10)

## 4. System heuristics `[R-UI]`
### 4.1 SauceDemo
- Session = cookie `session-username`, expires 10 minutes after login; cart = `localStorage['cart-contents']`. `AuthSession` renews the cached cookie after 8 minutes. (2026-12-10)
- A cookie can only be set for the current domain: `AuthSession` opens `/robots.txt` (200, 67 bytes) before `addCookie`. (2026-12-10)
- Every SauceDemo user shares the same password; `locked_out_user` is rejected at login with a dedicated message. (2026-12-10)
- Checkout tax is a flat 8% of the item total, rounded half up to cents. (2026-12-10)
- **App defect (measured in the Playwright suite):** react-burger-menu applies `hidden` to the closed menu 70–600 ms after load; a click inside that window ends hidden again. `HeaderComponent.openMenu()` waits for the settled state first. (2026-12-10)
- **App defect (measured in the Playwright suite, WebKit only):** the first checkout field filled right after arrival is cleared ~7 ms later. Selenium does not drive WebKit here; `CheckoutInfoPage.fill()` keeps the re-fill check as cheap insurance. (2026-12-10)
- **Special users (measured on Chrome, Firefox and Edge, identical behavior; `special-users.feature`, `LOGS.md` §2):** (2026-12-11)
  - `problem_user`: every product image is the `sl-404-*.jpg` asset (served 200: wrong image, not a broken one); sorting snaps back to A–Z with no alert and no page error; Add to cart fails silently for Bolt T-Shirt, Fleece Jacket and the Red T-Shirt and Remove fails on the inventory; typing the last name leaves it empty (the first name gets the stray key), so checkout stops at "Error: Last Name is required".
  - `error_user`: each sort shows the alert "Sorting is broken! This error has been reported to Backtrace." and keeps A–Z; the same 3 products fail to add, each failure raising the page error "Error: Failed to add item to the cart." (Remove: "…remove item from cart."); the last name stays empty but checkout continues anyway; Finish stays on step two with a `TypeError` page error (minified text differs per browser: assert presence, not text).
  - `performance_glitch_user`: login click → inventory takes ~5.1 s vs ~0.1–0.4 s for `standard_user`; the delay is a 5000 ms busy loop each time the inventory renders (official source `Inventory.jsx`). SauceDemo is a SPA, so Navigation Timing of the first document says nothing about it. Everything else behaves like the standard user.
  - `visual_user`: every inventory price differs from the catalog and changes on each re-render (sort), yet checkout charges the catalog prices; the Backpack shows the `sl-404` image; the last product's button has class `btn_inventory_misaligned` (+54 px on x); the cart link moves down to y 38 (standard: 10).
  - `visual_user` geometry rule (Chrome, measured 2026-12-11): standard column buttons align at x 403 / 958; visual's last button is at x 1012 (+54) while its column mate stays at 958, so compare the last item's button x with the button of the item sharing its item x.
  - `visual_user` cart icon: standard cart link (y 10, h 40, center 30) vs menu button (y 20, h 20, center 30): tops differ, centers are equal. Visual cart center is 58. Rule (operator decision): compare vertical centers; assert the visual difference is > 2 px. x depends on the viewport: never use it.
  - All users: BiDi sees two `POST events.backtrace.io` → 401 per page; filter them out of any "no failed requests" rule. Image widths right after login vary with load timing: do not assert image geometry.
- **App defect (keyboard, 3 browsers):** Enter inside a checkout step-one field goes back to the cart and loses the data (Cancel precedes Continue in the form). Reach Continue with Tab before Enter. Documented only, by operator decision. (2026-12-22, P1-05)
- **App defect (keyboard, 3 browsers):** the cart icon is an `<a>` with no `href` or `tabindex`, so Tab never reaches it: a keyboard scenario starts on the cart page. Documented only, by operator decision. (2026-12-22, P1-05)
- Tabs share the cart and the session, but an open tab shows a change only after a reload. The footer links are `social-x`, `social-facebook` and `social-linkedin` (`target=_blank`). (2026-12-22, P1-05)
- **App defects (accessibility, 3 browsers, axe-core 4.14):** no page has an `h1` and the login logo is outside every landmark, both moderate; no serious or critical violation on the 7 pages. Documented only; `accessibility.txt` in the report lists them. (2026-12-23, P1-08)
- The footer shows the current year: a reference image stops above it. (2026-12-23, P1-08)

### 4.2 Browsers and drivers
- With BiDi (`webSocketUrl: true`), `driver.get` to an unreachable URL does **not** throw on Chrome 158: the page becomes the browser error page (`body.neterror`) and the BiDi network log has `net::ERR_…`. The trace refinement turns the next step's not-found into `NAVIGATION_NETWORK`. (2026-12-10)
- `HasBiDi.getBiDi()` / `maybeGetBiDi()` are deprecated for removal in Selenium 4.54, so `-Werror` fails the build: use the BiDi module classes (`LogInspector`, `Network`) on the driver. (2026-12-21, P1-03)
- BiDi interception on Chrome and Edge hangs a classic `driver.get` until the page-load timeout: the driver does not run `network.continueRequest` / `failRequest` while the navigation waits. Add the intercept after the page is open, or navigate with `BrowsingContext.navigate`. Firefox works either way. (2026-12-22, P1-04)
- Answer an intercepted request from another thread, never inside the event callback, and only when `isBlocked()`. Firefox reports each product image twice, and answering the second copy can return `no such request`: tolerate only that error. (2026-12-22, P1-04)
- BiDi support measured on the 3 browsers (2026-12-22, P1-04): `failRequest`, `provideResponse`, offline emulation, preload script with a channel, `print`, `setViewport`, full-page and element screenshots work on all; `emulation.setScriptingEnabled` is `unknown command` on Firefox; script commands on a page whose bundle is held time out on Chrome and Edge.
- BiDi script channels deliver in order: `DialogSpy.dialogs()` sends a marker and waits for it, so "no dialog" is never read from a dead channel. A preload script covers only later documents: install it in the current one too. (2026-12-22, P1-04)
- BiDi `responseCompleted` can arrive after the DOM already shows the element: wait on the page condition first (e.g. `img.complete`), then read BiDi evidence inside `Eventually`. (2026-12-11)
- `EventFiringDecorator` (measured 2026-12-21, P1-03, chrome/firefox/edge): the proxy keeps `JavascriptExecutor`, `TakesScreenshot`, `HasBiDi` (a `LogInspector` on it works), `Interactive` and `HasCapabilities`; BiDi capture keeps working on the raw driver; overhead +5.6 % (`cart.feature` on chrome, median of 5 alternating pairs, 8.34 → 8.80 s). The listener receives a different object for the same element than the find returned: key element maps by equality (browser id), never identity. Exceptions then name the ByteBuddy proxy in "Driver info". Diagnostics use `UiSession.rawDriver()` so they never enter the command log.
- `Actions.scrollToElement` on an element outside the viewport throws `MoveTargetOutOfBoundsException` on Firefox: use `scrollByAmount` with the measured distance. (2026-12-22, P1-05)
- Right after a link opens a tab, Firefox still reports `about:blank`: read the URL inside `Eventually`. (2026-12-22, P1-05)
- Running 9 browsers at once (3 copies × 3 scenarios), Firefox hit the 15 s page-load timeout once in the login hook; 24/24 repetitions with 3 browsers passed. Cause not proven. (2026-12-23, P1-05)
- Upload on the Grid without a `LocalFileDetector` fails with `File not found`: `DriverFactory` sets it. (2026-12-23, P1-07)
- Downloads (`driver/Downloads`): locally BiDi `browser.setDownloadBehavior` works on the 3 browsers; on the Grid, `getDownloadedFiles` + `downloadFile`. (2026-12-23, P1-07)
- `upload.html` posts to `/upload`, which answers 405 on the static site: assert what the page reads from the file, not a server answer. The checkboxes and radios of `web-form.html` all submit `on`: assert the state or the count. (2026-12-23, P1-07)
- Visual comparison (measured 2026-12-23, P1-08): repeated captures are identical; Windows vs Linux differ only in text smoothing, ≤ 0.035 % of the inventory and cart pixels with a channel change > 100, against ≥ 0.97 % for `visual_user`. Limit: 0.2 %; a smaller change passes unseen. Chrome and Edge draw the same image; Firefox does not.
- A full-page capture includes the scroll bar and changes width between two shots: set a viewport taller than the page first. (2026-12-23, P1-08)
- **Selenium Grid (measured 2026-12-23, P1-06, docker-selenium 4.54.0-20261124):**
  - The Grid returns the BiDi address built from `SE_NODE_GRID_URL`: with `http://hub:4444` every BiDi scenario failed outside Docker (`Unable to create a BiDi connection`, `UnresolvedAddressException`). It must be the address the tests use.
  - The node images record by themselves (`se:recordVideo`, `se:name` = file name); no `selenium/video` container. One session per container, or a video mixes two scenarios. A headless browser records a blank screen.
  - With `se:retainOnFailure` the video survives only if `fireSessionEvent("test:failed")` runs before `quit()` (`DriverFactory.reportFailure`): provoked failure on Firefox and Edge, only that video of 17 was kept.
  - The hub image has no healthcheck; `docker-compose.yml` adds `check-grid.sh`, healthy once a node has registered. 3 nodes take ~2 GB while running.
- Covering an element with another one yields `ElementClickInterceptedException` naming the receiving element; opening the SauceDemo side menu does **not** cover the inventory buttons. (2026-12-10)

## 5. Reports, runner and diagnostics `[R-ERR]`
- Runner: JUnit Platform Suite (`RunCucumberTest`) → Cucumber engine, 3 scenarios in parallel, one browser per scenario. The standalone `cucumber` engine is excluded in Surefire so `-Dcucumber.features` never runs a feature twice.
- Plugins (`junit-platform.properties`): `summary`, Cucumber HTML + JUnit XML in `target/cucumber/`, Allure (`target/allure-results`), and `FailureListener`.
- Every Allure result needs a parameter that tells its run apart (`browser` for `@ui`, `api-mode` for `@api`, both in `Hooks`): merged without `browser`, the 191 results of run 51235151317 showed as 73, the 3 browsers read as retries of one test. (2026-12-23, P1-09)
- Surefire forks the JVM with `-Duser.language=en -Duser.country=US` and UTF-8: library messages and reports read the same on any machine. (2026-12-10)
- Classifier (`diagnostics/FailureClassifier.java`, 9 categories + UNCLASSIFIED): API_CONTRACT, API_STATUS, DRIVER_SESSION, STALE_ELEMENT, ELEMENT_NOT_ACTIONABLE, ELEMENT_NOT_FOUND, ASSERTION_MISMATCH, NAVIGATION_NETWORK, TIMEOUT. Input: class name + message of the whole cause chain.
- **Trace refinement** (`FailureArtifacts.refineWithTrace`): an ELEMENT_NOT_FOUND becomes NAVIGATION_NETWORK when the page is the browser error page, or ELEMENT_NOT_ACTIONABLE when the element is in the DOM but not displayed, with the measured reasons in the title.
- `FailureListener` (Cucumber plugin): cleans this session's namespace at run start, keeps each failed step's `Throwable` (the `Scenario` API does not expose it) and consolidates `failures.json` / `failures.log` at run end.
- Artifacts (`@After` with order 20000, before the browser closes): `failure-diagnosis.json`, `failure-trace.json`, `dom-snapshot.html`, `screenshot.png`, `commands.log` (UI, `CommandLog`), attached to the scenario and written under `reports/failures/<SESSION_LABEL>/` and `reports/trace/<SESSION_LABEL>/`. API failures include the recorded HTTP exchanges.
- `last-failure.log` gets a sanity warning when the DOM snapshot is missing or < 5 KB (blank/error page, not the real screen).
- Secrets (`SAUCE_PASSWORD`, password input values) are masked in every artifact (`diagnostics/Sanitize.java`).
- The artifact's project label (`[chrome]`, `[api]`) comes from the scenario's `@ui` tag, never from whether a driver started: a browser that fails at startup is still a UI failure (CI run 48617899005 labeled 28 Edge failures `[api]`). (2026-12-10)
- A new recurring signature goes into `RULES` in the classifier, into §2.3 above **and** into `unit/FailureClassifierTest` with the real message as fixture.

---

## 7. Public README standard `[R-README]`
> Operator decision 2026-12-11. One standard for the 7 portfolio repositories (`cypress-enterprise-suite`, `cypress-bdd-suite`, `playwright-e2e-suite`, `selenium-java-cucumber-suite`, `mobile-appium-cucumber-suite`, `desktop-appium-delphi-suite`, `agents-context-framework`) and the profile README `Kal9941/Kal9941`. Changing the standard means changing it in every repository in the same round of PRs, never in one alone.

- **Language:** the README is in English. A pt-BR codebase gets the one-line "Language Note" right after the summary line.
- **Title:** `# <emoji> <Project name> — <one-line scope>`. No version in the title: versions live in the Roadmap.
- **Badges** (`style=for-the-badge`, one per line, in this order): (1) live CI status, `img.shields.io/github/actions/workflow/status/Kal9941/<repo>/<workflow>.yml?branch=main&label=CI`, only when CI runs on GitHub-hosted runners (never a static badge that looks like a status); (2) main tool with the version from `package.json`/`pom.xml`; (3) language or runtime; (4) at most 2 differentiators (one with a test count has its `[R-COUNT]` anchor); (5) `AI Governance-ACF` last, linking to `#-ai-agent-governance-agents` (when `.agents/` exists).
- **Summary line** under the badges: `> **<N> tests · <M> executions** · <targets> · <one sentence of scope>`. N = canonical count (`PROJECT_CONTEXT.md` §1); M only when the suite runs on more than one browser or device. Never "CI green" in text: the badge shows it.
- **Allure button** (operator, 2026-12-23): a repository with a published report has one `for-the-badge` badge linking to it, alone right under the summary line and before the first `---`, left aligned, same size as the other badges.
- **Sections, fixed order** (optional ones may be absent, never reordered): `⚡ Executive Summary` → `🔍 Code Tour` → `🏗️ Architecture` → `🧪 Test Distribution` → `🩺 Failure Diagnostics` (optional) → `⚙️ Getting Started` → `🔄 CI/CD` → `🤖 AI Agent Governance (`.agents/`)` (when `.agents/` exists) → `🔮 Roadmap` (optional) → `👤 Author`. Anything else goes as a `###` inside the closest section.
- **Executive Summary:** table `| Capability | Implementation | Result |`, 5 to 8 rows. Result = a measured fact (count, before → after, threshold) whose source is in `.agents/` or in CI. A number without a measurement is not written.
- **Features in use** (2026-12-23, same as `cypress-bdd-suite` PR #30): `### 🧰 <Tool> Features in Use` closes the Executive Summary: table `| Area | <Tool> features | What the tests prove | See it in |`, three real problems with their fix, one code excerpt copied from the repository. A new capability gets its row in the same PR.
- **Tone:** facts over adjectives. Never "production-grade", "enterprise-grade", "state-of-the-art", "world-class", "rarest", "comprehensive", "zero <x>", "self-healing", "ROI".
- **Test Distribution:** one row per spec/feature with its count; the **Total** row equals `PROJECT_CONTEXT.md` §1. The test-by-test inventory stays in `PROJECT_CONTEXT.md`, not in the README.
- **AI Agent Governance:** one paragraph + the 4-file table (`AGENTS.md`, `PROJECT_CONTEXT.md`, `ROADMAP.md`, `LOGS.md`) + the skills and the docs lint command.
- **Author** (identical in every repository, character for character):
  ```
  **Klismam Monteiro** — QA Automation Engineer
  * **LinkedIn:** [klismam-monteiro](https://www.linkedin.com/in/klismam-monteiro-17bb37201)
  * **GitHub:** [@Kal9941](https://github.com/Kal9941)
  * **Email:** [klismammonteiro1994@gmail.com](mailto:klismammonteiro1994@gmail.com)
  ```
  Then one license line: public-target repositories `**License:** distributed under the MIT License — see [LICENSE](LICENSE).`; repositories that test real, licensed systems (`cypress-enterprise-suite`, `mobile-appium-cucumber-suite`, `desktop-appium-delphi-suite`) `**License:** published for portfolio review only; no license is granted to reuse this code.` and no `LICENSE` file.
- **Privacy:** no company, client or product name of a real system, no real URL, host, credential or personal data, no screenshot with real data.
- **Sync (`[R-SYNC]`):** the summary line, the Test Distribution total and any other line with the count carry the `[R-COUNT]` anchor (§1.5); a count change updates all of them in the same turn, and the turn summary tells the operator that the "Production Implementations" table of `agents-context-framework` and the profile README `Kal9941/Kal9941` need the new number (other repositories: never edited from here). Tool version bump → badge. CI change → CI/CD section and badge.
