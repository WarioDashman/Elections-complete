package com.sem3_5.elections.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Shared base for all Tweede Kamer OData API services.
 *
 * Holds the HTTP client, ObjectMapper, base URL, and the two
 * low-level helper methods so each subclass only contains
 * the logic specific to its own endpoint.
 */
abstract class AbstractTweedeKamerService {

    protected static final String TK_BASE   = "https://gegevensmagazijn.tweedekamer.nl/OData/v4/2.0";
    protected static final String USER_AGENT = "Democratie/1.0 (school project)";

    protected final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    protected final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Fetches a URL, expects JSON, throws if the status is not 200.
     */
    protected JsonNode fetchJson(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("TK API returned HTTP " + response.statusCode());
        }
        return objectMapper.readTree(response.body());
    }

    /**
     * Safely reads a text field from a JSON node, returns null if missing or null.
     */
    protected String textOf(JsonNode node, String field) {
        JsonNode n = node.path(field);
        return n.isNull() || n.isMissingNode() ? null : n.asText(null);
    }
}
