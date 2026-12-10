package io.github.kal9941.saucedemo.context;

import io.github.kal9941.saucedemo.api.ExchangeRecorder;
import io.github.kal9941.saucedemo.api.UsersApi;
import io.github.kal9941.saucedemo.data.Factories.UserPayload;
import io.restassured.response.Response;

/** API state of one scenario: the client, its recorded exchanges and the data the steps share. */
public class ApiSession {

    private final ExchangeRecorder recorder = new ExchangeRecorder();
    private final UsersApi users = new UsersApi(recorder);
    private Response response;
    private UserPayload payload;
    private String newUsername;

    public UsersApi users() {
        return users;
    }

    public ExchangeRecorder recorder() {
        return recorder;
    }

    public Response response() {
        if (response == null) {
            throw new IllegalStateException("No request was sent in this scenario yet");
        }
        return response;
    }

    public void response(Response response) {
        this.response = response;
    }

    public UserPayload payload() {
        return payload;
    }

    public void payload(UserPayload payload) {
        this.payload = payload;
    }

    public String newUsername() {
        return newUsername;
    }

    public void newUsername(String newUsername) {
        this.newUsername = newUsername;
    }
}
