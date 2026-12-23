package io.github.kal9941.saucedemo.data;

import java.util.Arrays;

/** Social networks linked in the SauceDemo footer. Addresses measured on 2026-12-22. */
public enum SocialNetwork {
    X("x", "X", "https://x.com/saucelabs"),
    FACEBOOK("facebook", "Facebook", "https://www.facebook.com/saucelabs"),
    LINKEDIN("linkedin", "LinkedIn", "https://www.linkedin.com/company/sauce-labs/");

    private final String slug;
    private final String displayName;
    private final String address;

    SocialNetwork(String slug, String displayName, String address) {
        this.slug = slug;
        this.displayName = displayName;
        this.address = address;
    }

    /** The name SauceDemo uses in the link's {@code data-test} attribute. */
    public String slug() {
        return slug;
    }

    public String address() {
        return address;
    }

    /** Resolves the name written in a feature file. */
    public static SocialNetwork byName(String name) {
        return Arrays.stream(values())
                .filter(network -> network.displayName.equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown social network '" + name + "'; check SocialNetwork.java"));
    }
}
