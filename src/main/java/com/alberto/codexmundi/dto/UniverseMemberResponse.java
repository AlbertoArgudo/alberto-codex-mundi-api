package com.alberto.codexmundi.dto;

import com.alberto.codexmundi.domain.UniverseRole;

import java.time.Instant;
import java.util.UUID;

public record UniverseMemberResponse(
        UUID id,
        UUID universeId,
        UUID userId,
        String email,
        String displayName,
        UniverseRole role,
        Instant createdAt
) {
}
