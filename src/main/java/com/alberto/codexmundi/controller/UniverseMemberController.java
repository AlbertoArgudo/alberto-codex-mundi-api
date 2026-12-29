package com.alberto.codexmundi.controller;

import com.alberto.codexmundi.domain.UniverseRole;
import com.alberto.codexmundi.dto.AddMemberRequest;
import com.alberto.codexmundi.dto.UniverseMemberResponse;
import com.alberto.codexmundi.service.UniverseMemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/universes/{universeId}/members")
public class UniverseMemberController {

    private final UniverseMemberService memberService;

    public UniverseMemberController(UniverseMemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping
    public ResponseEntity<UniverseMemberResponse> addMember(
            @PathVariable UUID universeId,
            @Valid @RequestBody AddMemberRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        memberService.requireRole(universeId, userId, UniverseRole.OWNER);
        UniverseMemberResponse created = memberService.addMember(universeId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public List<UniverseMemberResponse> findAll(
            @PathVariable UUID universeId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        memberService.requireRole(universeId, userId, UniverseRole.READER);
        return memberService.findAll(universeId);
    }
}
