package io.github.kal9941.saucedemo.unit;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.kal9941.saucedemo.diagnostics.FailureCategory;
import io.github.kal9941.saucedemo.diagnostics.FailureClassifier;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;

/**
 * Pins every classifier rule to a real failure message, captured from Selenium 4.54 / Chrome 158
 * and REST Assured runs of this suite (throwaway zz-tool-check feature, 2026-12-10). A new
 * signature goes here with its real message ({@code .agents/AGENTS.md} §5).
 */
class FailureClassifierTest {

    static Stream<Arguments> realMessages() {
        return Stream.of(
                Arguments.of("contract violation", FailureCategory.API_CONTRACT,
                        "io.github.kal9941.saucedemo.api.Contracts$ContractViolationError: Contract violation [GET /users] against 'user': 1 issue(s)\n"
                                + "  - : array found, object expected"),
                Arguments.of("unexpected HTTP status", FailureCategory.API_STATUS,
                        "org.opentest4j.AssertionFailedError: [HTTP status] \nexpected: 201\n but was: 200"),
                Arguments.of("lost session", FailureCategory.DRIVER_SESSION,
                        "org.openqa.selenium.NoSuchSessionException: Session ID is null. Using WebDriver after calling quit()?"),
                Arguments.of("stale element", FailureCategory.STALE_ELEMENT,
                        "org.openqa.selenium.StaleElementReferenceException: stale element reference: stale element not found\n"
                                + "Element: [[ChromeDriver: chrome on windows (3bd2231907)] -> css selector: [data-test=\"add-to-cart-sauce-labs-backpack\"]]"),
                Arguments.of("click intercepted", FailureCategory.ELEMENT_NOT_ACTIONABLE,
                        "org.openqa.selenium.ElementClickInterceptedException: element click intercepted: Element <button data-test=\"add-to-cart-sauce-labs-backpack\">...</button> "
                                + "is not clickable at point (483, 356). Other element would receive the click: <div id=\"zz-cover\">...</div>"),
                Arguments.of("element not interactable", FailureCategory.ELEMENT_NOT_ACTIONABLE,
                        "org.openqa.selenium.ElementNotInteractableException: element not interactable\n"
                                + "Element: [[ChromeDriver: chrome on windows (2d18124857)] -> css selector: [data-test=\"logout-sidebar-link\"]]"),
                Arguments.of("findElement without match", FailureCategory.ELEMENT_NOT_FOUND,
                        "org.openqa.selenium.NoSuchElementException: no such element: Unable to locate element: {\"method\":\"css selector\",\"selector\":\"[data-test=\"nope\"]\"}"),
                Arguments.of("wait for an element that never rendered", FailureCategory.ELEMENT_NOT_FOUND,
                        "org.openqa.selenium.TimeoutException: Expected condition failed: waiting for visibility of element found by By.cssSelector: [data-test=\"does-not-exist\"], "
                                + "but... org.openqa.selenium.NoSuchElementException: no such element: Unable to locate element: {\"method\":\"css selector\",\"selector\":\"[data-test=\"does-not-exist\"]\"}.\n"
                                + "(tried for 2 seconds with 500 milliseconds interval)"),
                Arguments.of("wait for an element that exists but is hidden (refined later by the trace)", FailureCategory.ELEMENT_NOT_FOUND,
                        "org.openqa.selenium.TimeoutException: Expected condition failed: waiting for visibility of element found by By.cssSelector: [data-test=\"logout-sidebar-link\"]\n"
                                + "(tried for 2 seconds with 500 milliseconds interval)"),
                Arguments.of("AssertJ value mismatch", FailureCategory.ASSERTION_MISMATCH,
                        "org.opentest4j.AssertionFailedError: \nexpected: \"Wrong title\"\n but was: \"Products\""),
                Arguments.of("custom wait condition", FailureCategory.TIMEOUT,
                        "org.openqa.selenium.TimeoutException: Expected condition failed: waiting for io.github.kal9941.saucedemo.steps.ZzToolCheckSteps$$Lambda/0x000001c1a45aade8@1811555e\n"
                                + "(tried for 2 seconds with 500 milliseconds interval)"),
                Arguments.of("unknown failure", FailureCategory.UNCLASSIFIED,
                        "java.lang.IllegalStateException: something nobody has seen before"));
    }

    @ParameterizedTest(name = "Should classify {0} as {1}")
    @MethodSource("realMessages")
    void shouldClassifyRealMessages(String label, FailureCategory expected, String message) {
        assertThat(FailureClassifier.classify(message).category()).as(label).isEqualTo(expected);
    }

    @Test
    @DisplayName("Should describe the whole cause chain, so a wrapped Selenium error is still recognized")
    void shouldDescribeTheCauseChain() {
        Throwable wrapped = new IllegalStateException("step failed", new NoSuchElementException("no such element"));

        String description = FailureClassifier.describe(wrapped);

        assertThat(description).contains("java.lang.IllegalStateException: step failed")
                .contains("Caused by: org.openqa.selenium.NoSuchElementException: no such element");
        assertThat(FailureClassifier.classify(wrapped).category()).isEqualTo(FailureCategory.ELEMENT_NOT_FOUND);
    }

    @Test
    @DisplayName("Should give every category a recommended action")
    void shouldGiveEveryDiagnosisAnAction() {
        realMessages().forEach(arguments -> {
            String message = (String) arguments.get()[2];
            assertThat(FailureClassifier.classify(message).recommendedAction()).isNotBlank();
        });
        assertThat(FailureClassifier.classify(new TimeoutException("timed out")).category()).isEqualTo(FailureCategory.TIMEOUT);
    }
}
