
package com.fogsense.registry.client;

import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.time.Duration;
import java.io.IOException;
import java.util.Map;

@Component
public class DeviceVerificationClient {

    private final JsonMapper jsonMapper;

    private final HttpClient httpClient =
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();


    public DeviceVerificationClient(
            JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }


    @SuppressWarnings("unchecked")
    public Map<String, Object> verify(
            String deviceId,
            String endpoint,
            String token) {

        URI uri = URI.create(endpoint);

        String path = uri.getPath();

        if (!deviceId.matches("[A-Za-z0-9-]{1,63}")

                || !"http".equals(uri.getScheme())
                || !deviceId.equals(uri.getHost())
                || uri.getPort() != 8080
                || uri.getUserInfo() != null
                || uri.getQuery() != null
                || uri.getFragment() != null
                || !(path == null
                    || path.isEmpty()
                    || path.equals("/"))) {

            throw new IllegalArgumentException(
                "Invalid device endpoint"
            );
        }

        HttpRequest request =
            HttpRequest.newBuilder()

                .uri(URI.create(
                    "http://" + deviceId + ":8080/info"
                ))
                .timeout(Duration.ofSeconds(5))
                .header("X-Device-Token", token)
                .GET()
                .build();

        try {

            HttpResponse<String> response =
                httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
                );

            if (response.statusCode() == 401
                    || response.statusCode() == 403) {

                throw new IllegalArgumentException(
                    "Incorrect device token"
                );
            }

            if (response.statusCode() != 200) {

                throw new IllegalStateException(
                    "Device verification failed"
                );
            }

            Map<String, Object> info =
                jsonMapper.readValue(
                    response.body(),
                    Map.class
                );

            if (info == null ||
                    !deviceId.equals(info.get("deviceId"))) {

                throw new IllegalArgumentException(
                    "Device identity mismatch"
                );
            }

            return info;

        } catch (IOException exception) {

            throw new IllegalStateException(
                "Device is unreachable",
                exception
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                "Device verification interrupted",
                exception
            );
        }
    }
}
