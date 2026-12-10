package io.github.kal9941.saucedemo.api;

import io.github.kal9941.saucedemo.diagnostics.Sanitize;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps the HTTP exchanges of one scenario (method, URL, status, time, truncated bodies), so an
 * API failure artifact shows what was really sent and received. Scenario-scoped through
 * PicoContainer: parallel scenarios never share a recorder.
 */
public class ExchangeRecorder implements Filter {

    private static final int MAX_BODY = 2_000;

    private final List<Map<String, Object>> exchanges = new ArrayList<>();

    @Override
    public Response filter(FilterableRequestSpecification request, FilterableResponseSpecification responseSpec, FilterContext context) {
        long start = System.nanoTime();
        Response response = context.next(request, responseSpec);
        Map<String, Object> exchange = new LinkedHashMap<>();
        exchange.put("method", request.getMethod());
        exchange.put("url", request.getURI());
        exchange.put("requestBody", truncate(request.getBody() == null ? null : String.valueOf(request.<Object>getBody())));
        exchange.put("status", response.getStatusCode());
        exchange.put("contentType", response.getContentType());
        exchange.put("durationMs", Duration.ofNanos(System.nanoTime() - start).toMillis());
        exchange.put("responseBody", truncate(response.getBody().asString()));
        synchronized (exchanges) {
            exchanges.add(exchange);
        }
        return response;
    }

    public List<Map<String, Object>> exchanges() {
        synchronized (exchanges) {
            return List.copyOf(exchanges);
        }
    }

    /** "GET /users/1"-style label of the last call, used to name contract checks. */
    public String lastOperation() {
        synchronized (exchanges) {
            if (exchanges.isEmpty()) {
                return "no request";
            }
            Map<String, Object> last = exchanges.getLast();
            String url = String.valueOf(last.get("url")).replaceFirst("^https?://[^/]+", "");
            return last.get("method") + " " + url.replaceAll("/\\d+(?=$|/|\\?)", "/:id");
        }
    }

    private static String truncate(String body) {
        if (body == null) {
            return null;
        }
        String masked = Sanitize.maskSecrets(body);
        return masked.length() > MAX_BODY ? masked.substring(0, MAX_BODY) + "…" : masked;
    }
}
