package com.alberto.codexmundi.controller;

import com.alberto.codexmundi.domain.UniverseRole;
import com.alberto.codexmundi.dto.CreateKeywordRequest;
import com.alberto.codexmundi.dto.KeywordResponse;
import com.alberto.codexmundi.service.KeywordService;
import com.alberto.codexmundi.service.UniverseMemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/universes/{universeId}/entries/{entryId}/keywords")
public class KeywordController {

    private final KeywordService keywordService;
    private final UniverseMemberService memberService;

    public KeywordController(KeywordService keywordService, UniverseMemberService memberService) {
        this.keywordService = keywordService;
        this.memberService = memberService;
    }

    @PostMapping
    public ResponseEntity<KeywordResponse> create(
            @PathVariable UUID universeId,
            @PathVariable UUID entryId,
            @Valid @RequestBody CreateKeywordRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        memberService.requireRole(universeId, UUID.fromString(jwt.getSubject()), UniverseRole.EDITOR);
        KeywordResponse created = keywordService.create(universeId, entryId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public List<KeywordResponse> findAll(
            @PathVariable UUID universeId,
            @PathVariable UUID entryId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        memberService.requireRole(universeId, UUID.fromString(jwt.getSubject()), UniverseRole.READER);
        return keywordService.findAll(universeId, entryId);
    }

    @DeleteMapping("/{keywordId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable UUID universeId,
            @PathVariable UUID entryId,
            @PathVariable UUID keywordId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        memberService.requireRole(universeId, UUID.fromString(jwt.getSubject()), UniverseRole.EDITOR);
        keywordService.delete(universeId, entryId, keywordId);
    }
}
