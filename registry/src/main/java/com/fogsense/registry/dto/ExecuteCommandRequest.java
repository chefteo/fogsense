package com.fogsense.registry.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record ExecuteCommandRequest(

    @NotBlank
    @Size(max = 100)
    String name,

    Map<String, Object> params

) {}
