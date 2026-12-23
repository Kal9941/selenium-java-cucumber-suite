package io.github.kal9941.saucedemo.driver;

import java.util.List;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.virtualauthenticator.Credential;
import org.openqa.selenium.virtualauthenticator.HasVirtualAuthenticator;
import org.openqa.selenium.virtualauthenticator.VirtualAuthenticator;
import org.openqa.selenium.virtualauthenticator.VirtualAuthenticatorOptions;

/** A security key simulated by the browser, which registers and uses passkeys without a person or a device. */
public final class VirtualPasskeys {

    private final VirtualAuthenticator authenticator;

    public VirtualPasskeys(WebDriver driver) {
        this.authenticator = ((HasVirtualAuthenticator) driver).addVirtualAuthenticator(new VirtualAuthenticatorOptions());
    }

    /** The site of every passkey it holds. */
    public List<String> sites() {
        return authenticator.getCredentials().stream().map(Credential::getRpId).toList();
    }
}
