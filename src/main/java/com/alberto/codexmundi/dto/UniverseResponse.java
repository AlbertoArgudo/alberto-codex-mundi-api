package com.alberto.codexmundi.dto;

import java.time.Instant;
import java.util.UUID;

public record UniverseResponse(
        UUID id,
        String name,
        String description,
        Instant createdAt
) {
}
