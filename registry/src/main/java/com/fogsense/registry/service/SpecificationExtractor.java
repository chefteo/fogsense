package com.fogsense.registry.service;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.LinkedHashMap;

@Component
public class SpecificationExtractor {

    public Map<String, Object> extract(
            Map<String, Object> info) {

        Map<String, Object> specification =
            new LinkedHashMap<>();

        specification.put("type", info.get("type"));
        specification.put("version", info.get("version"));
        specification.put(
            "telemetry",
            info.get("telemetry")
        );

        specification.put("state", info.get("state"));
        specification.put(
            "commands",
            info.get("commands")
        );

        return specification;
    }
}

