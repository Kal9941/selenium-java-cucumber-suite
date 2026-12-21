package io.github.kal9941.saucedemo.unit;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.kal9941.saucedemo.diagnostics.FailureArtifacts;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** The {@code last-failure.log} text: the last WebDriver commands block (P1-03). */
class FailureLogFormatTest {

    private static Map<String, Object> record() {
        Map<String, Object> record = new LinkedHashMap<>();
        record.put("category", "ELEMENT_NOT_FOUND");
        record.put("title", "Element not found");
        record.put("test", "cart.feature › Shopping cart › Should x [chrome]");
        record.put("project", "chrome");
        record.put("file", "features/ui/cart.feature:8");
        record.put("recommendedAction", "Check the locator");
        record.put("artifacts", Map.of());
        record.put("error", "boom");
        return record;
    }

    @Test
    @DisplayName("Should list the last WebDriver commands in the failure log")
    void shouldListTheLastCommandsInTheLog() {
        Map<String, Object> record = record();
        record.put("commands", List.of("#001 +0ms get https://www.saucedemo.com 120ms OK"));

        assertThat(FailureArtifacts.format(record))
                .contains("Last commands:\n  #001 +0ms get https://www.saucedemo.com 120ms OK\n");
    }

    @Test
    @DisplayName("Should leave the commands block out when no command was recorded")
    void shouldOmitTheBlockWithoutCommands() {
        assertThat(FailureArtifacts.format(record())).doesNotContain("Last commands:");
    }
}
