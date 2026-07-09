package com.wencheng.keeperhubstarter.core;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

@Component
public class KeeperHubClient {
    private final AppProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public KeeperHubClient(AppProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(12))
                .build();
    }

    public boolean apiKeyPresent() {
        return properties.keeperhub().apiKey() != null && !properties.keeperhub().apiKey().isBlank();
    }

    public JsonNode executeWorkflow(String apiBaseUrl, String workflowId, Map<String, Object> input) {
        ensureReady(workflowId);
        String encodedWorkflowId = URLEncoder.encode(workflowId, StandardCharsets.UTF_8);
        URI uri = URI.create(trimSlash(apiBaseUrl) + "/workflows/" + encodedWorkflowId + "/execute");
        return post(uri, Map.of("input", input == null ? Map.of() : input));
    }

    public JsonNode waitForExecution(String apiBaseUrl, String executionId, int timeoutMs) {
        ensureApiKey();
        String encodedExecutionId = URLEncoder.encode(executionId, StandardCharsets.UTF_8);
        URI uri = URI.create(trimSlash(apiBaseUrl) + "/workflows/executions/" + encodedExecutionId + "/wait?timeoutMs=" + timeoutMs);
        return get(uri);
    }

    public JsonNode executionLogs(String apiBaseUrl, String executionId) {
        ensureApiKey();
        String encodedExecutionId = URLEncoder.encode(executionId, StandardCharsets.UTF_8);
        URI uri = URI.create(trimSlash(apiBaseUrl) + "/workflows/executions/" + encodedExecutionId + "/logs");
        return get(uri);
    }

    private JsonNode get(URI uri) {
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(35))
                .header("Authorization", "Bearer " + properties.keeperhub().apiKey())
                .header("Accept", "application/json")
                .GET()
                .build();
        return send(request);
    }

    private JsonNode post(URI uri, Object body) {
        try {
            HttpRequest request = HttpRequest.newBuilder(uri)
                    .timeout(Duration.ofSeconds(35))
                    .header("Authorization", "Bearer " + properties.keeperhub().apiKey())
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();
            return send(request);
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot serialize KeeperHub request", ex);
        }
    }

    private JsonNode send(HttpRequest request) {
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode body = response.body() == null || response.body().isBlank()
                    ? objectMapper.createObjectNode()
                    : objectMapper.readTree(response.body());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new KeeperHubRemoteException(response.statusCode(), body.toPrettyString());
            }
            return body;
        } catch (IOException ex) {
            throw new IllegalStateException("KeeperHub API request failed", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("KeeperHub API request interrupted", ex);
        }
    }

    private void ensureReady(String workflowId) {
        ensureApiKey();
        if (workflowId == null || workflowId.isBlank()) {
            throw new IllegalArgumentException("workflowId is required for live execution");
        }
    }

    private void ensureApiKey() {
        if (!apiKeyPresent()) {
            throw new IllegalStateException("KEEPERHUB_API_KEY is not configured. Use dry-run or export the key before live execution.");
        }
    }

    private String trimSlash(String value) {
        String safe = value == null || value.isBlank() ? properties.keeperhub().apiBaseUrl() : value;
        return safe.endsWith("/") ? safe.substring(0, safe.length() - 1) : safe;
    }
}
