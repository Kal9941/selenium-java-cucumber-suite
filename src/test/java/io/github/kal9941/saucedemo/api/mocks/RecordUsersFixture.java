package io.github.kal9941.saucedemo.api.mocks;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.kal9941.saucedemo.api.Contracts;
import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.diagnostics.Json;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

/**
 * Refreshes {@code src/test/resources/mocks/users.json} from the real API. Run it with
 * {@code ./mvnw test -Precord-mocks}. The name does not end in {@code Test}, so no regular
 * profile picks it up. The fixture is written only after the response passes its contract.
 */
public final class RecordUsersFixture {

    private static final Path FIXTURE = Path.of("src/test/resources/mocks/users.json");

    @Test
    void recordUsersFixture() {
        String url = Env.API_URL + "/users";
        Response response = RestAssured.get(url);
        assertThat(response.getStatusCode())
                .as("GET %s answered %d; fixture left untouched", url, response.getStatusCode())
                .isEqualTo(200);
        String body = response.getBody().asString();
        Contracts.assertContract("user-list", body, "GET /users");

        List<?> users = JsonMapper.builder().build().readValue(body, List.class);
        Json.write(FIXTURE, Json.pretty(users) + "\n");
        System.out.println("Recorded " + users.size() + " users from " + url + " into src/test/resources/mocks/users.json");
    }
}
