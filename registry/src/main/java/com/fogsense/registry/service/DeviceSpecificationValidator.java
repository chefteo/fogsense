
package com.fogsense.registry.service;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

@Component
public class DeviceSpecificationValidator {

    public void validate(Map<String, Object> info) {

        if (info == null) {
            throw new IllegalArgumentException(
                "Missing device specification"
            );
        }

        if (!(info.get("type") instanceof String type)
                || type.isBlank()) {
            throw new IllegalArgumentException(
                "Invalid device type"
            );
        }

        Object version = info.get("version");

        if (!(version instanceof Integer v) || v < 1) {
            throw new IllegalArgumentException(
                "Invalid device version"
            );
        }

        validateTelemetry(info.get("telemetry"));
        validateState(info.get("state"));
        validateCommands(info.get("commands"));
    }


    private void validateTelemetry(Object telemetry) {

        if (!(telemetry instanceof List<?> metrics)) {

            throw new IllegalArgumentException(
                "Invalid telemetry specification"
            );
        }

        Set<String> names = new HashSet<>(); // FIXME: it detects duplicates in O(n) complexity, but it could be improved to O(n log n) by sorting the list first

        for (Object entry : metrics) { // Validate each metric entry
            if (!(entry instanceof Map<?, ?> metric)) {
                throw new IllegalArgumentException(
                    "Invalid telemetry metric"
                );
            }

            validateName(metric.get("name"), names);
            validateRange(
                metric.get("min"),
                metric.get("max")
            );

            if (!(metric.get("intervalSec")
                    instanceof Number interval)
                || !Double.isFinite(interval.doubleValue())
                || interval.doubleValue() <= 0) {

                throw new IllegalArgumentException(
                    "Invalid telemetry interval"
                );
            }
        }
    }


    private void validateState(Object state) {

        if (!(state instanceof List<?> variables)) {

            throw new IllegalArgumentException(
                "Invalid state specification"
            );
        }

        Set<String> names = new HashSet<>();

        for (Object entry : variables) {
            if (!(entry instanceof Map<?, ?> variable)) {
                throw new IllegalArgumentException(
                    "Invalid state variable"
                );
            }

            validateName(variable.get("name"), names);
            validateValueType(variable);
            validateValue(
                variable,
                variable.get("initial")
            );
        }
    }


    private void validateCommands(Object commands) {

        if (!(commands instanceof List<?> commandList)) {
            throw new IllegalArgumentException(
                "Invalid command specification"
            );
        }

        Set<String> names = new HashSet<>();
        for (Object entry : commandList) {
            if (!(entry instanceof Map<?, ?> command)) {
                throw new IllegalArgumentException(
                    "Invalid command"
                );
            }

            validateName(command.get("name"), names);

            if (!(command.get("userControllable")
                    instanceof Boolean)) {
                throw new IllegalArgumentException(
                    "Invalid userControllable value"
                );
            }

            if (!(command.get("params")
                    instanceof Map<?, ?> params)) {
                throw new IllegalArgumentException(
                    "Invalid command parameters"
                );
            }

            Set<String> parameterNames = new HashSet<>();

            for (Map.Entry<?, ?> parameter :
                    params.entrySet()) {
                validateName(
                    parameter.getKey(),
                    parameterNames
                );

                if (!(parameter.getValue()
                        instanceof Map<?, ?> definition)) {
                    throw new IllegalArgumentException(
                        "Invalid parameter definition"
                    );
                }

                validateValueType(definition);
            }
        }
    }


    private void validateName(Object value,Set<String> names) {

        if (!(value instanceof String name)
                || name.isBlank()
                || !names.add(name)) {
            throw new IllegalArgumentException(
                "Missing or duplicate name"
            );
        }
    }


    private void validateRange(Object min,Object max) {

        if (!(min instanceof Number lower)
                || !(max instanceof Number upper)
                || !Double.isFinite(lower.doubleValue())
                || !Double.isFinite(upper.doubleValue())
                || lower.doubleValue()
                    > upper.doubleValue()) {

            throw new IllegalArgumentException(
                "Invalid numeric range"
            );
        }
    }


    private void validateValueType(Map<?, ?> definition) {

        Object type = definition.get("type");

        if ("number".equals(type)) {
            validateRange(
                definition.get("min"),
                definition.get("max")
            );

        } else if ("enum".equals(type)) {

            if (!(definition.get("values")
                    instanceof List<?> values)

                    || values.isEmpty()

                    || values.stream().anyMatch(
                        value -> !(value instanceof String)
                    )

                    || new HashSet<>(values).size()
                        != values.size()) {

                throw new IllegalArgumentException(
                    "Invalid enum values"
                );
            }

        } else if (!"boolean".equals(type)) {

            throw new IllegalArgumentException(
                "Unsupported value type"
            );
        }
    }


    private void validateValue( Map<?, ?> definition,Object value) {

        Object type = definition.get("type");

        boolean valid = false;

        if ("boolean".equals(type)) {

            valid = value instanceof Boolean;

        } else if ("enum".equals(type)) {

            valid = ((List<?>) definition.get("values"))
                .contains(value);

        } else if ("number".equals(type)
                && value instanceof Number number) {
            double v = number.doubleValue();
            double min = ((Number)
                definition.get("min")).doubleValue();
            double max = ((Number)
                definition.get("max")).doubleValue();
            valid = Double.isFinite(v)
                && v >= min
                && v <= max;
        }

        if (!valid) {
            throw new IllegalArgumentException(
                "Invalid initial state value"
            );
        }
    }
}
