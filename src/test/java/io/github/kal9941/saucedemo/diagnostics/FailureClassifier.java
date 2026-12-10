package io.github.kal9941.saucedemo.diagnostics;

import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * Failure classifier: maps a raw failure to one of 9 root-cause categories, each with a
 * recommended first action. It turns "red scenario + stack trace" into a diagnosis the reader can
 * act on ({@code .agents/AGENTS.md} §5 {@code [R-ERR]}).
 *
 * <p>Input is {@link #describe(Throwable)}: the exception class names and messages of the whole
 * cause chain, so a wrapped Selenium exception is still recognized. Rules are evaluated in
 * order and the first match wins, so the most specific signatures come first. Every rule is
 * pinned by a real message in {@code unit/FailureClassifierTest}.
 */
public final class FailureClassifier {

    public record Diagnosis(FailureCategory category, String title, String recommendedAction) {
    }

    private record Rule(Diagnosis diagnosis, Predicate<String> matches) {
    }

    private static Predicate<String> regex(String pattern) {
        return Pattern.compile(pattern).asPredicate();
    }

    /**
     * A wait that names a locator and timed out is a missing element, unless it was waiting for
     * a value of an element that exists (text, attribute, invisibility): that is a mismatch.
     */
    private static final Predicate<String> ELEMENT_NEVER_LOCATED =
            regex("NoSuchElementException|Unable to locate element")
                    .or(regex("TimeoutException[\\s\\S]*waiting for (visibility|presence|element to be clickable)[\\s\\S]*(located )?by:? By\\."));

    private static final List<Rule> RULES = List.of(
            new Rule(new Diagnosis(FailureCategory.API_CONTRACT,
                    "API payload does not match its contract",
                    "Read the violation list. If the API changed on purpose, update the JSON Schema in src/test/resources/schemas; otherwise report the drift."),
                    regex("ContractViolationError|Contract violation \\[")),
            new Rule(new Diagnosis(FailureCategory.API_STATUS,
                    "Unexpected HTTP status code",
                    "Check the endpoint, method and payload in the recorded exchange; confirm the API is up before blaming the test."),
                    regex("\\[HTTP status]")),
            new Rule(new Diagnosis(FailureCategory.DRIVER_SESSION,
                    "Browser driver could not start or lost its session",
                    "Read the first error: browser/driver version mismatch (Selenium Manager output), a crashed browser or a quit driver reused across scenarios."),
                    regex("SessionNotCreatedException|NoSuchSessionException|invalid session id|Session ID is null|NoSuchWindowException|browser has disconnected")),
            new Rule(new Diagnosis(FailureCategory.STALE_ELEMENT,
                    "Element reference went stale (the DOM re-rendered)",
                    "Re-locate the element after the action that re-renders the page; never cache a WebElement across a navigation or a React update."),
                    regex("StaleElementReferenceException")),
            new Rule(new Diagnosis(FailureCategory.ELEMENT_NOT_ACTIONABLE,
                    "Element exists but cannot be interacted with",
                    "Look for an overlay (coveredBy), a disabled state or an animation in the trace; wait for the state explicitly, never with a sleep."),
                    regex("ElementClickInterceptedException|ElementNotInteractableException|InvalidElementStateException|is not clickable at point|MoveTargetOutOfBoundsException")),
            new Rule(new Diagnosis(FailureCategory.ELEMENT_NOT_FOUND,
                    "Element never appeared in the DOM",
                    "Confirm the data-test value in the DOM snapshot attached to this scenario; check whether the page navigated where expected."),
                    ELEMENT_NEVER_LOCATED),
            new Rule(new Diagnosis(FailureCategory.ASSERTION_MISMATCH,
                    "Actual value differs from the expected value",
                    "Compare expected vs actual. Decide whether the product changed (update the oracle) or regressed (report a bug); never weaken the assertion."),
                    regex("AssertionFailedError|AssertionError|ComparisonFailure|[Ee]xpect(ed|ing)[\\s\\S]*(but was|to (be|contain|have))")),
            new Rule(new Diagnosis(FailureCategory.NAVIGATION_NETWORK,
                    "Navigation or network failure",
                    "Check BASE_URL / API_URL and connectivity to the target; rerun only this scenario once the target responds."),
                    regex("net::ERR_|about:neterror|NS_ERROR_|UnknownHostException|ConnectException|SocketTimeoutException|Connection refused|HttpTimeoutException")),
            new Rule(new Diagnosis(FailureCategory.TIMEOUT,
                    "Operation exceeded its timeout",
                    "Open the trace to find the step that stalled; prefer fixing the wait condition over raising the timeout."),
                    regex("TimeoutException|ScriptTimeoutException|timed out")));

    private static final Diagnosis UNCLASSIFIED = new Diagnosis(FailureCategory.UNCLASSIFIED,
            "Failure did not match any known signature",
            "Read the full error and trace. If it recurs, add its signature to RULES, to .agents/AGENTS.md §2.3 and to FailureClassifierTest.");

    private FailureClassifier() {
    }

    public static Diagnosis classify(String description) {
        return RULES.stream()
                .filter(rule -> rule.matches().test(description))
                .map(Rule::diagnosis)
                .findFirst()
                .orElse(UNCLASSIFIED);
    }

    public static Diagnosis classify(Throwable error) {
        return classify(describe(error));
    }

    /** {@code "<class>: <message>"} for the error and each cause, one per line. */
    public static String describe(Throwable error) {
        StringBuilder text = new StringBuilder();
        for (Throwable current = error; current != null; current = current.getCause()) {
            if (!text.isEmpty()) {
                text.append("\nCaused by: ");
            }
            text.append(current.getClass().getName()).append(": ").append(current.getMessage());
            if (current.getCause() == current) {
                break;
            }
        }
        return text.toString();
    }
}
