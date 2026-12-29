package com.alberto.codexmundi.dto;

import com.alberto.codexmundi.domain.EntryType;

import java.time.Instant;
import java.util.UUID;

public record EntryVersionResponse(
        UUID id,
        UUID entryId,
        Integer versionNumber,
        String title,
        String content,
        EntryType type,
        Instant createdAt,
        String changeNote,
        UUID createdById
) {
}
