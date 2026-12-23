package io.github.kal9941.saucedemo.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.config.Video;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Switches are strict: a typo fails fast instead of silently falling back. */
class EnvTest {

    @Test
    @DisplayName("Should accept true and false in any case")
    void shouldAcceptTrueAndFalseInAnyCase() {
        assertThat(Env.strictBoolean("MOCKS", "true")).isTrue();
        assertThat(Env.strictBoolean("MOCKS", "FALSE")).isFalse();
    }

    @Test
    @DisplayName("Should reject anything else")
    void shouldRejectAnythingElse() {
        assertThatThrownBy(() -> Env.strictBoolean("MOCKS", "yes"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Invalid environment: MOCKS must be true or false, got 'yes'");
    }

    @Test
    @DisplayName("Should accept the video modes in any case")
    void shouldAcceptTheVideoModesInAnyCase() {
        assertThat(Video.parse("failed")).isEqualTo(Video.FAILED);
        assertThat(Video.parse("ALL")).isEqualTo(Video.ALL);
        assertThat(Video.parse("Off")).isEqualTo(Video.OFF);
    }

    @Test
    @DisplayName("Should reject an unknown video mode")
    void shouldRejectAnUnknownVideoMode() {
        assertThatThrownBy(() -> Video.parse("true"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Invalid environment: VIDEO must be one of [failed, all, off], got 'true'");
    }
}
