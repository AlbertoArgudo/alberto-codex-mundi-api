package com.alberto.codexmundi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateKeywordRequest(
        @NotBlank
        @Size(max = 80)
        String value
) {
}
