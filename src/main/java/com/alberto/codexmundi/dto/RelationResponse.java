package com.alberto.codexmundi.dto;

import com.alberto.codexmundi.domain.RelationType;

import java.time.Instant;
import java.util.UUID;

public record RelationResponse(
        UUID id,
        UUID sourceEntryId,
        UUID targetEntryId,
        RelationType relationType,
        String description,
        Instant createdAt
) {
}

