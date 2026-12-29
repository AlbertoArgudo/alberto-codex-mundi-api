package com.alberto.codexmundi.dto;

import com.alberto.codexmundi.domain.RelationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateRelationRequest(
        @NotNull UUID targetEntryId,
        @NotNull RelationType relationType,
        @Size(max = 500) String description
) {
}
