package com.alberto.codexmundi.dto;

import java.time.Instant;
import java.util.UUID;

public record TagResponse(
        UUID id,
        UUID universeId,
        String name,
        Instant createdAt
) {
}
