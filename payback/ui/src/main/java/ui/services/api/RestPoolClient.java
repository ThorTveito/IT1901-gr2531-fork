package ui.services.api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;

import core.Pool;

/**
 * REST client for managing pools via HTTP API.
 *
 * <p>Provides methods to create pools by sending requests to the backend server.
 */
public class RestPoolClient implements PoolClient {

    private final String baseUrl;
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Constructs a new RestPoolClient with the given base URL.
     *
     * @param baseUrl the base URL of the backend server
     */
    public RestPoolClient(String baseUrl) { // <-- constructor NavigationService expects
        this.baseUrl = baseUrl.endsWith("/api/pools") ? baseUrl : baseUrl + "/api/pools";
    }

    /**
     * Creates a new pool on the server with the given name and participants.
     *
     * @param name the name of the pool
     * @param participants the list of participant names
     * @throws IOException if the request fails or the server returns an error
     * @throws InterruptedException if the request is interrupted
     */
    @Override
    public void createPool(String name, List<String> participants) 
            throws IOException, InterruptedException {
        CreatePoolRequest body = new CreatePoolRequest(name, participants);
        String json = mapper.writeValueAsString(body);

        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(baseUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build();

        HttpResponse<String> resp = HttpClient.newHttpClient()
                                              .send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 201) {
            throw new IOException("Failed to create pool via server: " + resp.body());
        }
    }

    @Override
    public List<Pool> getPools() throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl)) // baseUrl already ends with /api/pools
                .GET()
                .build();

        HttpResponse<String> resp = HttpClient.newHttpClient()
                .send(req, HttpResponse.BodyHandlers.ofString());

        if (resp.statusCode() / 100 != 2) {
            throw new IOException("GET /api/pools failed: HTTP " 
                    + resp.statusCode() + " - " + resp.body());
        }

        return mapper.readValue(
                resp.body(),
                new com.fasterxml.jackson.core.type.TypeReference<List<core.Pool>>() {}
        );
    }

    @Override
    public void updatePool(core.Pool pool) throws IOException, InterruptedException {
        String json = mapper.writeValueAsString(pool);
        var req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/" + pool.getId()))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
        var resp = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() / 100 != 2) {
            throw new IOException("Failed pool update: HTTP "
                + resp.statusCode() + " - " + resp.body());
        }
    }
    
    /**
     * Request body for creating a pool.
     */
    public static class CreatePoolRequest {
        private String name;
        private List<String> participants;

    /**
     * Constructs a new CreatePoolRequest.
     *
     * @param name the pool name
     * @param participants the list of participant names
     */
    public CreatePoolRequest(String name, List<String> participants) {
            this.name = name;
            this.participants = new ArrayList<>(participants);
        }

    /**
     * Returns the pool name.
     *
     * @return the name
     */
    public String getName() {
            return name;
        }

    /**
     * Returns an unmodifiable list of participants.
     *
     * @return the participants
     */
    public List<String> getParticipants() {
            return Collections.unmodifiableList(participants);
        }
    }
}
