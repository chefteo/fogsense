package com.fogsense.registry.dto;

import java.time.Instant;
import java.util.Map;

public record CommandResultMessage(

    String commandId,

    String deviceId,

    String status,

    String reason,

    String message,

    Map<String, Object> state,

    Boolean changed,

    Boolean duplicate,

    Integer httpStatus,

    Instant ts

) {}
