package io.github.kal9941.saucedemo.unit;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.kal9941.saucedemo.api.Contracts;
import io.github.kal9941.saucedemo.api.Contracts.ContractViolationError;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** The JSON Schemas really are strict: drift fails the contract instead of passing silently. */
class ContractsTest {

    /** Echo of POST /users measured on JSONPlaceholder (2026-12-10). */
    private static final String ECHO = """
            {"name":"a","username":"b","email":"c@d.io","phone":"1","website":"x.io","id":11}""";

    @Test
    @DisplayName("Should accept a payload that honors its contract")
    void shouldAcceptValidPayload() {
        assertThatCode(() -> Contracts.assertContract("mutated-user", ECHO, "POST /users")).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Should reject an unexpected field (additionalProperties: false)")
    void shouldRejectUnexpectedField() {
        String drifted = ECHO.replace("\"id\":11", "\"id\":11,\"nickname\":\"new\"");

        assertThatThrownBy(() -> Contracts.assertContract("mutated-user", drifted, "POST /users"))
                .isInstanceOf(ContractViolationError.class)
                .hasMessageContaining("Contract violation [POST /users]")
                .hasMessageContaining("nickname");
    }

    @Test
    @DisplayName("Should reject a malformed email (format is asserted, not only annotated)")
    void shouldRejectMalformedEmail() {
        String badEmail = ECHO.replace("c@d.io", "not-an-email");

        assertThatThrownBy(() -> Contracts.assertContract("mutated-user", badEmail, "POST /users"))
                .isInstanceOf(ContractViolationError.class)
                .hasMessageContaining("email");
    }

    @Test
    @DisplayName("Should list every violation, not only the first")
    void shouldListEveryViolation() {
        String twoIssues = ECHO.replace("\"id\":11", "\"id\":\"11\"").replace("c@d.io", "not-an-email");

        assertThatThrownBy(() -> Contracts.assertContract("mutated-user", twoIssues, "POST /users"))
                .hasMessageContaining("2 issue(s)");
    }
}
