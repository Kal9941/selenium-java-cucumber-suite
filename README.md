# ☕ Selenium Java Cucumber Suite — Cross-Browser Web & REST API

[![CI](https://img.shields.io/github/actions/workflow/status/Kal9941/selenium-java-cucumber-suite/selenium.yml?branch=main&label=CI&logo=github&style=for-the-badge)](https://github.com/Kal9941/selenium-java-cucumber-suite/actions/workflows/selenium.yml)
![Selenium](https://img.shields.io/badge/Selenium-4.54-43B02A?style=for-the-badge&logo=selenium&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Cucumber](https://img.shields.io/badge/Cucumber-8.1-23D96C?style=for-the-badge&logo=cucumber&logoColor=white)
![REST Assured](https://img.shields.io/badge/API-REST%20Assured%207-1E8CBE?style=for-the-badge)
[![AI Governance](https://img.shields.io/badge/AI%20Governance-ACF-blueviolet?style=for-the-badge)](#-ai-agent-governance-agents)

> **155 tests · 312 executions** on Chrome, Firefox and Edge · [SauceDemo](https://www.saucedemo.com) (web) and [JSONPlaceholder](https://jsonplaceholder.typicode.com) (REST API) · the Selenium 4 + Java 21 + Cucumber counterpart of [cypress-bdd-suite](https://github.com/Kal9941/cypress-bdd-suite) and [playwright-e2e-suite](https://github.com/Kal9941/playwright-e2e-suite), with the same scenario titles so the three tools can be compared side by side. <!-- R-COUNT -->

[![Allure Report](https://img.shields.io/badge/Allure%20report-view%20live%20%E2%86%92-FF6A00?style=for-the-badge)](https://kal9941.github.io/selenium-java-cucumber-suite/)

---

## ⚡ Executive Summary

| Capability | Implementation | Result |
| :--- | :--- | :--- |
| **Cross-browser coverage** | 79 UI scenarios × Chrome, Firefox, Edge (1 of them not on Firefox) + 7 API + 69 unit tests | **312 executions** per run <!-- R-COUNT: UI --> <!-- R-COUNT: API --> <!-- R-COUNT: unit --> |
| **Business-readable specs** | Cucumber Gherkin with catalog-backed parameter types (`{product}`) | A typo in a product name fails at the step, not as a missing element |
| **Isolation + speed** | One fresh browser per scenario, 3 in parallel; login done once and the session cookie reused | No state shared between scenarios, no repeated login in cart/checkout |
| **Contract stability** | **JSON Schema draft-07** with `additionalProperties: false` at every level | An extra, missing or retyped field fails with the full list of violations |
| **Mean Time to Diagnose** | 9-category **failure classifier** + **failure trace** probing every locator quoted in the error, BiDi network/console capture, and the last 50 WebDriver commands (`EventFiringDecorator`) | A red scenario arrives with category, cause, next action and the commands that led to it |
| **Self-tested tooling** | 69 unit tests pin the classifier, locator parsing, trace refinement, contracts, the API mock, the command log, the repetition harness and the image comparison against real Selenium and API behavior | Diagnostics checked without a browser on every CI run <!-- R-COUNT: unit --> |
| **Independent oracles** | Expected prices, tax and totals computed from the catalog with `BigDecimal` | Checkout math is verified, not copied from the screen |
| **AI agent governance** | [Agents Context Framework](https://github.com/Kal9941/agents-context-framework) hot/cold memory in `.agents/` | Rules, status and history linted on every pull request |

### 🧰 Selenium Features in Use

Each feature below works inside a real test, and CI runs it on every pull request. The last column names one scenario to open first.

| Area | Selenium features | What the tests prove | See it in |
| :--- | :--- | :--- | :--- |
| 🌐 **Network** | WebDriver BiDi: request interception, `provideResponse`, `failRequest`, offline emulation | The store stays usable without product images, without the telemetry service and without a connection | [`browser-control`](src/test/resources/features/ui/browser-control.feature) · *Should keep the cart working while the browser is offline* |
| 📡 **Browser events** | WebDriver BiDi: `Network` and `LogInspector` listeners, preload script with a channel | A wrong image served with status 200, page errors that the screen does not show, dialogs opened by the app | [`special-users`](src/test/resources/features/ui/special-users.feature) · *Should warn that sorting is broken when the error user sorts the products* |
| ⌨️ **Interaction** | `Actions`: keyboard, hover, mouse wheel, drag and drop, right and double click | Login, cart and checkout work without a mouse; the page tells each gesture apart | [`advanced-interaction`](src/test/resources/features/ui/advanced-interaction.feature) · *Should complete the checkout using only the keyboard* |
| 📐 **Layout** | `RelativeLocator`, element geometry, BiDi `setViewport` | Each price is below its own product name, and the list has one column on a phone | [`advanced-interaction`](src/test/resources/features/ui/advanced-interaction.feature) · *Should show each price below its name and the cart button beside it* |
| 🗂️ **Tabs, frames, shadow DOM** | `switchTo().newWindow`, `switchTo().frame`, `getShadowRoot` | A cart changed in one tab appears in the other; only the frame changes page; a hidden checkbox is reached | [`advanced-interaction`](src/test/resources/features/ui/advanced-interaction.feature) · *Should show in one tab the cart changed in another* |
| 📁 **Files** | BiDi `setDownloadBehavior`, Grid managed downloads, `LocalFileDetector`, BiDi `print` | Downloaded files have the same bytes as on the server, and the printed order has the right text | [`selenium-capabilities`](src/test/resources/features/ui/selenium-capabilities.feature) · *Should download files with their content intact* |
| 🔑 **Session & passkeys** | Cookies, `HasVirtualAuthenticator` | One login serves many scenarios; a passkey is registered and used without a device (Chrome and Edge) | [`selenium-capabilities`](src/test/resources/features/ui/selenium-capabilities.feature) · *Should register a passkey and log in with it* |
| ♿ **Accessibility** | `axe-core` for Selenium | No serious or critical violation on 7 pages; moderate ones go to the report | [`accessibility`](src/test/resources/features/ui/accessibility.feature) |
| 👁️ **Visual** | BiDi full-page `captureScreenshot` | Inventory and cart match a reference image, and the broken pages of the visual user do not | [`visual`](src/test/resources/features/ui/visual.feature) · *Should tell the visual user's cart from the reference* |
| 🖥️ **Scale** | Selenium Grid 4 on Docker, `RemoteWebDriver`, session video | The same scenarios run in containers, and only failed ones keep their video | [`docker-compose.yml`](docker-compose.yml) |
| 🧩 **Extending Selenium** | `EventFiringDecorator` + `WebDriverListener` | A failed scenario shows its last 50 commands, with passwords masked | [`CommandLog`](src/test/java/io/github/kal9941/saucedemo/diagnostics/CommandLog.java) |

**Three problems behind these tests**

* **An interception that froze the browser.** On Chrome and Edge, `driver.get` hangs when its own requests are intercepted, because the answer waits for the navigation. The suite intercepts the store only after its page is open, and answers from another thread → [`BrowserControl.java`](src/test/java/io/github/kal9941/saucedemo/driver/BrowserControl.java)
* **A "no dialog" that could mean "not listening".** The security scenarios prove that no JavaScript dialog opened, but a dead event channel would look the same. The spy now sends itself a marker first, and fails if it does not arrive → [`DialogSpy.java`](src/test/java/io/github/kal9941/saucedemo/diagnostics/DialogSpy.java)
* **Reference images that differ between Windows and Linux.** The two systems smooth letters differently. The comparison ignores small color changes: what is left is at most 0.035% of the pixels, against 0.97% or more for a page that is really broken → [`ImageDiff.java`](src/test/java/io/github/kal9941/saucedemo/support/ImageDiff.java)

The second fix, in code:

```java
// DialogSpy.java: messages arrive in order, so the marker proves that nothing earlier was missed
public List<String> dialogs() {
    String marker = "marker " + UUID.randomUUID();
    call("(report) => report('" + marker + "')");
    Eventually.assertThat(() -> messages, seen -> Assertions.assertThat(seen).as("dialog spy channel").contains(marker));
    return messages.stream().filter(message -> !message.startsWith("marker ")).toList();
}
```

---

## 🔍 Code Tour

* **[hooks/Hooks.java](src/test/java/io/github/kal9941/saucedemo/hooks/Hooks.java):** scenario lifecycle — fresh browser per `@ui` scenario, session reuse for `@authenticated`, failure artifacts recorded before the browser closes.
* **[diagnostics/FailureTrace.java](src/test/java/io/github/kal9941/saucedemo/diagnostics/FailureTrace.java) + [dom-probe.js](src/test/resources/diagnostics/dom-probe.js):** on failure, re-locates each locator quoted in the error and reports whether it exists, Selenium's displayed/enabled verdicts, **why it is hidden**, what covers it and which ancestor clips it, plus page state and BiDi events.
* **[diagnostics/FailureClassifier.java](src/test/java/io/github/kal9941/saucedemo/diagnostics/FailureClassifier.java) + [FailureArtifacts.java](src/test/java/io/github/kal9941/saucedemo/diagnostics/FailureArtifacts.java):** classifies into 9 root causes, refines "not found" into "hidden" or "page never loaded" using the trace, masks secrets and writes per-session artifacts.
* **[diagnostics/CommandLog.java](src/test/java/io/github/kal9941/saucedemo/diagnostics/CommandLog.java):** a `WebDriverListener` attached through Selenium's `EventFiringDecorator` — every command of the scenario with its locator, duration and result; waits that poll (one command or a cycle such as findElement + isDisplayed) collapse into one line, passwords are masked, and the last 50 commands land in the failure artifacts.
* **[driver/BrowserControl.java](src/test/java/io/github/kal9941/saucedemo/driver/BrowserControl.java) + [diagnostics/DialogSpy.java](src/test/java/io/github/kal9941/saucedemo/diagnostics/DialogSpy.java):** WebDriver BiDi in action — answers or fails intercepted requests, takes the browser offline, emulates a phone viewport, prints the page to PDF, and records JavaScript dialogs from a preload script that survives reloads.
* **[RepeatScenario.java](src/test/java/io/github/kal9941/saucedemo/RepeatScenario.java):** repetition harness (`-Prepeat`, `./run … --repeat N`) — one scenario N times in one JVM, one at a time, each repetition with its own artifacts and report, then a pass/fail tally.
* **[driver/AuthSession.java](src/test/java/io/github/kal9941/saucedemo/driver/AuthSession.java):** Selenium's counterpart of Playwright's `storageState` — log in once, reuse the cookie, renew before it expires.
* **[api/mocks/MockUsersFilter.java](src/test/java/io/github/kal9941/saucedemo/api/mocks/MockUsersFilter.java) + [mocks/users.json](src/test/resources/mocks/users.json):** hermetic API mode (`-Dmocks=true`) — a REST Assured filter that reproduces the measured behavior of the real API from a recorded fixture, never touching the network; unknown routes fail loudly.
* **[api/Contracts.java](src/test/java/io/github/kal9941/saucedemo/api/Contracts.java) + [schemas/](src/test/resources/schemas):** strict runtime contracts, every violation listed.
* **[pages/HeaderComponent.java](src/test/java/io/github/kal9941/saucedemo/pages/HeaderComponent.java):** shared header, including the documented handling of SauceDemo's side-menu race.
* **[features/ui/checkout.feature](src/test/resources/features/ui/checkout.feature):** totals verified against an independent catalog oracle.

---

## 🏗️ Architecture

```mermaid
graph TD
    subgraph "Execution"
        UNIT[./mvnw -Punit] --> JUP[unit/*Test.java · JUnit Jupiter, no browser]
        MVN[./mvnw -Papi / -Pui] --> SUITE[RunCucumberTest · JUnit Platform Suite]
        REP[./mvnw -Prepeat] --> RS[RepeatScenario · N launcher runs, one at a time] --> CUC
        SUITE --> CUC[Cucumber engine · 3 scenarios in parallel]
        CUC --> HOOKS[Hooks: browser per scenario · session reuse]
        HOOKS --> DRV[DriverFactory · local browser or Selenium Grid]
        HOOKS --> DEC[EventFiringDecorator · CommandLog]
    end

    subgraph "Test layer"
        CUC -->|runs| FEAT[features/*.feature] --> STEPS[step definitions]
        STEPS --> CTX[UiSession / ApiSession · PicoContainer]
        CTX --> POM[Page Objects · HeaderComponent]
        CTX --> SOM[UsersApi Service Object]
        SOM --> SCHEMA[JSON Schema contracts]
        STEPS --> DATA[catalog oracle · DataFaker factories]
    end

    subgraph "Failure observability"
        LIS[FailureListener plugin] -->|error per scenario| ART[FailureArtifacts]
        HOOKS -->|@After, browser still open| ART
        ART --> TRACE[FailureTrace · DOM probe · BiDi events]
        DEC -->|last 50 commands| ART
        ART --> CLS[FailureClassifier · refineWithTrace]
        ART --> OUT[reports/failures · reports/trace · Allure · Cucumber HTML]
    end
```

---

## 🧪 Test Distribution

| Feature / class | Scope | Scenarios |
| :--- | :--- | :---: |
| `features/ui/login.feature` | valid login, locked out, invalid credentials, 3 required-field rules, direct-access guard, 5 security payloads (no JS dialog may open) | 12 |
| `features/ui/inventory.feature` | full catalog, 3 sort orders, logout that really ends the session | 5 |
| `features/ui/cart.feature` | add/remove from both pages, badge, button state, persistence after reload | 6 |
| `features/ui/checkout.feature` | full purchase, item total + 8% tax + grand total oracle, 3 required fields | 5 |
| `features/ui/special-users.feature` | problem, error, performance glitch and visual users: deliberate glitches proven with BiDi evidence and geometry | 14 |
| `features/ui/browser-control.feature` | through WebDriver BiDi: unavailable product images, unreachable telemetry, offline cart, phone screen, order confirmation printed to PDF (Selenium only) | 6 |
| `features/ui/advanced-interaction.feature` | keyboard-only login, cart and checkout, hover, mouse wheel, relative locators, several tabs (Selenium only) | 11 |
| `features/ui/selenium-capabilities.feature` | on the [Selenium test pages](https://www.selenium.dev/selenium/web/web-form.html): form fields, shadow DOM, frame, drag and drop, upload, download, passkey (Selenium only) | 9 |
| `features/ui/accessibility.feature` | axe-core on 7 pages: no serious or critical violation (Selenium only) | 7 |
| `features/ui/visual.feature` | inventory and cart against a reference image; the visual user must differ (Selenium only) | 4 |
| `features/api/users.feature` | GET list/one/404, POST, PUT, PATCH, DELETE with strict contracts | 7 <!-- R-COUNT: API --> |
| `unit/*Test.java` | classifier (14), locator parsing (4), trace refinement (4), contracts (4), API mock (10), env (4), command log (13), failure log (2), repetition harness (10), image comparison (4) — no browser | 69 <!-- R-COUNT: unit --> |
| **Total** | **78 UI × 3 browsers + 1 UI × 2 + 7 API + 69 unit** | **155** <!-- R-COUNT --> |

### 🐞 App behavior handled by this suite

| Behavior | Evidence | Handling |
| :--- | :--- | :--- |
| SauceDemo side menu opened right after page load is hidden again by a late `hidden` attribute | measured in the Playwright suite: the library applies `hidden` 70–600 ms after load | `HeaderComponent.openMenu()` waits for the menu's settled state |
| Chrome with WebDriver BiDi does not throw when a page cannot load | measured here: `body.neterror` + `net::ERR_…` in the BiDi network log | the trace refinement reports `NAVIGATION_NETWORK` instead of a misleading "element not found" |

---

## 🩺 Failure Diagnostics

Every failed scenario produces, per `SESSION_LABEL` (so parallel terminals never collide):

| Artifact | Content |
| :--- | :--- |
| `reports/failures/<label>/last-failure.log` | category, title, recommended action, the last 50 WebDriver commands (`Last commands:`), artifact paths and the error |
| `reports/trace/last.json` | browser/version, page state, BiDi network/console/page errors, and a DOM probe of **each locator quoted in the error** (`hiddenReasons`, `coveredBy`, `clippedBy`) |
| `last-failure-dom.html` · `last-failure.png` | sanitized DOM and screenshot at the moment of failure |
| `failures.log` / `failures.json` | the whole run consolidated, with a per-category summary |
| Allure / Cucumber HTML | the same artifacts attached to the scenario, plus `commands.log` |

Categories: `API_CONTRACT`, `API_STATUS`, `DRIVER_SESSION`, `STALE_ELEMENT`, `ELEMENT_NOT_ACTIONABLE`, `ELEMENT_NOT_FOUND`, `ASSERTION_MISMATCH`, `NAVIGATION_NETWORK`, `TIMEOUT`.

---

## ⚙️ Getting Started

**Prerequisites:** Java 21 and Chrome, Firefox or Edge. Maven is not needed: the wrapper downloads it.

```bash
git clone https://github.com/Kal9941/selenium-java-cucumber-suite.git
cd selenium-java-cucumber-suite
./run                  # interactive menu (PowerShell: .\run)
```

### Runner shortcut: `./run` (bash) · `.\run` (PowerShell)
With no arguments it opens a menu: layer → browser → all / one feature / one scenario (picked from a numbered list of titles) → headless or visible. It prints the Maven command it runs and ends with a pass/fail summary per step.

| Shortcut | Runs |
| :--- | :--- |
| `./run unit` · `./run api` · `./run ui` | one layer (UI on Chrome) |
| `./run api --mock` | API layer on the in-memory mock, no network |
| `./run ui firefox` · `./run ui all` | UI on one browser · on Chrome, Firefox and Edge in sequence |
| `./run ui edge cart` | one feature (`login`, `inventory`, `cart`, `checkout`, `special-users`, `browser-control`, `advanced-interaction`, `selenium-capabilities`, `accessibility`, `visual`, `users`) |
| `./run ui "Should keep the cart" --show` | one scenario by the start of its title, browser visible; an unknown title is refused instead of running 0 scenarios |
| `./run ui chrome "Should keep the cart" --repeat 30` | one scenario (or feature) 30 times in one JVM, one at a time: per-repetition artifacts (`<label>-rNN`) and reports (`target/cucumber/rNN/`), then `repeat 30: passed … · failed …` |
| `./run ui firefox --grid` | the same scenarios on the Selenium Grid of `docker-compose.yml` (needs Docker): starts it, runs, stops it; videos of the failed scenarios in `reports/videos/` |
| `./run all` · `./run all all` | unit + API + UI on Chrome · full regression on the 3 browsers |
| `--label <name>` · `--report` · `-- <maven args>` | `SESSION_LABEL` for the artifacts · open the HTML report (with `--repeat`, the first failed repetition) · pass anything to Maven |

PowerShell blocks the script? `powershell -ExecutionPolicy Bypass -File .\run.ps1 …`.

### Plain Maven
| Command | Runs |
| :--- | :--- |
| `./mvnw test -Punit` | framework unit tests (no browser, no network) |
| `./mvnw test -Papi` | API scenarios against the real JSONPlaceholder |
| `./mvnw test -Papi -Dmocks=true` | API scenarios on the hermetic mock (no network) |
| `./mvnw test -Precord-mocks` | re-record `src/test/resources/mocks/users.json` from the real API (contract checked first) |
| `./mvnw test -Pui -Dbrowser=firefox` | UI scenarios on `chrome`, `firefox` or `edge` |
| `./mvnw test -Pui -Dcucumber.filter.name="^Should keep the cart"` | one scenario by title |
| `./mvnw test -Prepeat -Drepeat=30 -Dcucumber.filter.name="^Should keep the cart"` | repetition harness (needs a title or `-Dcucumber.features`) |
| `./mvnw test -Pui -Dupdate.baselines=true -Dcucumber.filter.name="Should match the reference"` | rewrite the reference images of one browser in `src/test/resources/baselines/` (compares nothing) |
| `./mvnw test -Pui -Dheadless=false` | watch the browser |
| `./mvnw test -Pui -Dgrid.url=http://localhost:4444` | UI on a running Grid (`docker compose --profile chrome up -d --wait`); `-Dvideo=failed` (default), `all` or `off` |
| `./mvnw test -Pui -Dsession.label=my-topic` | namespace the failure artifacts |

Reports: the [published Allure report](https://kal9941.github.io/selenium-java-cucumber-suite/) of the last `main` run; locally, `target/cucumber/report.html` and Allure with `allure serve target/allure-results` (Allure CLI installed separately). Configuration: copy `.env.example` to `.env` or pass `-D` properties.

---

## 🔄 CI/CD

1. **Quality gates:** `.agents` docs lint + compile with `-Werror` + framework unit tests.
2. **API job**, **API mock job** (`-Dmocks=true`, network unreachable on purpose) and **UI matrix** (Chrome, Firefox, Edge on `ubuntu-latest`), all after the gates. Each job takes Maven from the CI cache, or downloads it with a mirror as fallback (`scripts/ci-warm-up-maven.sh`), and the UI job relaxes Ubuntu 24.04's AppArmor user-namespace restriction so Edge starts with its sandbox on.
3. **Grid job:** the UI scenarios on a Selenium Grid (3 Chrome containers from `docker-compose.yml`), with the videos of the failed ones as artifacts.
4. Cucumber HTML, Allure results and failure artifacts uploaded per job. The JUnit XML of each job stays for 90 days in its own artifact (`junit-*`), as the history of each test.
5. On `main`, a last job merges the Allure results of every job and publishes the [Allure report](https://kal9941.github.io/selenium-java-cucumber-suite/) with its trend history on GitHub Pages, also when a test job is red.

---

## 🤖 AI Agent Governance (`.agents/`)

AI coding agents work on this repository under the [Agents Context Framework](https://github.com/Kal9941/agents-context-framework): rules, system facts, backlog and history live in four files, each split into a hot part read at every session start and a cold part opened on demand.

| File | Holds |
| :--- | :--- |
| [`AGENTS.md`](.agents/AGENTS.md) | operating rules with stable anchors (`[R-*]`): evidence before any fix, a diagnostic budget, isolated runs, the README standard |
| [`PROJECT_CONTEXT.md`](.agents/PROJECT_CONTEXT.md) | architecture, measured API contracts and the canonical test inventory |
| [`ROADMAP.md`](.agents/ROADMAP.md) | prioritized backlog (P0–P2) and session coordination |
| [`LOGS.md`](.agents/LOGS.md) | what was validated and delivered, and what was removed on purpose |

Session skills in `.agents/skills/`: `init-project-context`, `update-context`, `pre-commit`. `node scripts/lint-agents.js` checks the structure in CI.

---

## 🔮 Roadmap

* [x] **v1.0 — Foundation:** POM + Cucumber, 4 UI domains, strict API contracts, failure tooling, cross-browser CI.
* [x] **v2.0 — Hermetic mode:** API mock mode (`-Dmocks=true`); special SauceDemo users.
* [x] **v3.0 — Extract the most from Selenium:** command observability, active BiDi (interception, preload script, PDF, emulation), Actions and relative locators, Selenium Grid on Docker, Shadow DOM/iframes/upload/download/virtual authenticator on the Selenium test pages, accessibility and visual checks, published Allure report.

---

## 👤 Author

**Klismam Monteiro** — QA Automation Engineer
* **LinkedIn:** [klismam-monteiro](https://www.linkedin.com/in/klismam-monteiro-17bb37201)
* **GitHub:** [@Kal9941](https://github.com/Kal9941)
* **Email:** [klismammonteiro1994@gmail.com](mailto:klismammonteiro1994@gmail.com)

**License:** distributed under the MIT License — see [LICENSE](LICENSE).
