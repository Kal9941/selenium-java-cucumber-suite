package io.github.kal9941.saucedemo.diagnostics;

import io.github.kal9941.saucedemo.support.Eventually;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import org.assertj.core.api.Assertions;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.module.Script;
import org.openqa.selenium.bidi.script.ChannelValue;

/**
 * Records every alert, confirm and prompt a page opens, through a WebDriver BiDi channel (P1-04).
 * A preload script installs it before the scripts of every later document, so a reload or a
 * navigation does not lose it; the current document gets it at once.
 */
public final class DialogSpy implements AutoCloseable {

    private static final String CHANNEL = "dialog-spy";
    private static final String INSTALL = """
            (report) => ['alert', 'confirm', 'prompt'].forEach((kind) => {
              window[kind] = (message) => { report(kind + ': ' + message); };
            })""";

    private final Script script;
    private final String context;
    private final List<String> messages = new CopyOnWriteArrayList<>();

    public DialogSpy(WebDriver driver) {
        this.context = driver.getWindowHandle();
        this.script = new Script(driver);
        script.onMessage(message -> {
            if (CHANNEL.equals(message.getChannel())) {
                messages.add(String.valueOf(message.getData().getValue().orElse(null)));
            }
        });
        script.addPreloadScript(INSTALL, List.of(new ChannelValue(CHANNEL)));
        call(INSTALL);
    }

    /**
     * Dialogs opened so far, e.g. {@code "alert: 1"}. A marker sent through the same channel must
     * arrive first: messages come in order, so nothing opened earlier is missed, and a dead channel
     * fails instead of reading as "no dialog".
     */
    public List<String> dialogs() {
        String marker = "marker " + UUID.randomUUID();
        call("(report) => report('" + marker + "')");
        Eventually.assertThat(() -> messages, seen -> Assertions.assertThat(seen).as("dialog spy channel").contains(marker));
        return messages.stream().filter(message -> !message.startsWith("marker ")).toList();
    }

    private void call(String function) {
        script.callFunctionInBrowsingContext(context, function, false,
                Optional.of(List.of(new ChannelValue(CHANNEL))), Optional.empty(), Optional.empty());
    }

    @Override
    public void close() {
        try {
            script.close();
        } catch (RuntimeException ignored) {
            // the browser may already be gone; closing listeners is best effort
        }
    }
}
