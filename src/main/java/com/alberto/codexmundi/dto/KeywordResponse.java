package com.alberto.codexmundi.dto;

import java.time.Instant;
import java.util.UUID;

public record KeywordResponse(
        UUID id,
        UUID entryId,
        String value,
        String normalizedValue,
        Instant createdAt
) {
}
