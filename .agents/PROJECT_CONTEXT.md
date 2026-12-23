# PROJECT_CONTEXT.md — Architecture and Domain Master Context · selenium-java-cucumber-suite

> **Updated:** 2026-12-23 · Working rules: `AGENTS.md` · Status and backlog: `ROADMAP.md` · History: `LOGS.md`.
> **How to read:** hot down to `<!-- end-hot -->` (§1–§5) plus §10.0 `[HOT]`; the rest is cold, opened on demand via the **Reading map** below. Numbering preserved.

## Reading map (on demand)
> **Hot** = §1–§5 + §10.0 (index, `[HOT]`). **Cold** = §6–§9 and §10.1+; open with `Grep` (route, title, file).

| Section (cold) | Answers | Read when |
|---|---|---|
| §6 Business rules | SauceDemo rules: login, cart, checkout, tax | the task touches that rule; before stating expected behavior |
| §7 Users and access | which demo user does what | a scenario needs a specific user behavior |
| §8 Contracts per route | status, fields, quirks measured on JSONPlaceholder | **always** before writing against a route: `Grep` the route |
| §9 Cross-browser behavior | differences measured between Chrome, Firefox and Edge | a scenario fails on one browser only |
| §10.1+ Inventory | each scenario with location and what it validates | duplicate check before creating; impact of a change |

---

## 1. Overview and canonical count
Selenium 4 + Java + Cucumber counterpart of `cypress-bdd-suite` and `playwright-e2e-suite`: Web E2E on [SauceDemo](https://www.saucedemo.com) and REST API on [JSONPlaceholder](https://jsonplaceholder.typicode.com), with the same scenarios (titles match the Playwright tests 1:1) and the same failure tooling.

| Feature / class | Tests | Scope | Notes |
|---|---|---|---|
| `features/ui/login.feature` | 12 | authentication, required fields, direct-access guard, 5 security payloads | starts logged out |
| `features/ui/inventory.feature` | 5 | catalog, 3 sort orders, logout | `@authenticated` |
| `features/ui/cart.feature` | 6 | add/remove, badge, button state, persistence | `@authenticated` |
| `features/ui/checkout.feature` | 5 | purchase, totals oracle, 3 required fields | `@authenticated` |
| `features/ui/special-users.feature` | 14 | problem/error/performance glitch/visual users' deliberate glitches with BiDi evidence and geometry | logged out, login per role |
| `features/ui/browser-control.feature` | 6 | failing images and telemetry, offline cart, phone screen, order PDF, through WebDriver BiDi | Selenium-only: no counterpart in the Playwright suite |
| `features/ui/advanced-interaction.feature` | 11 | keyboard only, hover, mouse wheel, relative position, several tabs | Selenium-only: no counterpart in the Playwright suite |
| `features/ui/selenium-capabilities.feature` | 9 | forms, shadow DOM, frame, drag and drop, upload, download, passkey on the Selenium test pages | the passkey scenario does not run on Firefox (`@no-firefox`) |
| `features/ui/accessibility.feature` | 7 | axe-core on 7 pages, no serious or critical violation | axe-core; Selenium-only |
| `features/ui/visual.feature` | 4 | inventory and cart against a reference image per browser; the visual user must differ | Selenium-only |
| `features/api/users.feature` | 7 | GET list/one/404, POST, PUT, PATCH, DELETE with strict contracts | `@api` |
| `unit/*Test.java` | 69 | classifier (14), locator parsing (4), trace refinement (4), contracts (4), mock filter (10), env (4), command log (13), failure log (2), repetition harness (10), image comparison (4) | framework self-tests, no browser |
| Subtotal UI | 79 | `features/ui/*.feature` | |
| Subtotal API | 7 | `features/api/*.feature` | |
| Subtotal unit | 69 | `unit/*Test.java` | |
| **Total** | **155** | 78 UI × 3 browsers + 1 UI × 2 (`@no-firefox`) + 7 API + 69 unit = **312 executions** | the CI Grid job repeats the 79 on Chrome, not counted <!-- R-COUNT --> |

Current exceptions (`@wip`, skipped, intentionally red): see `ROADMAP.md` §1. History: `LOGS.md`.

---

## 2. Tech stack
- Java 21 (Temurin) · Maven 3.10.3 through the Maven Wrapper · compiler with `-Xlint:all -Werror`.
- Selenium 4.54 (Selenium Manager resolves drivers; WebDriver BiDi for network/console capture and browser control).
- Cucumber 8.1 on the JUnit Platform 6.1 (Suite engine) · PicoContainer for per-scenario state · JUnit Jupiter for unit tests.
- REST Assured 7 · networknt json-schema-validator 3 (draft-07) · Jackson 3 · AssertJ · DataFaker 3 · dotenv-java · PDFBox 3 (text of printed pages) · axe-core for Selenium 4.14 (without its `webdrivermanager`).
- Reports: Allure 3 (`allure-cucumber8-jvm`), Cucumber HTML + JUnit XML, failure artifacts. CI: GitHub Actions.

---

## 3. Directory structure
```text
.agents/                       ACF governance (this folder) + skills/
.github/workflows/selenium.yml quality gates → API job + API mock job + UI matrix (chrome, firefox, edge) + Grid job → Allure report on GitHub Pages (main)
.mvn/wrapper/ mvnw mvnw.cmd    Maven Wrapper (Maven 3.10.3, checksum-pinned)
run run.ps1                    runner shortcut (menu + arguments), bash and PowerShell twins
docker-compose.yml             Selenium Grid: hub + 3 nodes of one browser per profile
scripts/lint-agents.js         docs lint for .agents/
scripts/ci-warm-up-maven.sh    CI only: installs the wrapper's Maven, with a mirror as fallback
src/test/java/io/github/kal9941/saucedemo/
  RunCucumberTest.java         Suite entry point (glue: steps, hooks)
  RepeatScenario.java          repetition harness (-Prepeat): N launcher runs, one at a time
  RepeatPlan.java              its pure rules: selection, per-repetition reports, verdict, tally
  config/                      Env (validated configuration), Browser
  data/                        Users, Product (catalog oracle), SocialNetwork, TestFiles, Baselines (reference images), Factories (DataFaker), SecurityPayloads
  driver/                      DriverFactory (Chrome/Firefox/Edge, local or Grid), AuthSession (login once, reuse cookie),
                               BrowserControl (BiDi: request faults, offline, viewport, print), BrowserTabs,
                               Downloads, VirtualPasskeys (virtual authenticator)
  pages/                       UiComponent, BasePage, Header/FooterComponent, Keyboard, Login, Inventory, ProductDetails, Cart, Checkout*
  pages/testpages/             pages of the Selenium project (selenium.dev/selenium/web)
  api/                         UsersApi (Service Object), ExchangeRecorder, Contracts (JSON Schema)
  api/mocks/                   MockUsersFilter (hermetic /users mock), RecordUsersFixture (fixture recorder)
  context/                     UiSession, ApiSession (PicoContainer, one per scenario)
  steps/                       step definitions + ParameterTypes
  hooks/                       Hooks (browser lifecycle, session reuse, failure artifacts)
  diagnostics/                 classifier, failure trace, BiDi recorder, DOM probe, artifacts, listener,
                               inspector, CommandLog (WebDriverListener via EventFiringDecorator),
                               DialogSpy (BiDi preload script)
  support/                     Money, Eventually, FileTrees, PdfText
  unit/                        framework self-tests (Jupiter)
src/test/resources/
  features/ui/ features/api/   Gherkin
  baselines/<browser>/*.png    reference images of the visual checks
  schemas/                     JSON Schemas (draft-07, additionalProperties: false)
  mocks/users.json             recorded JSONPlaceholder users fixture (mock mode)
  diagnostics/dom-probe.js     in-page probe (same logic as the Playwright suite)
  junit-platform.properties    Cucumber plugins and parallelism
reports/ target/               generated (git-ignored)
```

---

## 4. Environment variables and configuration
- Resolution order per key (`config/Env.java`): `-D<lower.dotted>` system property → environment / `.env` → default. Invalid values fail fast.
- `BASE_URL` (`-Dbase.url`, default `https://www.saucedemo.com`), `API_URL` (`-Dapi.url`, default `https://jsonplaceholder.typicode.com`), `SAUCE_PASSWORD` (default `secret_sauce`).
- `MOCKS` (`-Dmocks`, strict `true` | `false`, default `false`) — `true` serves `/users` from `MockUsersFilter` with no network (`AGENTS.md` `[R-MOCK]`).
- `UPDATE_BASELINES` (`-Dupdate.baselines`, strict, default `false`) — `true` writes the reference images instead of comparing (`AGENTS.md` `[R-AFP]`).
- `BROWSER` (`-Dbrowser`, `chrome` | `firefox` | `edge`, default `chrome`), `HEADLESS` (`-Dheadless`, default `true`; `false` on the Grid).
- `GRID_URL` (`-Dgrid.url`, default none = local browser) runs the browsers on a Selenium Grid; `VIDEO` (`-Dvideo`, `failed` | `all` | `off`, default `failed`) says which Grid sessions keep their video in `reports/videos/`.
- `SESSION_LABEL` (`-Dsession.label`) — namespaces `reports/failures/` and `reports/trace/` (default `session-pid-<pid>`).
- Tag selection: `cucumber.filter.tags` (default `not @wip and not @no-<browser>`; profiles `api`/`ui` narrow it). A scenario a browser cannot run is tagged `@no-<browser>`, with the reason in §9.
- `TEST_PAGES_URL` (`-Dtest.pages.url`, default `https://www.selenium.dev/selenium/web`): the Selenium test pages. Name filter: `-Dcucumber.filter.name`.
- Waits: explicit 10 s per element, page load 15 s, script 10 s, implicit 0; `Eventually` retries value assertions for 5 s.

---

## 5. Architecture
- **Per-scenario browser:** `@Before("@ui")` starts a fresh driver (1280×720, headless by default, BiDi on); `@After("@ui")` quits it. No state leaks between scenarios.
- **Session reuse:** `@authenticated` → `AuthSession` logs in through the UI once, caches the `session-username` cookie (renewed after 8 min) and injects it into later scenarios.
- **State injection:** PicoContainer builds `UiSession`/`ApiSession` per scenario; steps never build drivers, pages or clients.
- **Failure pipeline:** `FailureListener` keeps the error → `@After` (order 20000) collects the trace, classifies, refines with the trace and writes/attaches artifacts → `FailureListener` consolidates at run end (`AGENTS.md` §5).
- **Oracles:** expected values come from `data/Product.java` (catalog, prices, tax rate) and the JSON Schemas, never from the screen or response under test.

---

<!-- end-hot -->

## 6. Business rules (SauceDemo)
- Login requires username then password, in that order of validation; `locked_out_user` gets "Sorry, this user has been locked out."
- Protected pages without a session show "You can only access '/<page>' when you are logged in." on the login page.
- Cart content persists across reloads (localStorage); the badge counts items and disappears at zero.
- Checkout step one requires first name, last name and postal code, validated in that order.
- Tax is 8% of the item total, rounded half up to cents; total = item total + tax.

## 7. Users and access
| User | Behavior | Covered |
|---|---|---|
| `standard_user` | baseline | all features |
| `locked_out_user` | rejected at login | `login.feature` |
| `problem_user`, `performance_glitch_user`, `error_user`, `visual_user` | known glitches | `special-users.feature` |

## 8. Contracts per route (JSONPlaceholder, measured 2026-12-10)
| Route | Status | Body | Schema |
|---|---|---|---|
| `GET /users` | 200 | array of 10 users | `user-list.json` → `user.json` |
| `GET /users/:id` | 200 / 404 | user / `{}` | `user.json` / `empty-object.json` |
| `POST /users` | 201 | payload echo + `id` 11 | `mutated-user.json` |
| `PUT /users/:id` | 200 | payload echo + same `id` | `mutated-user.json` |
| `PATCH /users/:id` | 200 | full user merged with the patch | `user.json` |
| `DELETE /users/:id` | 200 | `{}` | `empty-object.json` |

Unknown or non-numeric id (e.g. `999999`, `abc`), measured 2026-12-10:
- `PUT /users/:id` → 404 `{}`.
- `PATCH /users/:id` → 200, the patch echoed only (no merge).
- `DELETE /users/:id` → 200 `{}`.
- A non-numeric id behaves as an unknown one (`GET` → 404 `{}`).
- A leading-zero id (`/users/01`, also `001`, `1.0`, `+1`) answers 404 `{}` (measured 2026-12-10).
- `POST /users` ignores a client `id`: the response `id` is always 11.

## 9. Cross-browser behavior
- Chrome 158: `driver.get` to an unreachable URL does not throw with BiDi enabled (`AGENTS.md` §4.2).
- Firefox and Edge: the 28 first UI scenarios pass with the same code, no browser-specific branch (first regression, 2026-12-10). Firefox is the slowest (73 s vs 36 s Chrome, 48 s Edge, 3 in parallel).
- The 14 `special-users.feature` scenarios behave the same on Chrome, Firefox and Edge, no browser-specific branch (2026-12-11).
- The 11 `advanced-interaction.feature` cases pass on Chrome, Firefox and Edge, no browser-specific branch (2026-12-23).
- On the Grid (docker-selenium 4.54.0-20261124), `browser-control` and `advanced-interaction` behave as on local browsers on the 3 of them (2026-12-23).
- `selenium-capabilities.feature` passes on the 3 browsers, local and Grid (2026-12-23), except the passkey: on Firefox 160/161 the registration with a virtual authenticator never answers (script timeout, 10 s), local and Grid → `@no-firefox`.
- Firefox ignores `sendKeys` on `input type=color`; Chrome and Edge accept it.
- `accessibility.feature` and `visual.feature` pass on the 3 browsers, local (Windows) and Grid (Linux), with the same reference images (2026-12-23).

## 10. Inventory

### 10.0 Index `[HOT]`
| Area | Location | Count |
|---|---|---|
| Authentication | §10.1 `login.feature` | 12 |
| Inventory | §10.2 `inventory.feature` | 5 |
| Cart | §10.3 `cart.feature` | 6 |
| Checkout | §10.4 `checkout.feature` | 5 |
| API /users | §10.5 `users.feature` | 7 <!-- R-COUNT: API --> |
| Framework self-tests | §10.6 `unit/*Test.java` | 69 <!-- R-COUNT: unit --> |
| Special users | §10.7 `special-users.feature` | 14 |
| Browser control (BiDi) | §10.8 `browser-control.feature` | 6 |
| Advanced interaction | §10.9 `advanced-interaction.feature` | 11 |
| Selenium capabilities | §10.10 `selenium-capabilities.feature` | 9 |
| Accessibility | §10.11 `accessibility.feature` | 7 |
| Visual comparison | §10.12 `visual.feature` | 4 |

### 10.1 `features/ui/login.feature`
| # | Line | Scenario | Validates |
|---|---|---|---|
| 1 | 8 | Should log in with valid credentials and land on the inventory | title + URL |
| 2 | 12 | Should reject a locked out user | message + no navigation |
| 3 | 17 | Should reject invalid credentials | message |
| 4 | 21 | Should require the username when both fields are empty | field order |
| 5 | 25 | Should require the password when only the username is provided | message |
| 6 | 29 | Should require the username when only the password is provided | message |
| 7 | 33 | Should block direct access to the inventory without a session | guard message |
| 8–12 | 42 | Should reject `<payload>` without executing or leaking it (5 examples) | message, no navigation, no JS dialog |

### 10.2 `features/ui/inventory.feature`
| # | Line | Scenario | Validates |
|---|---|---|---|
| 1 | 7 | Should list the full product catalog | count + names vs catalog |
| 2 | 10 | Should sort products by price from low to high | order + completeness |
| 3 | 15 | Should sort products by price from high to low | order + completeness |
| 4 | 20 | Should sort products by name from Z to A | order |
| 5 | 24 | Should log out and return to the login page | session really gone |

### 10.3 `features/ui/cart.feature`
| # | Line | Scenario | Validates |
|---|---|---|---|
| 1 | 7 | Should add an item and show it in the cart | badge + cart content |
| 2 | 14 | Should remove an item from the cart page and clear the badge | badge gone + empty |
| 3 | 21 | Should increment the badge for each item added | 1 → 2 |
| 4 | 27 | Should toggle the product button to "Remove" after adding it | button state |
| 5 | 32 | Should remove an item from the inventory and restore "Add to cart" | badge + button |
| 6 | 38 | Should keep the cart after a page reload | persistence |

### 10.4 `features/ui/checkout.feature`
| # | Line | Scenario | Validates |
|---|---|---|---|
| 1 | 11 | Should complete a purchase from cart to order confirmation | confirmation + badge cleared |
| 2 | 17 | Should calculate item total, 8% tax and grand total correctly | catalog oracle in `BigDecimal` |
| 3–5 | 23 | Should require `<field>` before continuing (firstName, lastName, postalCode) | message + stays on step one |

### 10.5 `features/api/users.feature`
| # | Line | Scenario | Validates |
|---|---|---|---|
| 1 | 6 | Should list users with a valid contract (GET) | 200, JSON, contract, unique ids |
| 2 | 13 | Should fetch a single user by id (GET) | 200, contract, id |
| 3 | 19 | Should return 404 for a user that does not exist (GET) | 404, `{}` |
| 4 | 24 | Should create a user and echo the payload (POST) | 201, echo + generated id |
| 5 | 31 | Should replace a user (PUT) | 200, echo + same id |
| 6 | 38 | Should partially update a user and keep the other fields (PATCH) | 200, full user, new username |
| 7 | 45 | Should delete a user (DELETE) | 200, `{}` |

### 10.6 Framework self-tests (`src/test/java/.../unit/`)
| Class | Tests | Validates |
|---|---|---|
| `FailureClassifierTest` | 14 | 12 real Selenium/REST Assured messages → category; cause chain; every diagnosis has an action |
| `LocatorFromErrorTest` | 4 | the 3 locator shapes in Selenium errors + no locator |
| `RefineWithTraceTest` | 4 | hidden element, browser error page, real not-found, other categories untouched |
| `ContractsTest` | 4 | valid payload, extra field, malformed email, all violations listed |
| `MockUsersFilterTest` | 10 | every route and the §8 quirks (unknown id, PATCH echo, POST id 11), unknown route fails loudly, no network |
| `EnvTest` | 4 | `-Dmocks` strict true/false, default false; `-Dvideo` modes and the rejection of an unknown one |
| `CommandLogTest` | 13 | line format, collapsed repeats and poll cycles (find + isDisplayed [+ isEnabled]), a non-repeating pair kept, masked secrets (known secret, unreadable field type), untyped field shown, last 50 of 200, error by simple name, locator of found/unknown elements, `Actions` gestures as `[n actions]`, isolation |
| `FailureLogFormatTest` | 2 | `Last commands:` block in `last-failure.log`, absent without commands |
| `ImageDiffTest` | 4 | equal images, small color change ignored, changed pixel counted and marked, size difference counted |
| `RepeatPlanTest` | 10 | refuses no filter / < 1, per-repetition reports, verdict by started tests, engine failure vs no match, tally, `-rNN` label, login cache reset (seeded first), report to open, earlier repetitions cleared |

### 10.7 `features/ui/special-users.feature`
| # | Line | Scenario | Validates |
|---|---|---|---|
| 1 | 4 | Should show the 404 placeholder image for every product to the problem user | every image is the `sl-404` asset, served 200 (BiDi) |
| 2 | 9 | Should ignore every sort order for the problem user without any error | 3 sorts keep A–Z, no dialog, no page error |
| 3 | 26 | Should silently drop the add-to-cart clicks of odd inventory ids for the problem user | badge counts only even ids, odd ones still offer Add to cart, no error |
| 4 | 33 | Should not keep the typed last name of the problem user and block the checkout | empty last name, "Error: Last Name is required", stays on step one |
| 5 | 42 | Should warn that sorting is broken when the error user sorts the products | JS dialog "Sorting is broken!…", selection stays A–Z |
| 6 | 49 | Should raise a page error for every add-to-cart click of an odd inventory id for the error user | one "Failed to add item to the cart." page error per odd id, badge counts even ids |
| 7 | 55 | Should let the error user continue the checkout without a last name | empty last name yet the overview is shown |
| 8 | 63 | Should not complete the order for the error user | Finish stays on the overview, no confirmation, `TypeError` page error |
| 9 | 73 | Should log the performance glitch user in at least 3 seconds slower than the standard user | login time relative to the standard user (≥ 3000 ms longer) |
| 10 | 79 | Should show inventory prices that are not the catalog prices to the visual user | displayed prices differ from the catalog |
| 11 | 83 | Should charge the catalog price at checkout even though the visual user sees another price | item total is the catalog price, not the shown one |
| 12 | 92 | Should show the 404 placeholder image only for the first product to the visual user | only the first image is the `sl-404` asset |
| 13 | 96 | Should misalign the add-to-cart button of the last product for the visual user | last button x differs from its column mate |
| 14 | 100 | Should move the cart icon out of line with the menu button for the visual user | vertical centers differ by more than 2 px |

### 10.8 `features/ui/browser-control.feature`
| # | Line | Scenario | Validates |
|---|---|---|---|
| 1 | 8 | Should keep the catalog usable when the product images are unavailable | 6 broken images keep the product name as alternative text, 503 simulated with `provideResponse`; adding to the cart still works |
| 2 | 16 | Should log in while the telemetry service is unreachable | login lands on Products; every `events.backtrace.io` call fails (`failRequest`), none answered |
| 3 | 24 | Should keep the cart working while the browser is offline | offline emulation proven by a failing fetch; add to cart, badge and cart page still work |
| 4 | 36 | Should list the products in one column on a phone screen | 2 columns at 1280×720, 1 at 390×844 (`setViewport`) |
| 5 | 42 | Should open the side menu over the whole phone screen and log out from it | menu as wide as the page, Logout works from it |
| 6 | 53 | Should print the order confirmation to PDF | text of the printed PDF (`browsingContext.print`, PDFBox) has the confirmation; PDF attached to the report |

### 10.9 `features/ui/advanced-interaction.feature`
| # | Line | Scenario | Validates |
|---|---|---|---|
| 1 | 8 | Should log in using only the keyboard | Tab reaches both fields and the button; Enter logs in |
| 2 | 14 | Should add a product to the cart using only the keyboard | Tab + Enter on the button; badge and "Remove" |
| 3 | 22 | Should complete the checkout using only the keyboard | cart page → form → Finish without the mouse; confirmation + badge cleared |
| 4 | 36 | Should highlight the product name under the mouse | the hovered name changes color, the other 5 keep theirs |
| 5 | 42 | Should reach the footer with the mouse wheel | footer out of view first, fully in view after the wheel (`scrollByAmount`) |
| 6 | 48 | Should show each price below its name and the cart button beside it | 6 products by relative locators vs the catalog price and slug |
| 7–9 | 55 | Should open `<network>` in a new tab and keep the store open | link address, host of the new tab, inventory still there after closing it (3 examples) |
| 10 | 68 | Should show in one tab the cart changed in another | removal in tab 2 seen in tab 1 after a reload: badge and button |
| 11 | 80 | Should require a new login in every tab after logging out in one | guard message in the first tab |

### 10.10 `features/ui/selenium-capabilities.feature`
| # | Line | Scenario | Validates |
|---|---|---|---|
| 1 | 8 | Should submit every kind of form field | text, password, textarea, list, datalist, checkbox, radio, color, date and range arrive as chosen |
| 2 | 14 | Should not change disabled and read-only fields | typing changes only the editable field |
| 3 | 21 | Should tick a checkbox inside a shadow root | not found from the document; ticked through `getShadowRoot` |
| 4 | 27 | Should submit a form inside a frame without leaving the page | result only in the frame, page and heading kept |
| 5 | 34 | Should drop a box on its target | "dropped" reported and the box overlaps the target |
| 6 | 41 | Should tell right click and double click apart | the page names each gesture |
| 7 | 50 | Should hand the content of a chosen file to the page | name and content read by the page (`LocalFileDetector` on the Grid) |
| 8 | 55 | Should download files with their content intact | 3 names and bytes equal to the server copy (BiDi folder locally, managed downloads on the Grid) |
| 9 | 67 | Should register a passkey and log in with it | `@no-firefox`; one passkey for the site, login accepted |

### 10.11 `features/ui/accessibility.feature`
| # | Line | Scenario | Validates |
|---|---|---|---|
| 1 | 6 | Should have no serious or critical violation on the login page | axe-core on the login page |
| 2 | 11 | Should have no serious or critical violation on the <page> page | Outline × 6: inventory, product details, cart, customer information, order overview, order confirmation |

### 10.12 `features/ui/visual.feature`
| # | Line | Scenario | Validates |
|---|---|---|---|
| 1 | 6 | Should match the reference image of the inventory | standard user, whole page above the footer, ≤ 0.2 % of different pixels |
| 2 | 11 | Should match the reference image of the cart | same, with one product in the cart |
| 3 | 18 | Should tell the visual user's inventory from the reference | the comparison sees the broken layout (> 0.2 %) |
| 4 | 23 | Should tell the visual user's cart from the reference | same, on the cart |
