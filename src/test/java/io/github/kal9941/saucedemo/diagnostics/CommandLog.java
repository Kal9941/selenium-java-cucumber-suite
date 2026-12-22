package io.github.kal9941.saucedemo.diagnostics;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.LongSupplier;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsElement;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.events.WebDriverListener;

/**
 * Every WebDriver command of one scenario, recorded through Selenium's {@code EventFiringDecorator}
 * (P1-03). One instance per {@code UiSession}: parallel scenarios never share a log. Only shown when
 * the scenario fails: the last {@link #REPORTED} lines go into the failure artifacts.
 *
 * <p>Repeated commands collapse into one line with a count: an explicit wait polls every 500 ms
 * ({@code findElement}, plus {@code isDisplayed} / {@code isEnabled} when the element exists),
 * and dozens of identical lines would push the scenario's real steps out of the report.
 */
public final class CommandLog implements WebDriverListener {

    public static final int REPORTED = 50;
    static final int CAPACITY = 200;
    private static final int MAX_TEXT = 120;
    private static final int MAX_CYCLE = 3;
    /** Bookkeeping calls that say nothing about what the scenario did. */
    private static final Set<String> IGNORED = Set.of(
            "toString", "hashCode", "equals", "getWrappedDriver", "getWrappedElement", "getCoordinates", "getId");

    private final LongSupplier nanoClock;
    private final long startedAt;
    private final List<Entry> entries = new ArrayList<>();
    /** Keyed by the element itself: {@code RemoteWebElement} equality is the browser element id. */
    private final Map<Object, String> locators = Collections.synchronizedMap(new HashMap<>());
    private final ThreadLocal<Deque<Long>> callStarts = ThreadLocal.withInitial(ArrayDeque::new);
    private int sequence;

    public CommandLog() {
        this(System::nanoTime);
    }

    public CommandLog(LongSupplier nanoClock) {
        this.nanoClock = nanoClock;
        this.startedAt = nanoClock.getAsLong();
    }

    /** Records one command that starts now; consecutive identical commands merge into the previous line. */
    public void record(String command, String target, String args, long durationMs, String result) {
        recordAt(nanoClock.getAsLong(), command, target, args, durationMs, result);
    }

    private synchronized void recordAt(long startNanos, String command, String target, String args, long durationMs, String result) {
        Step step = new Step(command, clip(Sanitize.maskSecrets(target)), clip(Sanitize.maskSecrets(args)), result);
        long offsetMs = Math.max(0, (startNanos - startedAt) / 1_000_000L);
        entries.add(new Entry(++sequence, offsetMs, List.of(step), durationMs, 1));
        fold();
        sequence = entries.getLast().sequence;
        if (entries.size() > CAPACITY) {
            entries.removeFirst();
        }
    }

    /**
     * Collapses the newest entries when they repeat what came just before: a single command (an
     * absent element polled by a wait) or a cycle of up to {@link #MAX_CYCLE} commands (a hidden
     * element polled with findElement + isDisplayed, a disabled one with + isEnabled).
     */
    private void fold() {
        int n = entries.size();
        for (int k = 1; k <= MAX_CYCLE && n > k; k++) {
            List<Entry> tail = entries.subList(n - k, n);
            if (!tail.stream().allMatch(Entry::isSingle)) {
                continue;
            }
            List<Step> tailSteps = tail.stream().map(entry -> entry.steps.getFirst()).toList();
            long tailDuration = tail.stream().mapToLong(entry -> entry.durationMs).sum();
            Entry previous = entries.get(n - k - 1);
            if (previous.steps.equals(tailSteps)) {
                previous.count++;
                previous.durationMs += tailDuration;
                tail.clear();
                return;
            }
            if (k > 1 && n >= 2 * k) {
                List<Entry> block = entries.subList(n - 2 * k, n - k);
                if (block.stream().allMatch(Entry::isSingle)
                        && block.stream().map(entry -> entry.steps.getFirst()).toList().equals(tailSteps)) {
                    Entry first = block.getFirst();
                    long blockDuration = block.stream().mapToLong(entry -> entry.durationMs).sum();
                    Entry cycle = new Entry(first.sequence, first.offsetMs, tailSteps, blockDuration + tailDuration, 2);
                    entries.subList(n - 2 * k, n).clear();
                    entries.add(cycle);
                    return;
                }
            }
        }
    }

    /** At most {@link #REPORTED} rendered lines, oldest first. */
    public synchronized List<String> lastLines() {
        List<String> lines = new ArrayList<>();
        int skip = Math.max(0, entries.size() - REPORTED);
        for (Entry entry : entries) {
            if (skip-- > 0) {
                continue;
            }
            lines.add(entry.render());
        }
        return lines;
    }

    public String render() {
        return String.join("\n", lastLines());
    }

    @Override
    public void beforeAnyCall(Object target, Method method, Object[] args) {
        callStarts.get().push(nanoClock.getAsLong());
    }

    @Override
    public void afterAnyCall(Object target, Method method, Object[] args, Object result) {
        remember(args, result);
        log(target, method, args, "OK", callStart());
    }

    @Override
    public void onError(Object target, Method method, Object[] args, InvocationTargetException e) {
        Throwable cause = e.getCause() == null ? e : e.getCause();
        log(target, method, args, cause.getClass().getSimpleName(), callStart());
    }

    /** When the call that just ended started; now when no matching start was seen. */
    private long callStart() {
        Long start = callStarts.get().poll();
        return start == null ? nanoClock.getAsLong() : start;
    }

    /** Elements are described by the locator they were found with. */
    private void remember(Object[] args, Object result) {
        if (args == null || args.length == 0 || !(args[0] instanceof By by)) {
            return;
        }
        if (result instanceof WebElement element) {
            locators.put(unwrap(element), describe(by));
        } else if (result instanceof List<?> elements) {
            elements.forEach(element -> locators.put(unwrap(element), describe(by)));
        }
    }

    private void log(Object target, Method method, Object[] args, String result, long startNanos) {
        String command = method.getName();
        if (IGNORED.contains(command)) {
            return;
        }
        String targetText = null;
        String argsText = null;
        if (args != null && args.length > 0 && args[0] instanceof By by) {
            targetText = describe(by);
        } else if (target instanceof WebElement element) {
            targetText = describe(element);
            argsText = arguments(element, command, args);
        } else if (args != null && args.length > 0) {
            targetText = arguments(null, command, args);
        }
        long durationMs = (nanoClock.getAsLong() - startNanos) / 1_000_000L;
        recordAt(startNanos, command, targetText, argsText, durationMs, result);
    }

    private String describe(WebElement element) {
        String known = locators.get(unwrap(element));
        if (known != null) {
            return known;
        }
        // Fallback: "[[ChromeDriver: …] -> css selector: [data-test="x"]]" minus the outer bracket.
        String text = String.valueOf(element);
        int arrow = text.lastIndexOf("-> ");
        if (arrow < 0) {
            return "element";
        }
        String locator = text.substring(arrow + 3);
        return locator.endsWith("]") ? locator.substring(0, locator.length() - 1) : locator;
    }

    private static Object unwrap(Object element) {
        return element instanceof WrapsElement wrapper ? wrapper.getWrappedElement() : element;
    }

    private static String describe(By by) {
        return by.toString().replaceFirst("^By\\.[a-zA-Z]+: ", "");
    }

    /**
     * Arguments as typed text. Text typed into a password field is never rendered: the type is read
     * from the target the listener receives, which is the undecorated element, so the check itself
     * is not logged.
     */
    private static String arguments(WebElement element, String command, Object[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        if (element != null && command.equals("sendKeys")) {
            String type = safeType(element);
            // A type that cannot be read (stale element) might be a password: mask rather than guess.
            if (type == null || type.equalsIgnoreCase("password")) {
                return "***";
            }
        }
        List<String> parts = new ArrayList<>();
        for (Object arg : args) {
            if (arg instanceof CharSequence[] keys) {
                for (CharSequence key : keys) {
                    parts.add(String.valueOf(key));
                }
            } else if (arg instanceof Collection<?> gesture && !gesture.isEmpty()
                    && gesture.stream().allMatch(Sequence.class::isInstance)) {
                parts.add("[" + countActions(gesture) + " actions]");
            } else if (!(arg instanceof Object[])) {
                parts.add(String.valueOf(arg));
            }
        }
        return parts.isEmpty() ? null : String.join(", ", parts);
    }

    /** Input actions of an {@code Actions} gesture, without the pauses that keep its devices in step. */
    private static long countActions(Collection<?> gesture) {
        return gesture.stream()
                .flatMap(sequence -> ((Collection<?>) ((Sequence) sequence).encode().get("actions")).stream())
                .filter(action -> !"pause".equals(((Map<?, ?>) action).get("type")))
                .count();
    }

    /** The {@code type} attribute, {@code ""} when absent, {@code null} when it cannot be read. */
    private static String safeType(WebElement element) {
        try {
            String type = element.getDomAttribute("type");
            return type == null ? "" : type;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static String clip(String text) {
        if (text == null) {
            return null;
        }
        String flat = text.replaceAll("\\s+", " ").trim();
        return flat.length() > MAX_TEXT ? flat.substring(0, MAX_TEXT) + "…" : flat;
    }

    /** One command as rendered: what was called, on what, with what, and how it ended. */
    private record Step(String command, String target, String args, String result) {

        private String render(boolean withResult) {
            StringBuilder text = new StringBuilder(command);
            if (target != null) {
                text.append(' ').append(target);
            }
            if (args != null) {
                text.append(" \"").append(args).append('"');
            }
            return withResult ? text.append(' ').append(result).toString() : text.toString();
        }
    }

    /** One line: a single command, or a cycle of up to {@link #MAX_CYCLE} commands, repeated {@code count} times. */
    private static final class Entry {
        private final int sequence;
        private final long offsetMs;
        private final List<Step> steps;
        private long durationMs;
        private int count;

        private Entry(int sequence, long offsetMs, List<Step> steps, long durationMs, int count) {
            this.sequence = sequence;
            this.offsetMs = offsetMs;
            this.steps = steps;
            this.durationMs = durationMs;
            this.count = count;
        }

        private boolean isSingle() {
            return steps.size() == 1 && count == 1;
        }

        private String render() {
            boolean sameResult = steps.stream().map(Step::result).distinct().count() == 1;
            StringBuilder line = new StringBuilder(String.format("#%03d +%dms ", sequence, offsetMs));
            line.append(steps.stream().map(step -> step.render(!sameResult)).collect(Collectors.joining(" + ")));
            if (count > 1) {
                line.append(" ×").append(count);
            }
            line.append(' ').append(durationMs).append("ms");
            if (sameResult) {
                line.append(' ').append(steps.getFirst().result());
            }
            return line.toString();
        }
    }
}
