package io.github.kal9941.saucedemo.driver;

import java.util.Base64;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.BiDiException;
import org.openqa.selenium.bidi.browsingcontext.BrowsingContext;
import org.openqa.selenium.bidi.browsingcontext.CaptureScreenshotParameters;
import org.openqa.selenium.bidi.emulation.Emulation;
import org.openqa.selenium.bidi.emulation.SetNetworkConditionsParameters;
import org.openqa.selenium.bidi.module.Network;
import org.openqa.selenium.bidi.network.AddInterceptParameters;
import org.openqa.selenium.bidi.network.BytesValue;
import org.openqa.selenium.bidi.network.ContinueRequestParameters;
import org.openqa.selenium.bidi.network.Header;
import org.openqa.selenium.bidi.network.InterceptPhase;
import org.openqa.selenium.bidi.network.ProvideResponseParameters;
import org.openqa.selenium.bidi.network.UrlPattern;
import org.openqa.selenium.print.PrintOptions;

/**
 * Changes what the browser sees through WebDriver BiDi (P1-04): failing requests, no network, a
 * phone viewport, and the page printed to PDF. One instance per scenario; the browser closes with
 * the scenario, so nothing needs to be undone.
 *
 * <p>Chrome and Edge hang a classic {@code driver.get} whose own requests are intercepted
 * ({@code .agents/AGENTS.md} §4.2): intercept the application host only after its page is open.
 */
public final class BrowserControl implements AutoCloseable {

    private final WebDriver driver;
    private final Queue<RuntimeException> problems = new ConcurrentLinkedQueue<>();
    /** BiDi commands sent from inside an event callback would block the connection that answers them. */
    private final ExecutorService answers = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "bidi-answers");
        thread.setDaemon(true);
        return thread;
    });
    private Network network;

    public BrowserControl(WebDriver driver) {
        this.driver = driver;
    }

    /** Every request to {@code host} fails as if the server could not be reached. */
    public void makeUnreachable(String host) {
        intercept(host, url -> true, id -> network.failRequest(id));
    }

    /** Requests to {@code host} whose URL contains a match for the regex get an empty {@code status} response. */
    public void answerWithStatus(String host, String urlRegex, int status) {
        Predicate<String> selected = Pattern.compile(urlRegex).asPredicate();
        intercept(host, selected, id -> network.provideResponse(new ProvideResponseParameters(id)
                .statusCode(status)
                .reasonPhrase("Simulated")
                .headers(List.of(new Header("content-type", text("text/plain"))))
                .body(text(""))));
    }

    /** Fails if an intercepted request could not be answered: the simulation itself did not work. */
    public void requireEveryRequestAnswered() {
        if (!problems.isEmpty()) {
            throw new AssertionError("WebDriver BiDi could not answer " + problems.size() + " intercepted request(s)", problems.peek());
        }
    }

    public void goOffline() {
        new Emulation(driver).setNetworkConditions(SetNetworkConditionsParameters.offline().contexts(List.of(driver.getWindowHandle())));
    }

    /** At a pixel ratio of 1, whatever the zoom of the screen this runs on. */
    public void setViewport(int width, int height) {
        page().setViewport(width, height, 1.0);
    }

    /** PNG of the whole page, including what is out of view. */
    public byte[] capturePage() {
        return Base64.getDecoder().decode(page().captureScreenshot(
                new CaptureScreenshotParameters().origin(CaptureScreenshotParameters.Origin.DOCUMENT)));
    }

    /** The current page printed to PDF. */
    public byte[] printToPdf() {
        return Base64.getDecoder().decode(page().print(new PrintOptions()));
    }

    private BrowsingContext page() {
        return new BrowsingContext(driver, driver.getWindowHandle());
    }

    private void intercept(String host, Predicate<String> selected, Consumer<String> answer) {
        if (network != null) {
            throw new IllegalStateException("One network simulation per scenario");
        }
        network = new Network(driver);
        network.onBeforeRequestSent(event -> {
            if (!event.isBlocked()) {
                return;
            }
            String id = event.getRequest().getRequestId();
            boolean simulated = selected.test(event.getRequest().getUrl());
            answers.execute(() -> answer(id, simulated ? answer : other -> network.continueRequest(new ContinueRequestParameters(other))));
        });
        network.addIntercept(new AddInterceptParameters(InterceptPhase.BEFORE_REQUEST_SENT)
                .urlPattern(new UrlPattern().protocol("https").hostname(host)));
    }

    private void answer(String id, Consumer<String> answer) {
        try {
            answer.accept(id);
        } catch (BiDiException e) {
            // Firefox reports each product image twice, and the second copy may already be gone.
            if (!String.valueOf(e.getMessage()).contains("no such request")) {
                problems.add(e);
            }
        } catch (RuntimeException e) {
            problems.add(e);
        }
    }

    private static BytesValue text(String value) {
        return new BytesValue(BytesValue.Type.STRING, value);
    }

    @Override
    public void close() {
        answers.shutdownNow();
        try {
            if (network != null) {
                network.close();
            }
        } catch (RuntimeException ignored) {
            // the browser may already be gone; closing listeners is best effort
        }
    }
}
