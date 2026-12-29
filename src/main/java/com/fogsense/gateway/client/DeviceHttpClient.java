package com.fogsense.gateway.client;

import com.fogsense.gateway.dto.DeviceCommandRequest;

import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.time.Duration;

import java.io.IOException;

@Component
public class DeviceHttpClient {
    private final HttpClient httpClient;
    private final JsonMapper jsonMapper;

        public DeviceHttpClient(JsonMapper jsonMapper) {

        this.jsonMapper = jsonMapper;

        this.httpClient = HttpClient.newBuilder()

            .connectTimeout(Duration.ofSeconds(3))

            .followRedirects(
                HttpClient.Redirect.NEVER
            )

            .build();
    }

    public HttpResponse<String> sendCommand(
        String endpoint,
        String token,
        DeviceCommandRequest command)

        throws IOException,InterruptedException{
            String baseUrl = endpoint.endsWith("/") ? endpoint.substring(0,endpoint.length() -1) : endpoint;

            URI uri = URI.create(baseUrl + "/commands");

            String body = jsonMapper.writeValueAsString(command);

            HttpRequest request = HttpRequest.newBuilder().uri(uri).timeout(Duration.ofSeconds(5)).header("Content-Type", "application/json").header("X-Device-Token" , token).POST(HttpRequest.BodyPublishers.ofString(body)).build();
            return httpClient.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );
    }
}


