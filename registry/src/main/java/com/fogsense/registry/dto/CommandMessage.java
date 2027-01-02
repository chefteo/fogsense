package com.fogsense.registry.dto;

import java.util.Map;

public record CommandMessage(

    String commandId,

    String deviceId,

    String name,

    Map<String, Object> params

) {}