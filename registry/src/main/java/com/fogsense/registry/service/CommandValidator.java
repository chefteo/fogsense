
package com.fogsense.registry.service;

import org.springframework.stereotype.Component;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Component
public class CommandValidator {


    public void validate(
            Map<String, Object> specification,
            String commandName,
            Map<String, Object> params,
            String role) {

        if (!"ADMIN".equals(role) &&
            !"DEVELOPER".equals(role) &&
            !"USER".equals(role)) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Invalid user role"
            );
        }

        Object commands = specification.get("commands");

        if (!(commands instanceof List<?> definitions)) {

            throw invalid("Missing command definitions");
        }

        Map<?, ?> command = null;

        for (Object entry : definitions) {

            if (entry instanceof Map<?, ?> definition &&

                commandName.equals(definition.get("name"))) {

                command = definition;

                break;
            }
        }

        if (command == null) {

            throw invalid("Unknown command");
        }

        if ("USER".equals(role) &&

            !Boolean.TRUE.equals(
                command.get("userControllable")
            )) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Command is not user controllable"
            );
        }

        if (!(command.get("params")
                instanceof Map<?, ?> expectedParams)) {

            throw invalid("Invalid command specification");
        }

        if (!params.keySet().equals(
                expectedParams.keySet())) {

            throw invalid(
                "Missing or unexpected parameters"
            );
        }

        for (Map.Entry<?, ?> entry :
                expectedParams.entrySet()) {

            if (!(entry.getValue()
                    instanceof Map<?, ?> definition)) {

                throw invalid(
                    "Invalid parameter specification"
                );
            }

            Object value = params.get(entry.getKey());

            if (!isValidValue(definition, value)) {

                throw invalid(
                    "Invalid parameter: " +
                    entry.getKey()
                );
            }
        }
    }


    private boolean isValidValue(
            Map<?, ?> definition,
            Object value) {

        Object type = definition.get("type");

        if ("boolean".equals(type)) {

            return value instanceof Boolean;
        }

        if ("enum".equals(type)) {

            return value instanceof String &&

                definition.get("values")
                    instanceof List<?> values &&

                values.contains(value);
        }

        if ("number".equals(type)) {

            if (!(value instanceof Number number) ||

                !(definition.get("min")
                    instanceof Number min) ||

                !(definition.get("max")
                    instanceof Number max)) {

                return false;
            }

            double v = number.doubleValue();

            return Double.isFinite(v) &&

                v >= min.doubleValue() &&

                v <= max.doubleValue();
        }

        return false;
    }


    private ResponseStatusException invalid(
            String message) {

        return new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            message
        );
    }
}

