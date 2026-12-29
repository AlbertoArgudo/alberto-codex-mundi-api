package com.alberto.codexmundi.dto;

import java.time.Instant;
import java.util.List;

public record UniverseExportResponse(
        String schemaVersion,
        Instant exportedAt,
        UniverseResponse universe,
        List<EntryResponse> entries,
        List<TagResponse> tags
) {
}
