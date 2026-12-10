package io.github.kal9941.saucedemo.unit;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.kal9941.saucedemo.diagnostics.FailureArtifacts;
import io.github.kal9941.saucedemo.diagnostics.FailureCategory;
import io.github.kal9941.saucedemo.diagnostics.FailureClassifier;
import io.github.kal9941.saucedemo.diagnostics.FailureClassifier.Diagnosis;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Trace refinement, fed with the shape of real traces recorded by this suite (2026-12-10). */
class RefineWithTraceTest {

    private static final Diagnosis NOT_FOUND = FailureClassifier.classify(
            "org.openqa.selenium.TimeoutException: Expected condition failed: waiting for visibility of element found by By.cssSelector: [data-test=\"x\"]");

    private static Map<String, Object> trace(Map<String, Object> page, List<Map<String, Object>> locators, List<Map<String, Object>> failedRequests) {
        return Map.of("page", page, "locatorsInError", locators, "events", Map.of("failedRequests", failedRequests));
    }

    private static final Map<String, Object> INVENTORY_PAGE = Map.of("url", "https://www.saucedemo.com/inventory.html", "bodyClass", "");

    @Test
    @DisplayName("Should turn a not-found into not-actionable when the element is in the DOM but hidden")
    void shouldReclassifyHiddenElement() {
        Map<String, Object> hiddenLogout = Map.of(
                "expression", "By.cssSelector: [data-test=\"logout-sidebar-link\"]",
                "count", 1,
                "displayedToSelenium", false,
                "samples", List.of(Map.of("hiddenReasons", List.of("display:none on div.bm-menu-wrap", "hidden attribute on div.bm-menu-wrap"))));

        Diagnosis refined = FailureArtifacts.refineWithTrace(NOT_FOUND, trace(INVENTORY_PAGE, List.of(hiddenLogout), List.of()));

        assertThat(refined.category()).isEqualTo(FailureCategory.ELEMENT_NOT_ACTIONABLE);
        assertThat(refined.title()).contains("logout-sidebar-link").contains("display:none on div.bm-menu-wrap");
    }

    @Test
    @DisplayName("Should turn a not-found into a navigation failure when the page is the browser error page")
    void shouldReclassifyBrowserErrorPage() {
        Map<String, Object> errorPage = Map.of("url", "http://localhost:1/", "bodyClass", "neterror");
        Map<String, Object> failedDocument = Map.of("url", "http://localhost:1/", "failure", "\"net::ERR_UNSAFE_PORT\"", "method", "GET");
        Map<String, Object> absentUsername = Map.of("expression", "By.cssSelector: [data-test=\"username\"]", "count", 0);

        Diagnosis refined = FailureArtifacts.refineWithTrace(NOT_FOUND, trace(errorPage, List.of(absentUsername), List.of(failedDocument)));

        assertThat(refined.category()).isEqualTo(FailureCategory.NAVIGATION_NETWORK);
        assertThat(refined.title()).contains("http://localhost:1/").contains("net::ERR_UNSAFE_PORT");
    }

    @Test
    @DisplayName("Should keep not-found when the element is really absent from a healthy page")
    void shouldKeepRealNotFound() {
        Map<String, Object> absent = Map.of("expression", "By.cssSelector: [data-test=\"x\"]", "count", 0);

        assertThat(FailureArtifacts.refineWithTrace(NOT_FOUND, trace(INVENTORY_PAGE, List.of(absent), List.of())).category())
                .isEqualTo(FailureCategory.ELEMENT_NOT_FOUND);
    }

    @Test
    @DisplayName("Should never refine a category other than not-found")
    void shouldLeaveOtherCategoriesAlone() {
        Diagnosis mismatch = FailureClassifier.classify("org.opentest4j.AssertionFailedError: \nexpected: \"a\"\n but was: \"b\"");
        Map<String, Object> errorPage = Map.of("url", "http://localhost:1/", "bodyClass", "neterror");

        assertThat(FailureArtifacts.refineWithTrace(mismatch, trace(errorPage, List.of(), List.of()))).isEqualTo(mismatch);
    }
}
