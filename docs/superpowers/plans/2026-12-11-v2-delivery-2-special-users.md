# v2 Delivery 2 — Special SauceDemo Users Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 13 UI scenarios that prove the deliberate glitches of `problem_user`, `error_user`, `performance_glitch_user` and `visual_user`, using WebDriver BiDi evidence and element geometry, green on Chrome, Firefox and Edge.

**Architecture:** One logged-out feature `features/ui/special-users.feature`; each scenario logs in by role through the UI. New page methods expose what the glitches change (image sources, sort selection, typed field values, geometry); `BrowserEventRecorder` gains read methods and a guard that fails when BiDi is unavailable. Expected values come from the catalog oracle (`Product.java`, which gains the app's inventory id) and the official source of each glitch.

**Tech Stack:** Java 21, Selenium 4 (BiDi `LogInspector`/`Network`), Cucumber 8 + PicoContainer, AssertJ.

**Spec:** `docs/superpowers/specs/2026-12-10-v2-hermetic-mode-design.md` §5.2. **Scope source (operator decision 2026-12-11):** automate only glitches the official Sauce Labs source declares on purpose (`github.com/saucelabs/sample-app-web`, `src/pages/Inventory.jsx`, `src/components/InventoryListItem.jsx`, `src/pages/CheckOutStepOne.jsx`, `src/pages/CheckOutStepTwo.jsx`, `src/components/HeaderContainer.jsx`) **and** that were measured on the 3 browsers (`AGENTS.md` §4.1, 2026-12-11). Code vs measurement disagree → measurement wins.

## Global Constraints
- Java 21; `./mvnw`; `-Xlint:all -Werror`; no new dependency.
- `[R-POM]`: locators and `By` only in `pages/*`; steps use `UiSession`; users through `Users.byRole` roles (`"problem"`, `"error"`, `"performance glitch"`, `"visual"`, `"standard"`).
- `[R-NAME]`: titles start with "Should"; `[R-BDD]` Gherkin style of `features/ui/*.feature`.
- `[R-WIP]`: every new scenario tagged `@wip`; **the feature file is not committed while it has `@wip`** (pre-commit blocks it). Java support code may be committed when it compiles.
- `[R-RUN]`: run only `special-users.feature`, one browser per run: `./mvnw test -Pui -Dbrowser=<b> -Dcucumber.features=src/test/resources/features/ui/special-users.feature -Dcucumber.filter.tags=@wip` (the CLI tag overrides the profile's `not @wip`). Never the whole suite.
- `[R-AFP]`: a step using BiDi evidence first calls `recorder.requireAvailable()`; an empty buffer must never make an assertion pass.
- `[R-TIMELESS]`: rules are relative (catalog oracle, inventory-id parity, same-scenario baseline), never a boundary measured on one day.
- Do not assert minified error text (`Da.cesetRart…` differs per browser); do not assert image geometry (load timing); ignore `events.backtrace.io` 401s.
- English; Conventional Commits; no AI attribution.

## Review Focus
1. **BiDi silently unavailable** on a browser → steps must fail, not pass with empty lists. Pinned by: `requireAvailable()` in every BiDi step (Task 1).
2. **Page errors from earlier steps leaking into a later assertion** (buffer is per scenario, but login/sort can also raise errors) → error-count assertions count only errors after a mark. Pinned by: `markPageErrors()` + `pageErrorsSinceMark()` (Task 1), used in Task 3.
3. **`CheckoutInfoPage.fill` waiting forever** for a last name that never sticks → the glitch steps use a type-once method. Pinned by: Task 2/3 scenarios finishing within the wait budget.
4. **A random visual price equal to the catalog price** (p ≈ 1e-4 per item) → assert the list as a whole differs, not every item. Pinned by: Task 4 assertion shape.
5. **Machine load inflating the standard login** in the timing rule → compare in the same scenario with a margin well under the declared 5000 ms. Pinned by: Task 4 (≥ 3000 ms slower).

---

### Task 1: Evidence API and catalog ids

**Files:**
- Modify: `…/diagnostics/BrowserEventRecorder.java`
- Modify: `…/data/Product.java`
- Modify: `.agents/AGENTS.md` §4.1 (performance glitch line)

**Interfaces — Produces:**
- `void BrowserEventRecorder.requireAvailable()` — throws `AssertionError("WebDriver BiDi is unavailable on this browser: <reason>; this scenario needs it as evidence")` when `unavailableReason != null`.
- `void markPageErrors()` and `List<String> pageErrorsSinceMark()` — texts of page errors recorded after the last mark (all, if never marked).
- `List<Map<String, Object>> responsesMatching(String urlRegex)` — completed responses whose URL matches (`find()`).
- `int Product.inventoryId()` — the app's item id. Values measured from `localStorage['cart-contents']` 2026-12-11: BACKPACK 4, BIKE_LIGHT 0, BOLT_T_SHIRT 1, FLEECE_JACKET 5, ONESIE 2, RED_T_SHIRT 3.

- [ ] **Step 1:** Implement the four recorder methods and `Product.inventoryId` (constructor gains the id; Javadoc names the measurement).
- [ ] **Step 2:** Fix the `performance_glitch_user` line in `AGENTS.md` §4.1: the delay is a 5000 ms busy loop each time the inventory renders (official source `Inventory.jsx`); SauceDemo is a SPA, so Navigation Timing of the first document says nothing about it — remove the "document load itself is normal" claim.
- [ ] **Step 3:** Verify: `./mvnw test -Punit` → `Tests run: 38, Failures: 0`; `node scripts/lint-agents.js` → OK.
- [ ] **Step 4:** Commit: `feat(diagnostics): expose BiDi evidence to steps and the catalog inventory ids`.

---

### Task 2: `problem_user` (4 scenarios)

**Files:**
- Create: `src/test/resources/features/ui/special-users.feature` (not committed while `@wip`)
- Create: `…/steps/SpecialUsersSteps.java`
- Modify: `…/pages/InventoryPage.java`, `…/pages/CheckoutInfoPage.java`

**Interfaces — Produces (pages):**
- `List<String> InventoryPage.imageSources()` — `src` of every `img.inventory_item_img`, in list order.
- `String InventoryPage.selectedSortValue()` — the `value` of the selected option (`az`, `za`, `lohi`, `hilo`).
- `void InventoryPage.trySortBy(String label)` — selects without asserting the result.
- `void InventoryPage.tryAddToCart(Product product)` — clicks Add without waiting for the toggle.
- `void CheckoutInfoPage.typeOnce(CheckoutCustomer customer)` — types each field once (no re-fill loop) and does not submit.
- `String CheckoutInfoPage.fieldValue(String testId)` — DOM `value` of `firstName` / `lastName` / `postalCode`.

**Steps — Produces (Gherkin, reused by Tasks 3–4):**
- `Given I log in as the {string} user` (role; waits for the inventory list with a 30 s budget for the glitch user).
- `When I try to sort the products by {string}`
- `When I try to add every catalog product to the cart`
- `When I start the checkout with {product} in the cart` (adds with the normal toggle-confirming method, opens cart, clicks Checkout)
- `When I type a full customer information once` (`Factories.checkoutCustomer()`)

Scenarios (feature `Special SauceDemo users`, tags `@ui @wip`, no Background login):

| Title | Then (assertions) |
|---|---|
| Should show the 404 placeholder image for every product to the problem user | every `imageSources()` entry contains `sl-404`; `requireAvailable()`; `responsesMatching("sl-404")` has a status 200 |
| Should ignore every sort order for the problem user without any error | after trying "Name (Z to A)": `selectedSortValue()` is `az`, names equal the catalog in A–Z order; `window.__dialogs` empty (spy armed before sorting); `pageErrorsSinceMark()` empty |
| Should silently drop the add-to-cart clicks of odd inventory ids for the problem user | badge equals the number of catalog products with even `inventoryId()`; each odd-id product still shows "Add to cart"; `pageErrorsSinceMark()` empty |
| Should not keep the typed last name of the problem user and block the checkout | after typing once: `fieldValue("lastName")` is empty; after Continue: checkout error reads `Error: Last Name is required` (existing step) and still on step one (existing step) |

- [ ] **Step 1:** Write the 4 scenarios with `@wip`.
- [ ] **Step 2:** Run (Chrome) → Expected: FAIL on undefined steps.
- [ ] **Step 3:** Implement page methods and steps.
- [ ] **Step 4:** Run (Chrome) → Expected: 4 passed. `./mvnw test -Punit` → 38 passed.
- [ ] **Step 5:** Commit only the Java files: `test(ui): add page and step support for the problem user glitches`.

---

### Task 3: `error_user` (4 scenarios)

**Files:** Modify the feature, `SpecialUsersSteps.java` (and pages only if a Task 2 method does not fit).

| Title | Then (assertions) |
|---|---|
| Should warn that sorting is broken when the error user sorts the products | dialog spy armed; after trying "Name (Z to A)": `window.__dialogs` contains `Sorting is broken! This error has been reported to Backtrace.`; selection still `az` |
| Should raise a page error for every add-to-cart click of an odd inventory id for the error user | mark before adding; `pageErrorsSinceMark()` has exactly as many `Error: Failed to add item to the cart.` as odd-id catalog products; badge equals even-id count |
| Should let the error user continue the checkout without a last name | after typing once: `fieldValue("lastName")` empty; after Continue the overview (step two) is shown |
| Should not complete the order for the error user | from the overview, mark, click Finish: still on `/checkout-step-two.html`, no confirmation header, `pageErrorsSinceMark()` has an entry containing `TypeError` |

- [ ] **Step 1:** Write the 4 scenarios with `@wip`; run (Chrome) → undefined/failing.
- [ ] **Step 2:** Implement; run (Chrome) → 8 passed (Tasks 2+3).
- [ ] **Step 3:** Commit Java only: `test(ui): add step support for the error user glitches`.

---

### Task 4: `performance_glitch_user` (1) and `visual_user` (4)

**Files:** Modify the feature, `SpecialUsersSteps.java`, `InventoryPage.java`, `HeaderComponent.java`.

**Interfaces — Produces (pages):**
- `Duration LoginPage.loginAndWaitForInventory(String username, String password, Duration budget)` — time from the Login click until `inventory-list` is visible.
- `List<Rectangle> InventoryPage.itemRects()` and `List<Rectangle> InventoryPage.cartButtonRects()` — in list order (geometry only, no CSS classes).
- `Rectangle HeaderComponent.cartLinkRect()`, `Rectangle HeaderComponent.menuButtonRect()`.

| Title | Then (assertions) |
|---|---|
| Should log the performance glitch user in at least 3 seconds slower than the standard user | same scenario: time standard login → log out → time glitch login; `glitch − standard ≥ 3000 ms` (official delay 5000 ms; margin absorbs machine load) |
| Should show inventory prices that are not the catalog prices to the visual user | `prices()` (A–Z) is not equal to the catalog prices in A–Z order |
| Should charge the catalog price at checkout even though the visual user sees another price | add Backpack (normal add), go to overview: item total equals `Product.BACKPACK.price()` |
| Should show the 404 placeholder image only for the first product to the visual user | `imageSources()`: first contains `sl-404`, all others do not |
| Should misalign the add-to-cart button of the last product for the visual user | the last product's button x differs from the x of the other button in its column (column = same item x); for `standard_user` measure first that they match (`[R-REAL]`) |
| Should move the cart icon out of line with the menu button for the visual user | **measure first** on standard vs visual: top of `cartLinkRect` vs top of `menuButtonRect`; if standard aligns and visual does not, assert that; otherwise `[R-ASK]` before choosing another reference |

That is 6 rows for 5 approved items: the visual prices item is split into "not the catalog" + "checkout charges the catalog" — both halves were in the approved option; keep them as two scenarios.

- [ ] **Step 1:** Measure the two geometry baselines on `standard_user` (throwaway `zz-*`, `[R-SCRATCH]`, deleted in the same task); record the rule in `AGENTS.md` §4.1.
- [ ] **Step 2:** Write the scenarios with `@wip`; run (Chrome) → failing.
- [ ] **Step 3:** Implement; run (Chrome) → 14 passed.
- [ ] **Step 4:** Commit Java + `.agents` only: `test(ui): add step support for the performance glitch and visual users`.

---

### Task 5: Cross-browser proof → operator validation gate

- [ ] **Step 1:** Run the feature with `@wip` on `firefox`, then `edge` (Chrome already green). Expected: 14 passed on each. A browser-specific difference → record in `PROJECT_CONTEXT.md` §9 and `[R-ASK]`; never branch silently.
- [ ] **Step 2:** `[R-DIAG]` applies: same cause 2× or 3 fix attempts on one scenario → stop and `[R-ASK]`.
- [ ] **Step 3: STOP — operator validation.** Report each scenario as `special-users.feature › Special SauceDemo users › <title> [browser]` with the 3 run results and the watch command (`-Dheadless=false`). Wait for the explicit "validated".

---

### Task 6: After validation — docs, commit, PR (operator "ok" required)

- [ ] **Step 1:** Remove `@wip` from the 14 scenarios.
- [ ] **Step 2:** `[R-SYNC]`: `PROJECT_CONTEXT.md` §1 (UI 28 → 42, total 73 → 87, executions 129 → 171), §7 "Covered" for the 4 users, §10.0 + new §10.7 inventory; `ROADMAP.md` §1; P1-01 leaves §2/§5 → `LOGS.md` §2; README test table and tick the v2.0 milestone.
- [ ] **Step 3:** Verify: `node scripts/lint-agents.js` OK; `./mvnw test -Punit` 38; `grep -rn "@wip\|@zz" src/test/resources/features/` empty.
- [ ] **Step 4:** Commit `test(ui): cover the special SauceDemo users with BiDi evidence` + docs commit; push `feat/special-users`; PR against `main` (rebase onto `main` first if PR #1 was merged: `git rebase --onto main feat/api-mock-mode`).
