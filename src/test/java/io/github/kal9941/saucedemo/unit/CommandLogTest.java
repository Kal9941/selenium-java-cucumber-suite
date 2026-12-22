package io.github.kal9941.saucedemo.unit;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.diagnostics.CommandLog;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Interactive;
import org.openqa.selenium.interactions.KeyInput;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebElement;

/** Per-scenario WebDriver command log (P1-03): format, collapsing, masking and bounds. */
class CommandLogTest {

    private static final long MS = 1_000_000L;

    private final AtomicLong now = new AtomicLong();
    private final CommandLog log = new CommandLog(now::get);

    @Test
    @DisplayName("Should render one line per command with its offset, target, duration and result")
    void shouldRenderOneLinePerCommand() {
        now.set(1234 * MS);
        log.record("click", "[data-test=\"login-button\"]", null, 38, "OK");

        assertThat(log.lastLines()).containsExactly("#001 +1234ms click [data-test=\"login-button\"] 38ms OK");
    }

    @Test
    @DisplayName("Should collapse consecutive identical commands into one line with a count and the summed duration")
    void shouldCollapseConsecutiveIdenticalEntries() {
        for (int i = 0; i < 20; i++) {
            log.record("findElement", "[data-test=\"checkout\"]", null, 500, "NoSuchElementException");
        }
        log.record("click", "[data-test=\"cancel\"]", null, 10, "OK");
        log.record("findElement", "[data-test=\"checkout\"]", null, 500, "NoSuchElementException");

        assertThat(log.lastLines()).containsExactly(
                "#001 +0ms findElement [data-test=\"checkout\"] ×20 10000ms NoSuchElementException",
                "#002 +0ms click [data-test=\"cancel\"] 10ms OK",
                "#003 +0ms findElement [data-test=\"checkout\"] 500ms NoSuchElementException");
    }

    @Test
    @DisplayName("Should collapse a repeating cycle of commands, as a wait polling a hidden element sends")
    void shouldCollapseRepeatingCycles() {
        log.record("click", "[data-test=\"login-button\"]", null, 30, "OK");
        for (int i = 0; i < 20; i++) {
            log.record("findElement", "[data-test=\"checkout\"]", null, 5, "OK");
            log.record("isDisplayed", "[data-test=\"checkout\"]", null, 3, "OK");
        }
        for (int i = 0; i < 20; i++) {
            log.record("findElement", "[data-test=\"finish\"]", null, 4, "OK");
            log.record("isDisplayed", "[data-test=\"finish\"]", null, 2, "OK");
            log.record("isEnabled", "[data-test=\"finish\"]", null, 1, "OK");
        }

        assertThat(log.lastLines()).containsExactly(
                "#001 +0ms click [data-test=\"login-button\"] 30ms OK",
                "#002 +0ms findElement [data-test=\"checkout\"] + isDisplayed [data-test=\"checkout\"] ×20 160ms OK",
                "#003 +0ms findElement [data-test=\"finish\"] + isDisplayed [data-test=\"finish\"] + isEnabled [data-test=\"finish\"] ×20 140ms OK");
    }

    @Test
    @DisplayName("Should keep a pair of different commands that does not repeat as two lines")
    void shouldNotCollapseAPairThatDoesNotRepeat() {
        log.record("findElement", "[data-test=\"a\"]", null, 1, "OK");
        log.record("click", "[data-test=\"a\"]", null, 1, "OK");
        log.record("findElement", "[data-test=\"b\"]", null, 1, "OK");
        log.record("click", "[data-test=\"b\"]", null, 1, "OK");

        assertThat(log.lastLines()).hasSize(4);
    }

    @Test
    @DisplayName("Should never write a known secret into a line")
    void shouldMaskSecrets() {
        log.record("sendKeys", "[data-test=\"password\"]", Env.SAUCE_PASSWORD, 5, "OK");

        assertThat(log.render()).doesNotContain(Env.SAUCE_PASSWORD).contains("\"***\"");
    }

    @Test
    @DisplayName("Should report only the last 50 lines and keep at most 200")
    void shouldReportOnlyTheLast50OfAtMost200() {
        for (int i = 1; i <= 250; i++) {
            log.record("get", "https://example.test/" + i, null, 1, "OK");
        }

        List<String> lines = log.lastLines();
        assertThat(lines).hasSize(CommandLog.REPORTED);
        assertThat(lines.getFirst()).startsWith("#201 ");
        assertThat(lines.getLast()).startsWith("#250 ");
    }

    @Test
    @DisplayName("Should render a failed command by the simple name of its exception")
    void shouldRenderErrorsBySimpleName() throws NoSuchMethodException {
        Method get = WebDriver.class.getMethod("get", String.class);
        Object[] args = {"https://www.saucedemo.com/"};

        log.beforeAnyCall(null, get, args);
        now.addAndGet(42 * MS);
        log.onError(null, get, args, new InvocationTargetException(new StaleElementReferenceException("stale element")));

        assertThat(log.lastLines()).containsExactly("#001 +0ms get https://www.saucedemo.com/ 42ms StaleElementReferenceException");
    }

    @Test
    @DisplayName("Should describe an element action by the locator the element was found with")
    void shouldDescribeElementsByTheirLocator() throws NoSuchMethodException {
        Method find = WebDriver.class.getMethod("findElement", By.class);
        Method click = WebElement.class.getMethod("click");
        RemoteWebElement found = new RemoteWebElement();
        found.setId("element-1");
        // The decorator hands the listener a different object for the same browser element.
        RemoteWebElement sameElement = new RemoteWebElement();
        sameElement.setId("element-1");

        log.afterAnyCall(null, find, new Object[]{By.cssSelector("[data-test=\"login-button\"]")}, found);
        log.afterAnyCall(sameElement, click, new Object[0], null);

        assertThat(log.lastLines().getLast()).isEqualTo("#002 +0ms click [data-test=\"login-button\"] 0ms OK");
    }

    @Test
    @DisplayName("Should keep the whole locator when the element was found outside the log")
    void shouldKeepTheWholeLocatorOfAnUnknownElement() throws NoSuchMethodException {
        Method click = WebElement.class.getMethod("click");
        WebElement unknown = new RemoteWebElement() {
            @Override
            public String toString() {
                return "[[ChromeDriver: chrome on windows (aa48)] -> css selector: [data-test=\"username\"]]";
            }
        };

        log.afterAnyCall(unknown, click, new Object[0], null);

        assertThat(log.lastLines().getLast()).isEqualTo("#001 +0ms click css selector: [data-test=\"username\"] 0ms OK");
    }

    @Test
    @DisplayName("Should mask typed text when the field type cannot be read, so a password never leaks")
    void shouldMaskTypedTextWhenTheTypeIsUnreadable() throws NoSuchMethodException {
        Method sendKeys = WebElement.class.getMethod("sendKeys", CharSequence[].class);
        WebElement stale = new RemoteWebElement() {
            @Override
            public String getDomAttribute(String name) {
                throw new StaleElementReferenceException("stale element");
            }
        };
        Object[] args = {new CharSequence[]{"typed-pass-123"}};

        log.beforeAnyCall(stale, sendKeys, args);
        log.onError(stale, sendKeys, args, new InvocationTargetException(new StaleElementReferenceException("stale element")));

        assertThat(log.render()).doesNotContain("typed-pass-123").contains("\"***\"");
    }

    @Test
    @DisplayName("Should show text typed into a field without a type attribute")
    void shouldShowTextTypedIntoAnUntypedField() throws NoSuchMethodException {
        Method sendKeys = WebElement.class.getMethod("sendKeys", CharSequence[].class);
        WebElement untyped = new RemoteWebElement() {
            @Override
            public String getDomAttribute(String name) {
                return null;
            }
        };
        Object[] args = {new CharSequence[]{"Ada"}};

        log.beforeAnyCall(untyped, sendKeys, args);
        log.afterAnyCall(untyped, sendKeys, args, null);

        assertThat(log.render()).contains("\"Ada\"");
    }

    @Test
    @DisplayName("Should count the input actions of a gesture, so repeated gestures collapse")
    void shouldCountTheActionsOfAGesture() throws NoSuchMethodException {
        Method perform = Interactive.class.getMethod("perform", Collection.class);

        for (int i = 0; i < 3; i++) {
            // A pause only keeps the devices in step: it is not something the scenario did.
            Sequence keys = new Sequence(new KeyInput("keyboard"), 0)
                    .addAction(new KeyInput("keyboard").createKeyDown(Keys.TAB.getCodePoint()))
                    .addAction(new KeyInput("keyboard").createKeyUp(Keys.TAB.getCodePoint()));
            Sequence mouse = new Sequence(new PointerInput(PointerInput.Kind.MOUSE, "mouse"), 2);
            log.afterAnyCall(null, perform, new Object[]{List.of(keys, mouse)}, null);
        }

        assertThat(log.lastLines()).containsExactly("#001 +0ms perform [2 actions] ×3 0ms OK");
    }

    @Test
    @DisplayName("Should keep the commands of two scenarios apart")
    void shouldKeepInstancesIsolated() {
        CommandLog other = new CommandLog(now::get);

        log.record("click", "[data-test=\"a\"]", null, 1, "OK");
        other.record("click", "[data-test=\"b\"]", null, 1, "OK");

        assertThat(log.render()).contains("[data-test=\"a\"]").doesNotContain("[data-test=\"b\"]");
        assertThat(other.render()).contains("[data-test=\"b\"]").doesNotContain("[data-test=\"a\"]");
    }
}
