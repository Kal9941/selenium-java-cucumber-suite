# v2 Delivery 1 — Hermetic API Mock Mode Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** `-Dmocks=true` runs the 7 API scenarios unchanged, green, with zero network traffic, against an in-memory stand-in for JSONPlaceholder `/users` that reproduces the real API's measured behavior.

**Architecture:** A REST Assured `Filter` (`MockUsersFilter`) is appended after `ExchangeRecorder` in `UsersApi.request()` when `Env.MOCKS` is true; it answers from a recorded fixture and never calls `ctx.next(...)`. The mode is printed once per run and attached to every API scenario; a new CI job runs the API layer in mock mode against an unreachable `API_URL`.

**Tech Stack:** Java 21, Maven Wrapper, REST Assured 7 (`ResponseBuilder`), Jackson 3 (`tools.jackson`), JUnit Jupiter + AssertJ, Cucumber 8 hooks, Allure 3, GitHub Actions, bash + PowerShell runner.

**Spec:** `docs/superpowers/specs/2026-12-10-v2-hermetic-mode-design.md` (§5.1, §5.3, §6 delivery 1). Delivery 2 (P1-01, special users) gets its own plan **after** its measurement and triage gate (spec §5.2): its scenarios cannot be planned before they are measured.

## Global Constraints
- Java 21; `./mvnw` only; compiler `-Xlint:all -Werror` — every task must compile warning-free.
- **No new dependency** in `pom.xml`.
- English in code, comments, docs and commits (`[R-LANG]`); Conventional Commits, no AI attribution (`[R-COMMIT]`).
- `[R-POM]`: HTTP code lives in `api/*`; steps stay untouched.
- `[R-RUN]`: validate with `-Punit` / `-Papi` only; never the UI matrix or a full regression.
- Never edit `.env`; overrides go on the command line.
- Branch: `feat/api-mock-mode` from `main`; one PR for this delivery (operator decision).
- Package root: `src/test/java/io/github/kal9941/saucedemo/` (abbreviated `…/` below).

## Review Focus
1. **Leak to the network in mock mode** — every mocked request must be answered without a socket. Pinned by: all `MockUsersFilterTest` cases use `baseUri("http://127.0.0.1:9")` (Task 2), and the CI job uses the same unreachable URL (Task 5).
2. **Request body as a POJO, not a String** — `UsersApi.create/replace` pass a `UserPayload` record; the filter must read it whatever REST Assured hands over. Pinned by: Task 2 POST/PUT tests send a `Factories` payload object, not a JSON string.
3. **Shared fixture mutated by one scenario** (3 scenarios run in parallel) — a PATCH must never change what the next GET sees. Pinned by: Task 2 "no persistence" test.
4. **Typo in `-Dmocks`** (`-Dmocks=yes`) silently running against the real API. Pinned by: Task 3 strict-boolean test.
5. **A green mock run mistaken for a real one.** Pinned by: Task 4 verification greps the stdout line and the Allure result for `api-mode`.

---

### Task 1: Measure the quirks and record the fixture

**Files:**
- Create: `…/api/mocks/RecordUsersFixture.java` (name does **not** end in `Test`, so Surefire's `**/*Test.java` and the `unit` profile never pick it up)
- Create: `src/test/resources/mocks/users.json` (generated)
- Modify: `pom.xml` (new profile `record-mocks`)
- Modify: `.agents/PROJECT_CONTEXT.md` §8 (unknown-id quirks)

**Interfaces:**
- Produces: classpath resource `/mocks/users.json` — JSON array of the 10 users exactly as `GET /users` returns them.

- [ ] **Step 0: Branch**

Run: `git switch -c feat/api-mock-mode` from an up-to-date, clean `main`.

- [ ] **Step 1: Measure every rule of spec §5.1 on the real API (`[R-REAL]`)**

Run (Git Bash), one per line, and note status + body:
```bash
API=https://jsonplaceholder.typicode.com
curl -s -o /dev/null -w "%{http_code}\n" $API/users/999999      # expect 404, body {}
curl -s -w " %{http_code}\n" $API/users/abc                       # expect {} 404
curl -s -X POST -H "Content-Type: application/json" -d '{"name":"a","id":99}' -w " %{http_code}\n" $API/users      # expect id 11, 201
curl -s -X PUT  -H "Content-Type: application/json" -d '{"name":"a"}' -w " %{http_code}\n" $API/users/999999       # expect {} 404 (verify: the sibling says 404)
curl -s -X PATCH -H "Content-Type: application/json" -d '{"username":"z"}' -w " %{http_code}\n" $API/users/999999  # expect {"username":"z"} 200
curl -s -X DELETE -w " %{http_code}\n" $API/users/999999          # expect {} 200
```
Expected: every line matches the comment. **Any mismatch → stop and `[R-ASK]`**; do not port a rule the real API contradicts.

- [ ] **Step 2: Record the measured unknown-id quirks in `PROJECT_CONTEXT.md` §8**

Add rows/notes: `PUT /users/:id` unknown → 404 `{}`; `PATCH` unknown → 200, patch echoed only; `DELETE` unknown → 200 `{}`; non-numeric id behaves as unknown. Date them 2026-12-10.

- [ ] **Step 3: Implement `RecordUsersFixture`**

`public final class RecordUsersFixture` with one Jupiter `@Test void recordUsersFixture()`: `GET {Env.API_URL}/users` with REST Assured → require status 200 (else fail with `"GET <url> answered <status>; fixture left untouched"`) → `Contracts.assertContract("user-list", body, "GET /users")` → only then write pretty-printed JSON + trailing newline to `Path.of("src/test/resources/mocks/users.json")` (Surefire's working dir is the project root) and print `Recorded <n> users from <url> into src/test/resources/mocks/users.json`.

- [ ] **Step 4: Add the `record-mocks` profile**

```xml
<!-- Refreshes the mock-mode fixture from the real API (contract checked before writing). -->
<profile>
  <id>record-mocks</id>
  <properties>
    <test>RecordUsersFixture</test>
  </properties>
</profile>
```

- [ ] **Step 5: Record and verify**

Run: `./mvnw test -Precord-mocks`
Expected: `BUILD SUCCESS`, the "Recorded 10 users" line, `src/test/resources/mocks/users.json` with 10 objects.
Run: `./mvnw test -Punit`
Expected: `Tests run: 26, Failures: 0` (the recorder is not part of the unit run).

- [ ] **Step 6: Commit**

```bash
git add docs/superpowers pom.xml src/test/java/io/github/kal9941/saucedemo/api/mocks/RecordUsersFixture.java src/test/resources/mocks/users.json .agents/PROJECT_CONTEXT.md
git commit -m "test(api): record the JSONPlaceholder users fixture for mock mode"
```

---

### Task 2: `MockUsersFilter` pinned by unit tests

**Files:**
- Create: `…/api/mocks/MockUsersFilter.java`
- Test: `…/unit/MockUsersFilterTest.java`

**Interfaces:**
- Consumes: resource `/mocks/users.json` (Task 1).
- Produces: `public final class MockUsersFilter implements io.restassured.filter.Filter` with `public MockUsersFilter()`; the fixture is loaded once, statically, and never mutated.

- [ ] **Step 1: Write the failing tests**

All tests build requests as `given().baseUri("http://127.0.0.1:9").contentType(JSON).accept(JSON).filter(new MockUsersFilter())` (port 9 is closed: any leak fails with a connection error). Tests, with `@DisplayName` "Should …" like `ContractsTest`:

| Test | Assertions |
|---|---|
| `shouldKeepFixtureValidAgainstListContract` | `Contracts.assertContract("user-list", <fixture as string>, "GET /users")` does not throw |
| `shouldListTheRecordedUsers` | `GET /users` → 200; JSON array size 10; `contentType()` equals `application/json; charset=utf-8` |
| `shouldAnswerKnownIdAnd404EmptyForUnknownOrNonNumeric` | `GET /users/1` → 200, `id` 1; `GET /users/999999` → 404, body `{}`; `GET /users/abc` → 404, body `{}` |
| `shouldEchoPayloadWithNextIdAndOverwritePayloadId` | POST a `Factories` `UserPayload` → 201, every payload field echoed, `id` 11; POST a map with `"id": 99` → `id` 11 |
| `shouldReplaceKnownUserAnd404UnknownOnPut` | PUT `/users/1` with a `UserPayload` → 200, fields echoed, `id` 1; PUT `/users/999999` → 404 `{}` |
| `shouldMergePatchAndEchoOnlyPatchForUnknownId` | PATCH `/users/1` `{"username":"z"}` → 200, `username` "z", `email` equals fixture user 1's email; PATCH `/users/999999` → 200, body equals exactly `{"username":"z"}` |
| `shouldAnswer200EmptyOnDeleteForAnyId` | DELETE `/users/1` and `/users/999999` → 200, `{}` |
| `shouldNotPersistAnythingBetweenRequests` | POST, PATCH `/users/1` username "z" → then `GET /users` size 10 and `GET /users/1` username equals the fixture's |
| `shouldFailLoudlyOnARequestItDoesNotMock` | `GET /posts` and `DELETE /users` throw; message contains `No mock for GET /posts` and `[R-REAL]` |
| `shouldLetTheExchangeRecorderSeeTheMockedExchange` | filters `new ExchangeRecorder()` then `new MockUsersFilter()`; after `GET /users/1`, `recorder.exchanges()` has 1 entry with `status` 200 and `recorder.lastOperation()` equals `GET /users/:id` |

- [ ] **Step 2: Run to verify they fail**

Run: `./mvnw test -Punit -Dtest=MockUsersFilterTest`
Expected: compilation failure — `MockUsersFilter` does not exist.

- [ ] **Step 3: Implement `MockUsersFilter`**

- Rules exactly as spec §5.1's table; route match `^/users(?:/([^/?#]+))?$` on the request path (strip `Env.API_URL`/base URI; use `request.getURI()` → `URI.getPath()`); numeric segment matched against fixture ids, non-numeric = unknown.
- Body in: `request.getBody()` may be a `String` or an object — parse a `String` with Jackson, otherwise `valueToTree` it; a non-object body counts as `{}`.
- Body out: always a fresh `ObjectNode`/`ArrayNode` (`deepCopy()` of the static fixture), serialized to a string; response via `new ResponseBuilder().setStatusCode(..).setContentType("application/json; charset=utf-8").setBody(..).build()`. Never call `ctx.next(...)`.
- Unsupported: `throw new UnsupportedOperationException("[mocks] No mock for " + method + " " + path + ". Measure it on the real API first ([R-REAL]) and add the rule to MockUsersFilter.")`.
- Javadoc in the style of `ExchangeRecorder`, naming `PROJECT_CONTEXT.md` §8 as the source of the rules.

- [ ] **Step 4: Run to verify they pass**

Run: `./mvnw test -Punit`
Expected: `Tests run: 36, Failures: 0, Errors: 0` (26 + 10), `BUILD SUCCESS`, no compiler warnings.

- [ ] **Step 5: Commit**

```bash
git add src/test/java/io/github/kal9941/saucedemo/api/mocks/MockUsersFilter.java src/test/java/io/github/kal9941/saucedemo/unit/MockUsersFilterTest.java
git commit -m "feat(api): add a hermetic MockUsersFilter pinned to the measured API behavior"
```

---

### Task 3: `Env.MOCKS` switch wired into `UsersApi`

**Files:**
- Modify: `…/config/Env.java`
- Modify: `…/api/UsersApi.java:24-30` (`request()`)
- Test: `…/unit/EnvTest.java`

**Interfaces:**
- Consumes: `MockUsersFilter()` (Task 2).
- Produces: `public static final boolean Env.MOCKS` (key `MOCKS`, `-Dmocks`, default `false`); `public static boolean Env.strictBoolean(String key, String value)`.

- [ ] **Step 1: Write the failing tests** (`EnvTest`)

| Test | Assertions |
|---|---|
| `shouldAcceptTrueAndFalseInAnyCase` | `strictBoolean("MOCKS", "true")` → true; `"FALSE"` → false |
| `shouldRejectAnythingElse` | `strictBoolean("MOCKS", "yes")` throws `IllegalStateException` with message `Invalid environment: MOCKS must be true or false, got 'yes'` |

- [ ] **Step 2: Run to verify they fail**

Run: `./mvnw test -Punit -Dtest=EnvTest`
Expected: compilation failure — `strictBoolean` does not exist.

- [ ] **Step 3: Implement**

`Env.strictBoolean` trims and compares case-insensitively; `MOCKS = strictBoolean("MOCKS", get("MOCKS", "false"))`. `HEADLESS` stays as is (`[R-DELTA]`). In `UsersApi.request()`, keep `.filter(recorder)` and add `.filter(new MockUsersFilter())` after it only when `Env.MOCKS` (order matters: the recorder must see the mocked exchange).

- [ ] **Step 4: Verify unit + both API modes**

Run: `./mvnw test -Punit` → Expected: `Tests run: 38, Failures: 0`.
Run: `./mvnw test -Papi` → Expected: 7 scenarios passed (real API, unchanged).
Run: `./mvnw test -Papi -Dmocks=true -Dapi.url=http://127.0.0.1:9` → Expected: 7 scenarios passed.
Run: `./mvnw test -Papi -Dmocks=yes` → Expected: fails fast with `Invalid environment: MOCKS must be true or false, got 'yes'`.

- [ ] **Step 5: Commit**

```bash
git add src/test/java/io/github/kal9941/saucedemo/config/Env.java src/test/java/io/github/kal9941/saucedemo/api/UsersApi.java src/test/java/io/github/kal9941/saucedemo/unit/EnvTest.java
git commit -m "feat(api): switch the users API to the mock filter with -Dmocks=true"
```

---

### Task 4: Make the mode visible

**Files:**
- Modify: `…/hooks/Hooks.java`

**Interfaces:**
- Consumes: `Env.MOCKS`, `Env.API_URL`.

- [ ] **Step 1: Add the run-start line**

`@io.cucumber.java.BeforeAll public static void announceApiMode()` prints exactly `API mode: mock (no network)` when `Env.MOCKS`, else `API mode: real (<Env.API_URL>)`.

- [ ] **Step 2: Add the per-scenario label**

`@Before(value = "@api", order = 0) public void labelApiMode(Scenario scenario)`: `scenario.attach("api-mode: mock|real", "text/plain", "api-mode")` and `io.qameta.allure.Allure.parameter("api-mode", "mock"|"real")`.

- [ ] **Step 3: Verify**

Run: `./mvnw test -Papi -Dmocks=true -Dapi.url=http://127.0.0.1:9`
Expected: 7 passed; stdout contains `API mode: mock (no network)`; `grep -l '"api-mode"' target/allure-results/*-result.json | wc -l` prints 7; `target/cucumber/report.html` contains `api-mode: mock`.
Run: `./mvnw test -Papi` → stdout contains `API mode: real (https://jsonplaceholder.typicode.com)`.
If `Allure.parameter` does not land in the result JSON from a hook, stop and `[R-ASK]` (do not switch to another Allure API blindly — `[R-DIAG]`).

- [ ] **Step 4: Commit**

```bash
git add src/test/java/io/github/kal9941/saucedemo/hooks/Hooks.java
git commit -m "feat(api): show the API mode in the run log and in every API scenario"
```

---

### Task 5: CI job and runner entry

**Files:**
- Modify: `.github/workflows/selenium.yml` (new job after `api`)
- Modify: `run`, `run.ps1` (change both together)

- [ ] **Step 1: Add the CI job**

Job id `api-mock`, name `API tests (mock)`, same shape as `api` (needs `quality-gates`, `timeout-minutes: 10`, setup-java, wrapper warm-up), run step `./mvnw -B -ntp test -Papi -Dmocks=true -Dapi.url=http://127.0.0.1:9`, upload artifact `reports-api-mock` with the same paths.

- [ ] **Step 2: Add the runner option**

New flag `--mock` (both scripts) → appends `-Dmocks=true -Dapi.url=http://127.0.0.1:9`; allowed only with layer `api` (otherwise `die "--mock applies to the API layer: ./run api --mock"`). Interactive menu: after picking "API scenarios", ask `API target?` with `Real JSONPlaceholder` / `Mock (no network)`. Add the flag to the usage text. The printed Maven command must show the two `-D` flags.

- [ ] **Step 3: Verify**

Run: `./run api --mock` → Expected: printed command contains `-Dmocks=true -Dapi.url=http://127.0.0.1:9`; 7 passed.
Run: `./run ui --mock` → Expected: exits with the `--mock applies to the API layer` message, no Maven run.
Run: `.\run api --mock` (PowerShell) → Expected: same as bash.
Run: `node scripts/lint-agents.js` is unaffected here; CI YAML is checked on the PR run.

- [ ] **Step 4: Commit**

```bash
git add .github/workflows/selenium.yml run run.ps1
git commit -m "ci: run the API scenarios in hermetic mock mode"
```

---

### Task 6: Docs sync and delivery

**Files:**
- Modify: `.agents/AGENTS.md` (cold: new `§3.7 [R-MOCK]` + Reading-map row; §1.3 hot line for `-Dmocks`/`./run api --mock` and `-Precord-mocks`, keeping the hot part under the lint ceiling)
- Modify: `.agents/PROJECT_CONTEXT.md` §1 (unit 26 → 38, total 61 → 73, executions 117 → 129), §3 (`api/mocks/`, `resources/mocks/`), §4 (`MOCKS`), §10.0 + §10.6 (new unit tests)
- Modify: `.agents/ROADMAP.md` §1 counts; P1-02 leaves §2/§5; new P2 row "BiDi network interception" (spec §5.3)
- Modify: `.agents/LOGS.md` §2 (≤ 3 lines for P1-02)
- Modify: `README.md` (test distribution table, architecture/CI section, commands; milestone **not** ticked — it waits for delivery 2)

- [ ] **Step 1: Apply the edits above.** `[R-MOCK]` text: mock = measured behavior of the real API, quirks included; unknown route fails loudly; mode visible in log and reports; fixture refreshed only with `-Precord-mocks` (contract first); the real API job stays to catch drift.

- [ ] **Step 2: Verify**

Run: `node scripts/lint-agents.js` → Expected: green.
Run: `./mvnw test -Punit` → Expected: `Tests run: 38, Failures: 0`.
Run: `grep -rn "@wip\|@zz" src/test/resources/features/; find src -name "zz-*"` → Expected: no output.
Confirm the actual unit count from the Surefire output matches what the docs now say; fix the docs if not.

- [ ] **Step 3: Commit, push, PR**

```bash
git add .agents README.md
git commit -m "docs: record the hermetic API mock mode (P1-02)"
git push -u origin feat/api-mock-mode
gh pr create --title "feat(api): hermetic API mock mode (v2, P1-02)" --body "<summary of tasks 1-6, commands, CI job; no AI attribution>"
```
Expected: PR open; CI jobs `quality-gates`, `api`, `api-mock` and the UI matrix green. Merge is the operator's call.
