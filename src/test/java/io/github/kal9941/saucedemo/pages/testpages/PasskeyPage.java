package io.github.kal9941.saucedemo.pages.testpages;

import io.github.kal9941.saucedemo.config.Env;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/** {@code virtual-authenticator.html}: no controls, only the functions that register and use a passkey. */
public class PasskeyPage extends TestPage {

    public PasskeyPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "/virtual-authenticator.html";
    }

    /** The site a passkey of this page belongs to. */
    public String site() {
        return URI.create(Env.TEST_PAGES_URL).getHost();
    }

    /** Answer of the page: {@code status} is {@code OK} or the error, {@code id} the new passkey. */
    public record Registration(String status, List<Object> id) {
    }

    public Registration register() {
        Map<?, ?> answer = (Map<?, ?>) ((JavascriptExecutor) driver).executeAsyncScript("""
                const done = arguments[arguments.length - 1];
                registerCredential({ rp: { id: arguments[0], name: 'Selenium suite' } })
                    .then(answer => done({ status: answer.status, id: answer.credential ? answer.credential.rawId : [] }));""", site());
        return new Registration((String) answer.get("status"), List.copyOf((List<?>) answer.get("id")));
    }

    /** Asks for the passkey and returns {@code OK} or the error. */
    public String logIn(List<Object> passkeyId) {
        return (String) ((JavascriptExecutor) driver).executeAsyncScript("""
                const done = arguments[arguments.length - 1];
                getCredential([{ type: 'public-key', id: Uint8Array.from(arguments[1]) }], { rpId: arguments[0] })
                    .then(answer => done(answer.status));""", site(), passkeyId);
    }
}
