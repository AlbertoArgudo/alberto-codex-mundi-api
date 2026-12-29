package com.alberto.codexmundi.controller;

import com.alberto.codexmundi.domain.UniverseRole;
import com.alberto.codexmundi.dto.CreateTagRequest;
import com.alberto.codexmundi.dto.TagResponse;
import com.alberto.codexmundi.service.TagService;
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
@RequestMapping("/api/v1/universes/{universeId}/tags")
public class TagController {

    private final TagService tagService;
    private final UniverseMemberService memberService;

    public TagController(TagService tagService, UniverseMemberService memberService) {
        this.tagService = tagService;
        this.memberService = memberService;
    }

    @PostMapping
    public ResponseEntity<TagResponse> create(
            @PathVariable UUID universeId,
            @Valid @RequestBody CreateTagRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        memberService.requireRole(universeId, UUID.fromString(jwt.getSubject()), UniverseRole.EDITOR);
        TagResponse created = tagService.create(universeId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public List<TagResponse> findAll(
            @PathVariable UUID universeId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        memberService.requireRole(universeId, UUID.fromString(jwt.getSubject()), UniverseRole.READER);
        return tagService.findAll(universeId);
    }

    @DeleteMapping("/{tagId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable UUID universeId,
            @PathVariable UUID tagId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        memberService.requireRole(universeId, UUID.fromString(jwt.getSubject()), UniverseRole.EDITOR);
        tagService.delete(universeId, tagId);
    }
}
