package io.github.kal9941.saucedemo.diagnostics;

import com.deque.html.axecore.results.Results;
import com.deque.html.axecore.results.Rule;
import com.deque.html.axecore.selenium.AxeBuilder;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.openqa.selenium.WebDriver;

/** The accessibility rules of axe-core, run on the current page. */
public final class AccessibilityScan {

    private static final Set<String> BLOCKING = Set.of("serious", "critical");

    private final Results results;

    private AccessibilityScan(Results results) {
        this.results = results;
    }

    /** Needs the undecorated driver: axe-core opens a tab of its own to put the results together. */
    public static AccessibilityScan of(WebDriver driver) {
        return new AccessibilityScan(new AxeBuilder().analyze(driver));
    }

    /** Rules the page meets; none means that the scan did not see the page. */
    public int rulesMet() {
        return results.getPasses().size();
    }

    /** Violations of serious or critical impact, ready to read. */
    public List<String> blockingViolations() {
        return results.getViolations().stream().filter(rule -> BLOCKING.contains(rule.getImpact())).map(AccessibilityScan::describe).toList();
    }

    /** Every violation, whatever its impact. */
    public String report() {
        return results.getViolations().isEmpty() ? "No violations"
                : results.getViolations().stream().map(AccessibilityScan::describe).collect(Collectors.joining("\n"));
    }

    private static String describe(Rule rule) {
        String elements = rule.getNodes().stream().map(node -> String.valueOf(node.getTarget())).collect(Collectors.joining(", "));
        return "[" + rule.getImpact() + "] " + rule.getId() + ": " + rule.getHelp() + " · " + elements + " · " + rule.getHelpUrl();
    }
}
