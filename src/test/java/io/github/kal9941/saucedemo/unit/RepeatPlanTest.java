package io.github.kal9941.saucedemo.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.kal9941.saucedemo.RepeatPlan;
import io.github.kal9941.saucedemo.diagnostics.Session;
import io.github.kal9941.saucedemo.driver.AuthSession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.openqa.selenium.Cookie;

/** Repetition harness (P1-03): selection rules, per-repetition outputs and the tally. */
class RepeatPlanTest {

    private static final String NAME = "^Should keep the cart";

    @AfterEach
    void resetRepetition() {
        Session.setRepetition(0);
    }

    @Test
    @DisplayName("Should refuse to repeat without a scenario name or a feature")
    void shouldRefuseWithoutAFilter() {
        assertThatThrownBy(() -> RepeatPlan.from(Map.of("repeat", "5")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("--repeat");
    }

    @Test
    @DisplayName("Should refuse fewer than one repetition")
    void shouldRefuseLessThanOne() {
        assertThatThrownBy(() -> RepeatPlan.from(Map.of("repeat", "0", "cucumber.filter.name", NAME)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("--repeat");
    }

    @Test
    @DisplayName("Should write the Cucumber reports of each repetition to its own folder, one scenario at a time")
    void shouldWriteReportsPerRepetition() {
        RepeatPlan plan = RepeatPlan.from(Map.of("repeat", "30", "cucumber.filter.name", NAME));

        Map<String, String> config = plan.launcherConfig(7);

        assertThat(plan.reportDir(7)).isEqualTo("target/cucumber/r07");
        assertThat(config.get("cucumber.plugin"))
                .contains("html:target/cucumber/r07/report.html", "junit:target/cucumber/r07/junit.xml",
                        "summary", "io.qameta.allure.cucumber8jvm.AllureCucumber8Jvm",
                        "io.github.kal9941.saucedemo.diagnostics.FailureListener")
                .doesNotContain("html:target/cucumber/report.html");
        assertThat(config).containsEntry("cucumber.execution.parallel.enabled", "false")
                .containsEntry("cucumber.filter.name", NAME);
    }

    @Test
    @DisplayName("Should judge a repetition by the scenarios that actually started")
    void shouldJudgeARepetitionByStartedScenarios() {
        // Cucumber counts the scenarios a name filter later excludes as found: only started ones count.
        assertThat(RepeatPlan.verdict(0, 0)).isEqualTo(RepeatPlan.Verdict.NO_MATCH);
        assertThat(RepeatPlan.verdict(1, 0)).isEqualTo(RepeatPlan.Verdict.PASSED);
        assertThat(RepeatPlan.verdict(1, 1)).isEqualTo(RepeatPlan.Verdict.FAILED);
    }

    @Test
    @DisplayName("Should report an engine failure, not an empty selection, when nothing started but something failed")
    void shouldTellAnEngineFailureFromNoMatch() {
        // e.g. a feature that does not parse: no test starts, the engine reports a failure.
        assertThat(RepeatPlan.verdict(0, 1)).isEqualTo(RepeatPlan.Verdict.ENGINE_FAILED);
    }

    @Test
    @DisplayName("Should summarize passed and failed repetitions with the folder of each failure")
    void shouldFormatTheTally() {
        String tally = RepeatPlan.tally(30, List.of(7, 19), n -> "reports/failures/x-r%02d".formatted(n));

        assertThat(tally).startsWith("repeat 30: passed 28 · failed 2 → r07, r19")
                .contains("  r07: reports/failures/x-r07/last-failure.log", "  r19: reports/failures/x-r19/last-failure.log");
        assertThat(RepeatPlan.tally(3, List.of(), n -> "unused")).isEqualTo("repeat 3: passed 3 · failed 0");
    }

    @Test
    @DisplayName("Should open the report of the first failed repetition, or of the last one when all passed")
    void shouldChooseTheReportToOpen() {
        RepeatPlan plan = RepeatPlan.from(Map.of("repeat", "30", "cucumber.filter.name", NAME));

        assertThat(plan.reportToOpen(List.of(7, 19))).isEqualTo("target/cucumber/r07/report.html");
        assertThat(plan.reportToOpen(List.of())).isEqualTo("target/cucumber/r30/report.html");
    }

    @Test
    @DisplayName("Should clear the repetitions of an earlier run and keep every other folder")
    void shouldClearEarlierRepetitions(@TempDir Path parent) throws IOException {
        for (String folder : List.of("topic-r01", "topic-r120", "topic", "topic-retry", "other-r01")) {
            Files.createDirectories(parent.resolve(folder).resolve("entries"));
            Files.writeString(parent.resolve(folder).resolve("entries/last-failure.log"), "x");
        }

        Session.clearRepetitions(parent, "topic-");
        Session.clearRepetitions(parent.resolve("missing"), "");

        try (Stream<Path> left = Files.list(parent)) {
            assertThat(left.map(path -> path.getFileName().toString()))
                    .containsExactlyInAnyOrder("topic", "topic-retry", "other-r01");
        }
    }

    @Test
    @DisplayName("Should suffix the session label with the repetition number and restore it afterwards")
    void shouldSuffixTheSessionLabel() {
        String base = Session.label();

        Session.setRepetition(7);
        assertThat(Session.label()).isEqualTo(base + "-r07");
        assertThat(Session.failuresDir().getFileName().toString()).isEqualTo(base + "-r07");

        Session.setRepetition(0);
        assertThat(Session.label()).isEqualTo(base);
    }

    @Test
    @DisplayName("Should forget the cached login so the next repetition logs in through the UI")
    void shouldForgetTheCachedLogin() {
        AuthSession.remember(new Cookie("session-username", "standard_user"));
        assertThat(AuthSession.hasCachedSession()).isTrue();

        AuthSession.reset();

        assertThat(AuthSession.hasCachedSession()).isFalse();
    }
}
