package com.alberto.codexmundi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUniverseRequest(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 2000) String description
) {
}