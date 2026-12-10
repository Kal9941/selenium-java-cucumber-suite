package io.github.kal9941.saucedemo.api.mocks;

import io.restassured.builder.ResponseBuilder;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Answers the {@code /users} calls from the recorded fixture ({@code /mocks/users.json}) instead of
 * the network, so API scenarios run hermetically. The rules mirror what JSONPlaceholder answered
 * when measured, quirks included (see {@code PROJECT_CONTEXT.md} §8). It never calls
 * {@code context.next(...)}: the request cannot reach the network. Nothing persists between
 * requests and every body is a fresh copy, so scenarios running in parallel never share state.
 */
public final class MockUsersFilter implements Filter {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final Pattern ROUTE = Pattern.compile("^/users(?:/([^/?#]+))?$");
    /** No leading zero: the real API answers 404 for /users/01 (measured 2026-12-10). */
    private static final Pattern NUMERIC_ID = Pattern.compile("[1-9]\\d{0,8}");
    private static final ArrayNode USERS = loadFixture();

    @Override
    public Response filter(FilterableRequestSpecification request, FilterableResponseSpecification responseSpec, FilterContext context) {
        String method = request.getMethod();
        String path = URI.create(request.getURI()).getPath();
        Matcher route = ROUTE.matcher(path);
        if (!route.matches()) {
            throw unsupported(method, path);
        }
        String segment = route.group(1);
        if (segment == null) {
            return switch (method) {
                case "GET" -> respond(200, USERS.deepCopy());
                case "POST" -> respond(201, withId(payload(request), USERS.size() + 1));
                default -> throw unsupported(method, path);
            };
        }
        JsonNode known = find(segment);
        return switch (method) {
            case "GET" -> known == null ? respond(404, JSON.createObjectNode()) : respond(200, known.deepCopy());
            case "PUT" -> known == null
                    ? respond(404, JSON.createObjectNode())
                    : respond(200, withId(payload(request), known.get("id").asInt()));
            case "PATCH" -> {
                ObjectNode merged = known == null ? JSON.createObjectNode() : ((ObjectNode) known).deepCopy();
                merged.setAll(payload(request));
                yield respond(200, merged);
            }
            case "DELETE" -> respond(200, JSON.createObjectNode());
            default -> throw unsupported(method, path);
        };
    }

    private static ArrayNode loadFixture() {
        try (InputStream in = MockUsersFilter.class.getResourceAsStream("/mocks/users.json")) {
            if (in == null) {
                throw new IllegalStateException("[mocks] /mocks/users.json is missing from the classpath");
            }
            return (ArrayNode) JSON.readTree(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("[mocks] could not read /mocks/users.json", e);
        }
    }

    /** The fixture user with this id, or null when the segment is non-numeric or unknown. */
    private static JsonNode find(String segment) {
        if (!NUMERIC_ID.matcher(segment).matches()) {
            return null;
        }
        int id = Integer.parseInt(segment);
        for (JsonNode user : USERS) {
            if (user.get("id").asInt() == id) {
                return user;
            }
        }
        return null;
    }

    /** The request body as an object; a missing or non-object body counts as {@code {}}. */
    private static ObjectNode payload(FilterableRequestSpecification request) {
        Object body = request.getBody();
        JsonNode tree = switch (body) {
            case null -> null;
            case String text -> text.isBlank() ? null : JSON.readTree(text);
            default -> JSON.valueToTree(body);
        };
        return tree instanceof ObjectNode object ? object.deepCopy() : JSON.createObjectNode();
    }

    private static ObjectNode withId(ObjectNode body, int id) {
        body.put("id", id);
        return body;
    }

    private static Response respond(int status, JsonNode body) {
        return new ResponseBuilder()
                .setStatusCode(status)
                .setContentType("application/json; charset=utf-8")
                .setBody(JSON.writeValueAsString(body))
                .build();
    }

    private static UnsupportedOperationException unsupported(String method, String path) {
        return new UnsupportedOperationException("[mocks] No mock for " + method + " " + path
                + ". Measure it on the real API first ([R-REAL]) and add the rule to MockUsersFilter.");
    }
}
