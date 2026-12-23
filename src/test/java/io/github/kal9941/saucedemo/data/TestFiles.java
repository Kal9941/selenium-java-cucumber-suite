package io.github.kal9941.saucedemo.data;

import io.github.kal9941.saucedemo.config.Env;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** The files of the Selenium downloads page, read straight from the server: the oracle for a download. */
public final class TestFiles {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private TestFiles() {
    }

    public static byte[] onTheServer(String name) {
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).followRedirects(HttpClient.Redirect.NORMAL).build()) {
            URI folder = URI.create(Env.TEST_PAGES_URL + "/downloads/");
            URI file = new URI(folder.getScheme(), folder.getAuthority(), folder.getPath() + name, null, null);
            HttpResponse<byte[]> response = client.send(HttpRequest.newBuilder(file).timeout(TIMEOUT).build(), HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() != 200) {
                throw new IllegalStateException("The server answered " + response.statusCode() + " for " + file);
            }
            return response.body();
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Not a file name: " + name, e);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while reading " + name, e);
        }
    }
}
