package com.alberto.codexmundi.dto;

import com.alberto.codexmundi.domain.EntryType;
import java.time.Instant;
import java.util.UUID;

public record EntryResponse(
        UUID id,
        UUID universeId,
        String title,
        String content,
        EntryType type,
        Instant createdAt,
        Instant updatedAt
) {
}
