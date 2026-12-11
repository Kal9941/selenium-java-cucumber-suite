# 🧪 Selenium + Java + Cucumber Automation Suite (v1.0)

[![Selenium Tests Pipeline](https://img.shields.io/github/actions/workflow/status/Kal9941/selenium-java-cucumber-suite/selenium.yml?branch=main&label=Selenium%20Tests%20Pipeline&logo=github&style=for-the-badge)](https://github.com/Kal9941/selenium-java-cucumber-suite/actions/workflows/selenium.yml)
![Selenium](https://img.shields.io/badge/Selenium-4.54-43B02A?style=for-the-badge&logo=selenium&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Cucumber](https://img.shields.io/badge/Cucumber-8.1-23D96C?style=for-the-badge&logo=cucumber&logoColor=white)
![REST Assured](https://img.shields.io/badge/API-REST%20Assured%207-1E8CBE?style=for-the-badge)
[![AI Governance](https://img.shields.io/badge/AI%20Governance-.agents%20Framework-blueviolet?style=for-the-badge)](#-ai-agent-governance-agents)

> Selenium 4 + Java 21 + Cucumber counterpart of [qa-cypress-portfolio](https://github.com/Kal9941/qa-cypress-portfolio) and [playwright-e2e-portfolio](https://github.com/Kal9941/playwright-e2e-portfolio): the same SauceDemo and JSONPlaceholder scope and the same scenario titles, so the three tools can be compared side by side — with failure classification, failure traces, strict JSON Schema contracts and agent governance.

---

## ⚡ Executive Summary & Engineering ROI

| Capability / Metric | Technical Implementation | Value Delivered |
| :--- | :--- | :--- |
| **Cross-browser coverage** | 42 UI scenarios × Chrome, Firefox, Edge + 7 API + 38 unit tests = **171 executions** | One suite proves behavior on three browsers |
| **Business-readable specs** | Cucumber Gherkin with catalog-backed parameter types (`{product}`) | A typo in a product name fails at the step, not as a missing element |
| **Isolation + speed** | One fresh browser per scenario, 3 in parallel; login done once and the session cookie reused | No state leaks between scenarios, no repeated login in cart/checkout |
| **Contract stability** | **JSON Schema draft-07** with `additionalProperties: false` at every level | Any field drift fails with the complete list of violations |
| **Mean Time to Diagnose** | 9-category **failure classifier** + **failure trace** probing every locator quoted in the error, plus BiDi network/console capture | A red scenario arrives with category, cause and next action — not just a stack trace |
| **Self-tested tooling** | 38 unit tests pin the classifier, locator parsing, trace refinement, contracts and the API mock against **real** Selenium and API behavior | Diagnostics stay trustworthy as signatures are added |
| **Independent oracles** | Expected prices, tax and totals computed from the catalog with `BigDecimal` | Checkout math is verified, not copied from the screen |
| **AI agent governance** | [Agents Context Framework](https://github.com/Kal9941/agents-context-framework) hot/cold memory in `.agents/` | Deterministic agent behavior, auditable decisions |

---

## 🔍 Curated Code Tour (Architecture Deep Dive)

* **[hooks/Hooks.java](src/test/java/io/github/kal9941/saucedemo/hooks/Hooks.java):** scenario lifecycle — fresh browser per `@ui` scenario, session reuse for `@authenticated`, failure artifacts recorded before the browser closes.
* **[diagnostics/FailureTrace.java](src/test/java/io/github/kal9941/saucedemo/diagnostics/FailureTrace.java) + [dom-probe.js](src/test/resources/diagnostics/dom-probe.js):** on failure, re-locates each locator quoted in the error and reports whether it exists, Selenium's displayed/enabled verdicts, **why it is hidden**, what covers it and which ancestor clips it, plus page state and BiDi events.
* **[diagnostics/FailureClassifier.java](src/test/java/io/github/kal9941/saucedemo/diagnostics/FailureClassifier.java) + [FailureArtifacts.java](src/test/java/io/github/kal9941/saucedemo/diagnostics/FailureArtifacts.java):** classifies into 9 root causes, refines "not found" into "hidden" or "page never loaded" using the trace, masks secrets and writes per-session artifacts.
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
        MVN[./mvnw -Punit / -Papi / -Pui] --> SUITE[RunCucumberTest · JUnit Platform Suite]
        SUITE --> CUC[Cucumber engine · 3 scenarios in parallel]
        CUC --> HOOKS[Hooks: browser per scenario · session reuse]
    end

    subgraph "Test layer"
        FEAT[features/*.feature] --> STEPS[step definitions]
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
        ART --> CLS[FailureClassifier · refineWithTrace]
        ART --> OUT[reports/failures · reports/trace · Allure · Cucumber HTML]
    end
```

---

## 🧪 Test Suite Distribution

| Feature / class | Scope | Scenarios |
| :--- | :--- | :---: |
| `features/ui/login.feature` | valid login, locked out, invalid credentials, 3 required-field rules, direct-access guard, 5 security payloads (no JS dialog may open) | 12 |
| `features/ui/inventory.feature` | full catalog, 3 sort orders, logout that really ends the session | 5 |
| `features/ui/cart.feature` | add/remove from both pages, badge, button state, persistence after reload | 6 |
| `features/ui/checkout.feature` | full purchase, item total + 8% tax + grand total oracle, 3 required fields | 5 |
| `features/ui/special-users.feature` | problem, error, performance glitch and visual users: deliberate glitches proven with BiDi evidence and geometry | 14 |
| `features/api/users.feature` | GET list/one/404, POST, PUT, PATCH, DELETE with strict contracts | 7 |
| `unit/*Test.java` | classifier (14), locator parsing (4), trace refinement (4), contracts (4), API mock (10), env (2) — no browser | 38 |
| **Total** | **42 UI × 3 browsers + 7 API + 38 unit** | **87** |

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
| `reports/failures/<label>/last-failure.log` | category, title, recommended action, artifact paths and the error |
| `reports/trace/last.json` | browser/version, page state, BiDi network/console/page errors, and a DOM probe of **each locator quoted in the error** (`hiddenReasons`, `coveredBy`, `clippedBy`) |
| `last-failure-dom.html` · `last-failure.png` | sanitized DOM and screenshot at the moment of failure |
| `failures.log` / `failures.json` | the whole run consolidated, with a per-category summary |
| Allure / Cucumber HTML | the same artifacts attached to the scenario |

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
| `./run ui edge cart` | one feature (`login`, `inventory`, `cart`, `checkout`, `users`) |
| `./run ui "Should keep the cart" --show` | one scenario by the start of its title, browser visible; an unknown title is refused instead of running 0 scenarios |
| `./run all` · `./run all all` | unit + API + UI on Chrome · full regression on the 3 browsers |
| `--label <name>` · `--report` · `-- <maven args>` | `SESSION_LABEL` for the artifacts · open the HTML report · pass anything to Maven |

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
| `./mvnw test -Pui -Dheadless=false` | watch the browser |
| `./mvnw test -Pui -Dsession.label=my-topic` | namespace the failure artifacts |

Reports: `target/cucumber/report.html`; Allure with `allure serve target/allure-results` (Allure CLI installed separately). Configuration: copy `.env.example` to `.env` or pass `-D` properties.

---

## ⚙️ CI/CD Pipeline (GitHub Actions)

1. **Quality gates:** `.agents` docs lint + compile with `-Werror` + framework unit tests.
2. **API job**, **API mock job** (`-Dmocks=true`, network unreachable on purpose) and **UI matrix** (Chrome, Firefox, Edge on `ubuntu-latest`), all after the gates. Each job retries the Maven Wrapper download, and the UI job relaxes Ubuntu 24.04's AppArmor user-namespace restriction so Edge starts with its sandbox on.
3. Cucumber HTML, Allure results and failure artifacts uploaded per job.

---

## 🤖 AI Agent Governance (`.agents/`)

The repository follows the [Agents Context Framework](https://github.com/Kal9941/agents-context-framework): `AGENTS.md` (rules and lessons), `PROJECT_CONTEXT.md` (architecture, contracts, inventory), `ROADMAP.md` (status and backlog) and `LOGS.md` (what was validated), each split into a hot part read every session and a cold part opened on demand, plus the `init-project-context`, `update-context` and `pre-commit` skills. `node scripts/lint-agents.js` keeps the structure honest in CI.

---

## 🔮 Roadmap

* [x] **v1.0 — Foundation:** POM + Cucumber, 4 UI domains, strict API contracts, failure tooling, cross-browser CI.
* [x] **v2.0 — Hermetic mode:** API mock mode (`-Dmocks=true`); special SauceDemo users.
* [ ] **v3.0 — Extract the most from Selenium:** command observability, active BiDi (interception, preload script, PDF, emulation), Actions and relative locators, Selenium Grid on Docker, Shadow DOM/iframes/upload/download/virtual authenticator on the Selenium test pages, accessibility and visual checks, published Allure report.

---

## 👤 Author

**Klismam Monteiro** — QA Automation Engineer
* **LinkedIn:** [klismam-monteiro](https://www.linkedin.com/in/klismam-monteiro-17bb37201)
* **GitHub:** [@Kal9941](https://github.com/Kal9941)
