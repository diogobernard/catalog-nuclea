package com.nuclea.catalog.e2e;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public final class ApiClient {
    private static final String JSON = "application/json";
    private static final String MERGE_PATCH = "application/merge-patch+json";
    private static final String CONTENT_TYPE = "Content-Type";

    private final HttpClient http = HttpClient.newHttpClient();
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final String baseUrl;

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public ApiResponse get(String path) {
        return send(request(path).GET());
    }

    public ApiResponse post(String path, String json) {
        return send(request(path).header(CONTENT_TYPE, JSON).POST(BodyPublishers.ofString(json)));
    }

    public ApiResponse patch(String path, String json) {
        BodyPublisher body = BodyPublishers.ofString(json);
        return send(request(path).header(CONTENT_TYPE, MERGE_PATCH).method("PATCH", body));
    }

    public ApiResponse delete(String path) {
        return send(request(path).DELETE());
    }

    public JsonNode parse(String json) {
        return mapper.readTree(json);
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(baseUrl + path));
    }

    private ApiResponse send(HttpRequest.Builder request) {
        try {
            HttpResponse<String> response = http.send(request.build(), BodyHandlers.ofString());
            return toApiResponse(response);
        } catch (IOException failure) {
            throw new IllegalStateException("Falha na chamada HTTP de teste", failure);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Chamada HTTP de teste interrompida", interrupted);
        }
    }

    private ApiResponse toApiResponse(HttpResponse<String> response) {
        String location = response.headers().firstValue("Location").orElse(null);
        String contentType = response.headers().firstValue(CONTENT_TYPE).orElse("");
        JsonNode body = response.body().isBlank() ? mapper.createObjectNode() : mapper.readTree(response.body());
        return new ApiResponse(response.statusCode(), location, contentType, body);
    }
}
