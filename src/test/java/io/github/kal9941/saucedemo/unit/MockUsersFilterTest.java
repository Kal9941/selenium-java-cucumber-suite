package io.github.kal9941.saucedemo.unit;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.kal9941.saucedemo.api.Contracts;
import io.github.kal9941.saucedemo.api.ExchangeRecorder;
import io.github.kal9941.saucedemo.api.mocks.MockUsersFilter;
import io.github.kal9941.saucedemo.data.Factories;
import io.github.kal9941.saucedemo.data.Factories.UserPayload;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The mock answers exactly what the real JSONPlaceholder answered when measured (spec 5.1), with no
 * network: the base URI points to a closed port, so any leak fails with a connection error.
 */
class MockUsersFilterTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private static RequestSpecification request(io.restassured.filter.Filter... extra) {
        RequestSpecification spec = given()
                .baseUri("http://127.0.0.1:9")
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
        for (io.restassured.filter.Filter filter : extra) {
            spec = spec.filter(filter);
        }
        return spec.filter(new MockUsersFilter());
    }

    private static String fixtureText() {
        try (InputStream in = MockUsersFilterTest.class.getResourceAsStream("/mocks/users.json")) {
            assertThat(in).as("/mocks/users.json on the classpath").isNotNull();
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static JsonNode fixtureUser(int id) {
        for (JsonNode user : JSON.readTree(fixtureText())) {
            if (user.get("id").asInt() == id) {
                return user;
            }
        }
        throw new IllegalArgumentException("No fixture user " + id);
    }

    private static JsonNode body(Response response) {
        return JSON.readTree(response.getBody().asString());
    }

    private static void assertEchoes(JsonNode body, UserPayload payload, int id) {
        assertThat(body.get("name").asString()).isEqualTo(payload.name());
        assertThat(body.get("username").asString()).isEqualTo(payload.username());
        assertThat(body.get("email").asString()).isEqualTo(payload.email());
        assertThat(body.get("phone").asString()).isEqualTo(payload.phone());
        assertThat(body.get("website").asString()).isEqualTo(payload.website());
        assertThat(body.get("id").asInt()).isEqualTo(id);
    }

    @Test
    @DisplayName("Should keep the fixture valid against the list contract")
    void shouldKeepFixtureValidAgainstListContract() {
        assertThatCode(() -> Contracts.assertContract("user-list", fixtureText(), "GET /users")).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Should list the recorded users as JSON")
    void shouldListTheRecordedUsers() {
        Response response = request().get("/users");

        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(body(response).size()).isEqualTo(10);
        assertThat(response.contentType()).isEqualTo("application/json; charset=utf-8");
    }

    @Test
    @DisplayName("Should answer a known id and 404 with an empty body for unknown or non-numeric ids")
    void shouldAnswerKnownIdAnd404EmptyForUnknownOrNonNumeric() {
        Response known = request().get("/users/1");
        Response unknown = request().get("/users/999999");
        Response nonNumeric = request().get("/users/abc");

        assertThat(known.getStatusCode()).isEqualTo(200);
        assertThat(body(known).get("id").asInt()).isEqualTo(1);
        assertThat(unknown.getStatusCode()).isEqualTo(404);
        assertThat(body(unknown)).isEqualTo(JSON.readTree("{}"));
        assertThat(nonNumeric.getStatusCode()).isEqualTo(404);
        assertThat(body(nonNumeric)).isEqualTo(JSON.readTree("{}"));

        Response leadingZero = request().get("/users/01");
        assertThat(leadingZero.getStatusCode()).isEqualTo(404);
        assertThat(body(leadingZero)).isEqualTo(JSON.readTree("{}"));
    }

    @Test
    @DisplayName("Should echo the payload on POST with the next id and overwrite a payload id")
    void shouldEchoPayloadWithNextIdAndOverwritePayloadId() {
        UserPayload payload = Factories.userPayload();

        Response created = request().body(payload).post("/users");
        Response withId = request().body(Map.of("name", "n", "id", 99)).post("/users");

        assertThat(created.getStatusCode()).isEqualTo(201);
        assertEchoes(body(created), payload, 11);
        assertThat(body(withId).get("id").asInt()).isEqualTo(11);
    }

    @Test
    @DisplayName("Should replace a known user on PUT and answer 404 for an unknown one")
    void shouldReplaceKnownUserAnd404UnknownOnPut() {
        UserPayload payload = Factories.userPayload();

        Response replaced = request().body(payload).put("/users/1");
        Response unknown = request().body(payload).put("/users/999999");

        assertThat(replaced.getStatusCode()).isEqualTo(200);
        assertEchoes(body(replaced), payload, 1);
        assertThat(unknown.getStatusCode()).isEqualTo(404);
        assertThat(body(unknown)).isEqualTo(JSON.readTree("{}"));
    }

    @Test
    @DisplayName("Should merge a PATCH into a known user and echo only the patch for an unknown id")
    void shouldMergePatchAndEchoOnlyPatchForUnknownId() {
        Response merged = request().body("{\"username\":\"z\"}").patch("/users/1");
        Response unknown = request().body("{\"username\":\"z\"}").patch("/users/999999");

        assertThat(merged.getStatusCode()).isEqualTo(200);
        assertThat(body(merged).get("username").asString()).isEqualTo("z");
        assertThat(body(merged).get("email")).isEqualTo(fixtureUser(1).get("email"));
        assertThat(unknown.getStatusCode()).isEqualTo(200);
        assertThat(body(unknown)).isEqualTo(JSON.readTree("{\"username\":\"z\"}"));
    }

    @Test
    @DisplayName("Should answer 200 with an empty body on DELETE for any id")
    void shouldAnswer200EmptyOnDeleteForAnyId() {
        for (String path : new String[] {"/users/1", "/users/999999"}) {
            Response response = request().delete(path);

            assertThat(response.getStatusCode()).as(path).isEqualTo(200);
            assertThat(body(response)).as(path).isEqualTo(JSON.readTree("{}"));
        }
    }

    @Test
    @DisplayName("Should not persist anything between requests")
    void shouldNotPersistAnythingBetweenRequests() {
        request().body(Factories.userPayload()).post("/users");
        request().body("{\"username\":\"z\"}").patch("/users/1");

        Response list = request().get("/users");
        Response first = request().get("/users/1");

        assertThat(body(list).size()).isEqualTo(10);
        assertThat(body(first).get("username")).isEqualTo(fixtureUser(1).get("username"));
    }

    @Test
    @DisplayName("Should fail loudly on a request it does not mock")
    void shouldFailLoudlyOnARequestItDoesNotMock() {
        assertThatThrownBy(() -> request().get("/posts"))
                .hasMessageContaining("No mock for GET /posts")
                .hasMessageContaining("[R-REAL]");
        assertThatThrownBy(() -> request().delete("/users"))
                .hasMessageContaining("No mock for DELETE /users")
                .hasMessageContaining("[R-REAL]");
    }

    @Test
    @DisplayName("Should let the exchange recorder see the mocked exchange")
    void shouldLetTheExchangeRecorderSeeTheMockedExchange() {
        ExchangeRecorder recorder = new ExchangeRecorder();

        request(recorder).get("/users/1");

        assertThat(recorder.exchanges()).hasSize(1);
        assertThat(recorder.exchanges().getFirst()).containsEntry("status", 200);
        assertThat(recorder.lastOperation()).isEqualTo("GET /users/:id");
    }
}
