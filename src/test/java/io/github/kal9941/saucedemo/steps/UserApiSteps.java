package io.github.kal9941.saucedemo.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.kal9941.saucedemo.api.Contracts;
import io.github.kal9941.saucedemo.context.ApiSession;
import io.github.kal9941.saucedemo.data.Factories;
import io.github.kal9941.saucedemo.data.Factories.UserPayload;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public class UserApiSteps {

    /** Fixed id allowed by [R-TIMELESS]: it never exists in JSONPlaceholder. */
    private static final int MISSING_USER_ID = 999_999;
    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final ApiSession api;

    public UserApiSteps(ApiSession api) {
        this.api = api;
    }

    private JsonNode body() {
        return JSON.readTree(api.response().asString());
    }

    @Given("a new user payload")
    public void aNewUserPayload() {
        api.payload(Factories.userPayload());
    }

    @Given("a new username")
    public void aNewUsername() {
        api.newUsername(Factories.userPayload().username());
    }

    @When("I request the list of users")
    public void iRequestTheListOfUsers() {
        api.response(api.users().list());
    }

    @When("I request the user with id {int}")
    public void iRequestTheUserWithId(int id) {
        api.response(api.users().getById(id));
    }

    @When("I request a user that does not exist")
    public void iRequestAUserThatDoesNotExist() {
        api.response(api.users().getById(MISSING_USER_ID));
    }

    @When("I create the user")
    public void iCreateTheUser() {
        api.response(api.users().create(api.payload()));
    }

    @When("I replace the user with id {int}")
    public void iReplaceTheUserWithId(int id) {
        api.response(api.users().replace(id, api.payload()));
    }

    @When("I patch the username of the user with id {int}")
    public void iPatchTheUsernameOfTheUserWithId(int id) {
        api.response(api.users().patch(id, Map.of("username", api.newUsername())));
    }

    @When("I delete the user with id {int}")
    public void iDeleteTheUserWithId(int id) {
        api.response(api.users().remove(id));
    }

    @Then("the response status is {int}")
    public void theResponseStatusIs(int status) {
        assertThat(api.response().statusCode()).as("HTTP status").isEqualTo(status);
    }

    @Then("the response is JSON")
    public void theResponseIsJson() {
        assertThat(api.response().contentType()).contains("application/json");
    }

    @Then("the body honors the {string} contract")
    public void theBodyHonorsTheContract(String schema) {
        Contracts.assertContract(schema, api.response().asString(), api.recorder().lastOperation());
    }

    @Then("every user id in the list is unique")
    public void everyUserIdInTheListIsUnique() {
        Set<Integer> ids = new HashSet<>();
        body().forEach(user -> ids.add(user.get("id").asInt()));
        assertThat(ids).as("distinct user ids").hasSize(body().size());
    }

    @Then("the returned user id is {int}")
    public void theReturnedUserIdIs(int id) {
        assertThat(body().get("id").asInt()).isEqualTo(id);
    }

    @Then("the response echoes the payload with a generated id")
    public void theResponseEchoesThePayloadWithAGeneratedId() {
        assertEchoesPayload();
        assertThat(body().get("id").asInt()).as("generated id").isPositive();
    }

    @Then("the response echoes the payload with id {int}")
    public void theResponseEchoesThePayloadWithId(int id) {
        assertEchoesPayload();
        assertThat(body().get("id").asInt()).isEqualTo(id);
    }

    @Then("the response carries the new username and id {int}")
    public void theResponseCarriesTheNewUsernameAndId(int id) {
        assertThat(body().get("username").asString()).isEqualTo(api.newUsername());
        assertThat(body().get("id").asInt()).isEqualTo(id);
    }

    private void assertEchoesPayload() {
        UserPayload sent = api.payload();
        UserPayload echoed = new UserPayload(body().get("name").asString(), body().get("username").asString(),
                body().get("email").asString(), body().get("phone").asString(), body().get("website").asString());
        assertThat(echoed).as("echoed payload").isEqualTo(sent);
    }
}
