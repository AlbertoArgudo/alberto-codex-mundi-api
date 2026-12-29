package com.alberto.codexmundi.controller;

import com.alberto.codexmundi.domain.UniverseRole;
import com.alberto.codexmundi.dto.CreateRelationRequest;
import com.alberto.codexmundi.dto.RelationResponse;
import com.alberto.codexmundi.service.EntryRelationService;
import com.alberto.codexmundi.service.UniverseMemberService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/universes/{universeId}/entries/{sourceEntryId}/relations")
public class EntryRelationController {

    private final EntryRelationService relationService;
    private final UniverseMemberService memberService;

    public EntryRelationController(
            EntryRelationService relationService,
            UniverseMemberService memberService
    ) {
        this.relationService = relationService;
        this.memberService = memberService;
    }

    @PostMapping
    public ResponseEntity<RelationResponse> create(
            @PathVariable UUID universeId,
            @PathVariable UUID sourceEntryId,
            @Valid @RequestBody CreateRelationRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        memberService.requireRole(universeId, UUID.fromString(jwt.getSubject()), UniverseRole.EDITOR);
        RelationResponse response = relationService.create(
                universeId,
                sourceEntryId,
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<RelationResponse>> findAll(
            @PathVariable UUID universeId,
            @PathVariable UUID sourceEntryId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        memberService.requireRole(universeId, UUID.fromString(jwt.getSubject()), UniverseRole.READER);
        List<RelationResponse> relations =
                relationService.findAllForEntry(universeId, sourceEntryId);

        return ResponseEntity.ok(relations);
    }
}
