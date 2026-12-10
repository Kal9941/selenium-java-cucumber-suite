package io.github.kal9941.saucedemo.api;

import static io.restassured.RestAssured.given;

import io.github.kal9941.saucedemo.api.mocks.MockUsersFilter;
import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.data.Factories.UserPayload;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

/**
 * Service Object for JSONPlaceholder {@code /users}. Returns the raw {@link Response}: status and
 * contract are asserted in the steps, so a failing call is never hidden inside the client.
 */
public class UsersApi {

    private final ExchangeRecorder recorder;

    public UsersApi(ExchangeRecorder recorder) {
        this.recorder = recorder;
    }

    private RequestSpecification request() {
        RequestSpecification spec = given()
                .baseUri(Env.API_URL)
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .filter(recorder);
        // After the recorder, so the recorded exchange is the mocked one.
        return Env.MOCKS ? spec.filter(new MockUsersFilter()) : spec;
    }

    public Response list() {
        return request().get("/users");
    }

    public Response getById(int id) {
        return request().get("/users/{id}", id);
    }

    public Response create(UserPayload payload) {
        return request().body(payload).post("/users");
    }

    public Response replace(int id, UserPayload payload) {
        return request().body(payload).put("/users/{id}", id);
    }

    public Response patch(int id, Map<String, Object> fields) {
        return request().body(fields).patch("/users/{id}", id);
    }

    public Response remove(int id) {
        return request().delete("/users/{id}", id);
    }
}
