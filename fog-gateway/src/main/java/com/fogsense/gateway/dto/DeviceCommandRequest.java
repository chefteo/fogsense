package com.fogsense.gateway.dto;

import java.util.Map;

public record DeviceCommandRequest(
    String commandId,
    String name,
    Map<String,Object> params
) {}
