# v2.0 — Hermetic API mode and special SauceDemo users (design)

> **Date:** 2026-12-10 · **Backlog:** `ROADMAP.md` P1-01, P1-02 · **README milestone:** "v2.0 — Hermetic mode".
> Project rules live in `.agents/AGENTS.md`; this document cites their anchors (`[R-*]`) and does not repeat them.

## 1. Intent

v2.0 closes the "Hermetic mode" milestone of the README. The operator's goal for this version is to
**show what is specific to Selenium 4**, while keeping the API mock at parity with the sibling
`playwright-e2e-portfolio` suite. The two decisions that follow from that:

- **P1-02 (mock mode) is API-only**, like the sibling: an in-memory stand-in for JSONPlaceholder
  `/users`, so the API layer runs without network. No browser-side network mocking in v2.
- **P1-01 (special users) is where Selenium 4 shows:** each glitchy SauceDemo user is proven with
  WebDriver BiDi evidence (console, JavaScript errors, network responses, timings) and element
  geometry, not only with what is visible on screen.

## 2. Goals, non-goals, anti-goals

**Goals**
- `-Dmocks=true` runs the 7 API scenarios unchanged and green with zero network traffic.
- The mock reproduces the measured behavior of the real API, quirks included (`PROJECT_CONTEXT.md` §8).
- A new CI job proves hermeticity: API scenarios in mock mode with an unreachable `API_URL`.
- New UI scenarios cover `problem_user`, `error_user`, `performance_glitch_user` and `visual_user`,
  each asserting the user's glitch as **known behavior**, with BiDi/geometry evidence.

**Non-goals**
- BiDi network interception (`addIntercept` / `provideResponse`) of SauceDemo traffic. The old
  P1-02 text proposed it; it is dropped from v2 (may come back as a P2 item, see §7).
- Mocking the UI layer, Selenium Grid (P2-01), accessibility/visual baselines (P2-02).
- 1:1 title parity for special-user scenarios: the sibling has no tests for these users, so the
  titles are born here (still `[R-NAME]` "Should …").

**Anti-goals** (would make v2 a failure even if green)
- A green mock run that could be mistaken for a real run (the mode must be visible in reports).
- A mock that answers something invented: an unknown route must fail loudly.
- A BiDi-based assertion that passes when BiDi is unavailable (`[R-AFP]`): missing evidence is a
  failure, never a vacuous pass.
- Special-user assertions written from assumptions or the backlog text instead of measurement
  (`[R-REAL]`), or tied to a fixed boundary measured on one day (`[R-TIMELESS]`).

## 3. Constraints
- Java 21, Maven Wrapper, `-Xlint:all -Werror`; **no new dependency** for P1-02.
- `[R-POM]`: locators in `pages/*`, HTTP in `api/*`; steps get state only through `UiSession` /
  `ApiSession`; users from `data/Users.java` (all four already exist there with Gherkin roles).
- `[R-WIP]`: every new scenario is tagged `@wip` until the operator validates it.
- `[R-RUN]`: validation runs are isolated (one feature/scenario, one browser); no full regression
  without the operator's request.
- `[R-LANG]` / `[R-COMMIT]`: English everywhere in the repo, Conventional Commits, no AI attribution.
- Scenarios run 3 in parallel (`junit-platform.properties`): nothing may share mutable state.

## 4. Approaches considered

**P1-02 — how to mock the API**
| Option | Trade-off | Decision |
|---|---|---|
| A. REST Assured `Filter` that answers instead of the network | steps, contracts and `ExchangeRecorder` untouched; no dependency; rules unit-testable | **chosen** |
| B. Embedded WireMock, `-Dapi.url` → localhost | real HTTP level and a record mode, but a heavy dependency, a port per parallel run, quirks hidden in mapping config | rejected |
| C. Interface over the HTTP client (sibling's shape) | would rewrite the steps and the `Response`-based assertions for no gain in Java | rejected |

**P1-01 — how to prove each glitch**
| Option | Trade-off | Decision |
|---|---|---|
| A. BiDi + geometry as evidence, plus the visible symptom | shows Selenium 4; stronger proof of *why* the screen is wrong | **chosen** |
| B. UI assertions only | simpler, no differentiation from the sibling | rejected |

## 5. Design

### 5.1 P1-02 — Hermetic API mode
- **Switch:** `MOCKS` in `config/Env.java` (`-Dmocks`, default `false`), same resolution order as the
  other keys. Unlike `HEADLESS` today, an invalid value (anything but `true`/`false`) fails fast.
- **Transport:** `api/mocks/MockUsersFilter` implements REST Assured's `Filter`. `UsersApi.request()`
  adds it **after** `ExchangeRecorder` when `Env.MOCKS` is true, so the recorder still captures the
  (mocked) exchange for failure artifacts. The filter never calls `ctx.next(...)`: the request cannot
  reach the network. The response is built with REST Assured's `ResponseBuilder` (status, JSON body,
  `content-type: application/json; charset=utf-8`).
- **Rules** (ported from the sibling's `MockUsersBackend`, measured on the real API 2026-12-10):
  | Request | Known id | Unknown or non-numeric id |
  |---|---|---|
  | `GET /users` | 200, the 10 recorded users | — |
  | `GET /users/:id` | 200, the user | 404, `{}` |
  | `POST /users` | 201, payload echo + `id` = users.size + 1 (an `id` in the payload is overwritten) | — |
  | `PUT /users/:id` | 200, payload echo + same `id` | 404, `{}` |
  | `PATCH /users/:id` | 200, user merged with the patch | 200, only the patch echoed (quirk) |
  | `DELETE /users/:id` | 200, `{}` | 200, `{}` (quirk) |
  | anything else | `UnsupportedOperationException` naming method + path | |
  Nothing persists between requests (like the real API); each response body is a fresh copy.
  Before porting, the builder re-checks each quirk against the real API with `curl` (`[R-REAL]`);
  a mismatch is reported, not silently ported.
- **Fixture:** `src/test/resources/mocks/users.json`, recorded from the real `GET /users`.
  **Recorder:** a JUnit test tagged `record` (excluded from every profile) plus a Maven profile
  `-Precord-mocks` that runs only it: fetch, validate against `schemas/user-list.json` first
  (strict contract), then write the fixture. *(Builder's call on the exact mechanism, as long as the
  contract check comes before the write.)*
- **Visibility:** every API scenario gets an attachment/label `api-mode: mock|real` (Cucumber attach
  + Allure parameter), and a static Cucumber `@BeforeAll` hook prints one line
  (`API mode: mock|real (<API_URL>)`) at run start, so the mode shows in every log, CI included
  (CI calls `./mvnw` directly, not `./run`). *(Designer's call after the builder check.)*
- **Recorder test isolation:** the `record` test is excluded from the default Surefire run and from
  every profile, not only from `unit`/`api`/`ui`.
- **Docs:** the PATCH/DELETE unknown-id quirks are added to `PROJECT_CONTEXT.md` §8 (today they are
  only in the sibling's code).
- **Unit tests:** `unit/MockUsersFilterTest` pins every rule in the table above with no network
  (expected ≈ 9 tests, like the sibling's `mockUsersBackend.spec.ts`).
- **CI:** new job "API tests (mock)": `./mvnw test -Papi -Dmocks=true -Dapi.url=http://127.0.0.1:9`
  (unreachable), with its own report upload. The existing real API job stays (it catches drift).
- **Runner:** `./run` / `.\run` gain an API-mock entry; both scripts change together (`[R-RUN]`).

### 5.2 P1-01 — Special users with Selenium 4 evidence
- **Measure first.** For each of the four users, the builder measures the real behavior on Chrome
  with `ui.inspector()`, snapshots and the `BrowserEventRecorder` (throwaway `zz-*` feature,
  `[R-SCRATCH]`), and records the findings in `AGENTS.md` §4.1 (`[R-INCR]`). Expected glitches to
  check (hypotheses, **not** contracts):
  | User | Hypothesis to measure | Likely evidence |
  |---|---|---|
  | `problem_user` | wrong/broken product images, some cart/form actions misbehave | BiDi network responses for image URLs + DOM `src`/`naturalWidth` |
  | `error_user` | some cart/checkout actions fail | BiDi console errors / JavaScript exceptions + the visible symptom |
  | `performance_glitch_user` | slow login/navigation | Navigation Timing (`performance.getEntriesByType`) and/or BiDi timestamps |
  | `visual_user` | misaligned elements, wrong prices/images | `getRect` geometry vs `standard_user`, prices vs `Product.java` |
- **Triage gate.** After measuring, the builder lists the candidate scenarios (one line each, with
  the measured evidence) and submits them through `[F-TRIAGE]` / `[R-ASK]`. Only approved ones are
  written. The number of scenarios is therefore decided at that gate, not here.
- **Feature:** `src/test/resources/features/ui/special-users.feature` (`@ui`, starts logged out,
  each scenario logs in with its user by Gherkin role, e.g. `Given I am logged in as the "problem" user`).
  `@authenticated` is **not** used: `AuthSession` caches only the standard user's cookie.
  *(Builder's call whether to log in through the UI or inject the user's `session-username`
  cookie; `performance_glitch_user` login itself is likely the glitch, so it logs in through the UI.)*
- **Evidence API:** `BrowserEventRecorder` gains read methods for steps/pages (e.g. console errors,
  JavaScript exceptions, responses matching a URL pattern). A step that relies on BiDi evidence
  **fails** with a clear message when the recorder reports `bidiUnavailable` (anti-goal above).
  Recorder buffers are bounded (80 network / 60 console); the builder checks that a scenario's
  evidence fits, or resets/marks the buffer at the start of the act step.
- **Assertion shape:** the glitch is asserted as known behavior, phrased as a relative rule
  (`[R-TIMELESS]`): e.g. "image responses differ from the catalog's", "login is measurably slower
  than the standard user's" — not "login takes ≥ 5000 ms". The exact rule for each comes from the
  measurement. Timing and geometry baselines are measured from `standard_user` (in the same
  scenario or from a measured reference recorded in `AGENTS.md` §4.1 — builder's call).
- **Cross-browser:** the new scenarios must pass on Chrome, Firefox and Edge. A glitch that measures
  differently per browser is recorded in `PROJECT_CONTEXT.md` §9; a scenario that cannot be made
  browser-agnostic is raised through `[R-ASK]`, never branched silently.

### 5.3 Docs and delivery
- Per item, same turn (`[R-SYNC]`): counts in `PROJECT_CONTEXT.md` §1 and `ROADMAP.md` §1,
  inventory §10 (new §10.x for special users, §10.6 unit count), §7 "Covered" column, README test
  table and architecture section (mock mode, CI job), `AGENTS.md` §1.3/§1.7 for the new commands.
- New rule anchor `[R-MOCK]` in `AGENTS.md` (mock = measured behavior, unknown route fails loudly,
  mode visible in reports), matching the sibling's anchor name.
- Delivered items leave `ROADMAP.md` §2/§5 and become ≤ 3 lines in `LOGS.md` §2 (`[R-BACKLOG]`).
  The dropped BiDi-interception idea becomes a new P2 row so it is not lost.
- **Two deliveries (operator decision):** P1-02 ships first on its own branch and PR, merged to
  `main` with the mock CI job green; P1-01 follows on a second branch and PR. ROADMAP/LOGS are
  synced at each delivery; the README milestone is ticked with the second.
- **`@wip` and commits (operator decision, current rule kept):** P1-01 scenarios are not committed
  while they carry `@wip` (`pre-commit` blocks it, CI excludes it). The cross-browser proof is local:
  the new feature run in isolation on Chrome, Firefox and Edge (3 runs, `[R-RUN]`), then the
  operator's "ok", then `@wip` removal and commit. P1-01 support code (recorder read methods, pages,
  steps) may be committed earlier only if it compiles and carries no `@wip` scenario.

## 6. Order of work
1. **Delivery 1 — P1-02:** mock filter + unit tests → fixture recorder → `Env.MOCKS` + visibility →
   CI job + runner entry → docs → PR.
2. **Delivery 2 — P1-01:** measurement (`zz-*`) → triage gate → scenarios with `@wip` → local
   3-browser runs → operator validation → docs → PR + README milestone.

## 7. Left to the builder
- Class/package names beyond those fixed above; the recorder mechanism for the fixture (§5.1).
- Login mechanism per special user (§5.2), as long as `performance_glitch_user` goes through the UI.
- How the `api-mode` label is attached, as long as it appears in both Cucumber HTML and Allure.
- Wording of the new P2 row for BiDi interception.
