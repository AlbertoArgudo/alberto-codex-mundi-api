package com.alberto.codexmundi.dto;

import com.alberto.codexmundi.domain.EntryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateEntryRequest(
        @NotBlank @Size(max = 160) String title,
        @Size(max = 20000) String content,
        @NotNull EntryType type
) {
}
