package io.github.kal9941.saucedemo.driver;

import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.data.Users;
import io.github.kal9941.saucedemo.pages.InventoryPage;
import io.github.kal9941.saucedemo.pages.LoginPage;
import java.time.Duration;
import java.time.Instant;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;

/**
 * Logs in through the UI once and reuses the session cookie in every {@code @authenticated}
 * scenario: Selenium's counterpart of Playwright's {@code storageState}.
 *
 * <p>SauceDemo keeps the session in the {@code session-username} cookie, which expires 10 minutes
 * after login ({@code .agents/AGENTS.md} §4.1). The cached cookie is renewed after 8 minutes, so a
 * long run never injects an expired session.
 */
public final class AuthSession {

    private static final String COOKIE = "session-username";
    private static final Duration MAX_AGE = Duration.ofMinutes(8);

    private static Cookie cached;
    private static Instant capturedAt = Instant.EPOCH;

    private AuthSession() {
    }

    /**
     * Forgets the cached login, so the next scenario logs in through the UI. Called by the
     * repetition harness before each repetition: every repetition replays a fresh run.
     */
    public static synchronized void reset() {
        cached = null;
        capturedAt = Instant.EPOCH;
    }

    /** Whether a login cookie is cached (whatever its age). */
    public static synchronized boolean hasCachedSession() {
        return cached != null;
    }

    /** Leaves {@code driver} logged in as the standard user, on the inventory page. */
    public static void establish(WebDriver driver) {
        Cookie session = sessionCookie(driver);
        if (session == null) {
            return; // the driver just logged in through the UI and is already on the inventory
        }
        // A cookie can only be set for the current domain: open the cheapest page of it first.
        driver.get(Env.BASE_URL + "/robots.txt");
        driver.manage().addCookie(session);
        new InventoryPage(driver).open();
    }

    /** The cached cookie, or {@code null} after logging {@code driver} in to refresh it. */
    private static synchronized Cookie sessionCookie(WebDriver driver) {
        if (cached != null && Instant.now().isBefore(capturedAt.plus(MAX_AGE))) {
            return cached;
        }
        LoginPage login = new LoginPage(driver);
        login.open();
        login.login(Users.STANDARD, Env.SAUCE_PASSWORD);
        new InventoryPage(driver).waitUntilLoaded();

        Cookie cookie = driver.manage().getCookieNamed(COOKIE);
        if (cookie == null) {
            throw new IllegalStateException("Login succeeded but the '" + COOKIE + "' cookie is missing: SauceDemo changed its session");
        }
        // Keep only what addCookie needs; the expiry is reapplied by the browser from this value.
        remember(new Cookie.Builder(cookie.getName(), cookie.getValue()).path("/").expiresOn(cookie.getExpiry()).build());
        return null;
    }

    /** Caches a login cookie for the next scenarios. */
    public static synchronized void remember(Cookie session) {
        cached = session;
        capturedAt = Instant.now();
    }
}
