package ui.services.api;

import com.fasterxml.jackson.databind.ObjectMapper;

import core.User;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RestPoolClient implements PoolClient {

    private final String baseUrl;
    private static final ObjectMapper mapper = new ObjectMapper();

    public RestPoolClient(String baseUrl) { // <-- constructor NavigationService expects
        this.baseUrl = baseUrl.endsWith("/api/pools") ? baseUrl : baseUrl + "/api/pools";
    }

    @Override
    public void createPool(String name, List<String> participants) throws IOException, InterruptedException {
        CreatePoolRequest body = new CreatePoolRequest(name, participants);
        String json = mapper.writeValueAsString(body);

        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(baseUrl)).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build();

        HttpResponse<String> resp = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 201) {
            throw new IOException("Failed to create pool via server: " + resp.body());
        }
    }

    public static class CreatePoolRequest {
        private String name;
        private List<String> participants;

        public CreatePoolRequest(String name, List<String> participants) {
            this.name = name;
            this.participants = new ArrayList<>(participants);
        }

        public String getName() {
            return name;
        }

        public List<String> getParticipants() {
            return Collections.unmodifiableList(participants);
        }
    }
}
