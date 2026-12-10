package io.github.kal9941.saucedemo.support;

import java.time.Duration;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Retrying assertion for values the UI updates asynchronously (Selenium's counterpart of a
 * Playwright web-first assertion). The assertion is re-read until it passes or the timeout
 * expires; the last real failure is rethrown, so the report keeps "expected X but was Y".
 */
public final class Eventually {

    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(5);
    private static final long POLL_MILLIS = 100;

    private Eventually() {
    }

    public static <T> void assertThat(Supplier<T> actual, Consumer<T> assertion) {
        assertThat(actual, assertion, DEFAULT_TIMEOUT);
    }

    public static <T> void assertThat(Supplier<T> actual, Consumer<T> assertion, Duration timeout) {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (true) {
            try {
                assertion.accept(actual.get());
                return;
            } catch (AssertionError | RuntimeException e) {
                if (System.nanoTime() >= deadline) {
                    throw e;
                }
            }
            try {
                Thread.sleep(POLL_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while waiting for an assertion", e);
            }
        }
    }
}
