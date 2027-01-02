
package com.fogsense.gateway.security;

import org.springframework.stereotype.Component;

import java.net.URI;

@Component
public class EndpointValidator {

    public boolean isValid(
            String deviceId,
            String endpoint) {

        if (endpoint == null ||
            endpoint.isBlank()) {

            return false;
        }

        try {
            URI uri = URI.create(endpoint);
            String path = uri.getPath();
            return "http".equals(uri.getScheme())
                && deviceId.equals(uri.getHost())
                && uri.getPort() == 8080
                && uri.getUserInfo() == null
                && uri.getQuery() == null
                && uri.getFragment() == null
                && (path == null ||
                    path.isEmpty() ||
                    path.equals("/"));

        } catch (IllegalArgumentException exception) {

            return false;
        }
    }
}
