package io.github.kal9941.saucedemo.data;

import java.util.Map;

/** Public SauceDemo accounts. All of them share the same password ({@code Env.SAUCE_PASSWORD}). */
public final class Users {

    public static final String STANDARD = "standard_user";
    public static final String LOCKED_OUT = "locked_out_user";
    public static final String PROBLEM = "problem_user";
    public static final String PERFORMANCE_GLITCH = "performance_glitch_user";
    public static final String ERROR = "error_user";
    public static final String VISUAL = "visual_user";

    /** Business names used in the Gherkin ("standard", "locked out") mapped to the account. */
    private static final Map<String, String> BY_ROLE = Map.of(
            "standard", STANDARD,
            "locked out", LOCKED_OUT,
            "problem", PROBLEM,
            "performance glitch", PERFORMANCE_GLITCH,
            "error", ERROR,
            "visual", VISUAL);

    private Users() {
    }

    public static String byRole(String role) {
        String username = BY_ROLE.get(role);
        if (username == null) {
            throw new IllegalArgumentException("Unknown SauceDemo user role '" + role + "'; known: " + BY_ROLE.keySet());
        }
        return username;
    }
}
