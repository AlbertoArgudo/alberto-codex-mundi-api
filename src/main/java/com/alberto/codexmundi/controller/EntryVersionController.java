package com.alberto.codexmundi.controller;

import com.alberto.codexmundi.domain.UniverseRole;
import com.alberto.codexmundi.dto.EntryVersionResponse;
import com.alberto.codexmundi.service.EntryVersionService;
import com.alberto.codexmundi.service.UniverseMemberService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/universes/{universeId}/entries/{entryId}/versions")
public class EntryVersionController {

    private final EntryVersionService entryVersionService;
    private final UniverseMemberService memberService;

    public EntryVersionController(
            EntryVersionService entryVersionService,
            UniverseMemberService memberService
    ) {
        this.entryVersionService = entryVersionService;
        this.memberService = memberService;
    }

    @GetMapping
    public List<EntryVersionResponse> findAll(
            @PathVariable UUID universeId,
            @PathVariable UUID entryId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        memberService.requireRole(universeId, UUID.fromString(jwt.getSubject()), UniverseRole.READER);
        return entryVersionService.findAllForEntry(universeId, entryId);
    }

    @GetMapping("/{versionNumber}")
    public EntryVersionResponse findByVersionNumber(
            @PathVariable UUID universeId,
            @PathVariable UUID entryId,
            @PathVariable int versionNumber,
            @AuthenticationPrincipal Jwt jwt
    ) {
        memberService.requireRole(universeId, UUID.fromString(jwt.getSubject()), UniverseRole.READER);
        return entryVersionService.findVersion(universeId, entryId, versionNumber);
    }

    @PostMapping("/{versionNumber}/restore")
    public EntryVersionResponse restore(
            @PathVariable UUID universeId,
            @PathVariable UUID entryId,
            @PathVariable int versionNumber,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        memberService.requireRole(universeId, userId, UniverseRole.EDITOR);
        return entryVersionService.restoreVersion(universeId, entryId, versionNumber, userId);
    }
}
