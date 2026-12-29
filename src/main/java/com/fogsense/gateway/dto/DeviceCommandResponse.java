package com.fogsense.gateway.dto;

import java.util.Map;

public record DeviceCommandResponse(
    String commandId,
    String status,
    String reason,
    String message,
    Map<String,Object> state,
    Boolean changed,
    Boolean duplicate
) {}
