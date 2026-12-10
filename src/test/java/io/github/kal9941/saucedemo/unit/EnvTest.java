package io.github.kal9941.saucedemo.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.kal9941.saucedemo.config.Env;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Boolean switches are strict: a typo fails fast instead of silently falling back. */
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
}
