package com.alberto.codexmundi.controller;

import com.alberto.codexmundi.domain.UniverseRole;
import com.alberto.codexmundi.dto.CreateUniverseRequest;
import com.alberto.codexmundi.dto.UniverseResponse;
import com.alberto.codexmundi.dto.UpdateUniverseRequest;
import com.alberto.codexmundi.service.UniverseMemberService;
import com.alberto.codexmundi.service.UniverseService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/universes")
public class UniverseController {

    private final UniverseService service;
    private final UniverseMemberService memberService;

    public UniverseController(UniverseService service, UniverseMemberService memberService) {
        this.service = service;
        this.memberService = memberService;
    }

    @PostMapping
    public ResponseEntity<UniverseResponse> create(
            @Valid @RequestBody CreateUniverseRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UniverseResponse created = service.create(request, UUID.fromString(jwt.getSubject()));
        return ResponseEntity
                .created(URI.create("/api/v1/universes/" + created.id()))
                .body(created);
    }

    @GetMapping
    public List<UniverseResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public UniverseResponse findById(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        memberService.requireRole(id, UUID.fromString(jwt.getSubject()), UniverseRole.READER);
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public UniverseResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUniverseRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        memberService.requireRole(id, UUID.fromString(jwt.getSubject()), UniverseRole.OWNER);
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        memberService.requireRole(id, UUID.fromString(jwt.getSubject()), UniverseRole.OWNER);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
