package io.github.kal9941.saucedemo.diagnostics;

/**
 * Root-cause categories of a failed scenario ({@code .agents/AGENTS.md} §5 {@code [R-ERR]}).
 * Same set as the Playwright suite, with the Selenium-specific ones: STALE_ELEMENT replaces
 * Playwright's strict-mode violation, and DRIVER_SESSION covers driver start and lost sessions.
 */
public enum FailureCategory {
    API_CONTRACT,
    API_STATUS,
    STALE_ELEMENT,
    ELEMENT_NOT_FOUND,
    ELEMENT_NOT_ACTIONABLE,
    ASSERTION_MISMATCH,
    NAVIGATION_NETWORK,
    DRIVER_SESSION,
    TIMEOUT,
    UNCLASSIFIED
}
