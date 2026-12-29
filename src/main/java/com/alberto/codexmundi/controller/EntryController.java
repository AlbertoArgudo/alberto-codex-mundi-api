package com.alberto.codexmundi.controller;

import com.alberto.codexmundi.domain.UniverseRole;
import com.alberto.codexmundi.dto.CreateEntryRequest;
import com.alberto.codexmundi.dto.EntryResponse;
import com.alberto.codexmundi.dto.UpdateEntryRequest;
import com.alberto.codexmundi.service.EntryService;
import com.alberto.codexmundi.service.UniverseMemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/universes/{universeId}/entries")
public class EntryController {

    private final EntryService entryService;
    private final UniverseMemberService memberService;

    public EntryController(EntryService entryService, UniverseMemberService memberService) {
        this.entryService = entryService;
        this.memberService = memberService;
    }

    @PostMapping
    public ResponseEntity<EntryResponse> create(
            @PathVariable UUID universeId,
            @Valid @RequestBody CreateEntryRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        memberService.requireRole(universeId, userId, UniverseRole.EDITOR);
        EntryResponse created = entryService.create(universeId, request, userId);
        URI location = URI.create("/api/v1/universes/" + universeId
                + "/entries/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public List<EntryResponse> findAll(
            @PathVariable UUID universeId,
            @AuthenticationPrincipal Jwt jwt) {
        memberService.requireRole(universeId, UUID.fromString(jwt.getSubject()), UniverseRole.READER);
        return entryService.findAll(universeId);
    }

    @GetMapping("/{entryId}")
    public EntryResponse findById(
            @PathVariable UUID universeId,
            @PathVariable UUID entryId,
            @AuthenticationPrincipal Jwt jwt) {
        memberService.requireRole(universeId, UUID.fromString(jwt.getSubject()), UniverseRole.READER);
        return entryService.findById(universeId, entryId);
    }

    @PutMapping("/{entryId}")
    public EntryResponse update(
            @PathVariable UUID universeId,
            @PathVariable UUID entryId,
            @Valid @RequestBody UpdateEntryRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        memberService.requireRole(universeId, userId, UniverseRole.EDITOR);
        return entryService.update(universeId, entryId, request, userId);
    }

    @DeleteMapping("/{entryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable UUID universeId,
            @PathVariable UUID entryId,
            @AuthenticationPrincipal Jwt jwt) {
        memberService.requireRole(universeId, UUID.fromString(jwt.getSubject()), UniverseRole.EDITOR);
        entryService.delete(universeId, entryId);
    }
}
