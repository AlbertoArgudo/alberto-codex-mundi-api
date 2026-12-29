package com.alberto.codexmundi.controller;

import com.alberto.codexmundi.domain.UniverseRole;
import com.alberto.codexmundi.dto.UniverseExportResponse;
import com.alberto.codexmundi.service.UniverseExportService;
import com.alberto.codexmundi.service.UniverseMemberService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/universes/{universeId}/export")
public class UniverseExportController {

    private final UniverseExportService exportService;
    private final UniverseMemberService memberService;

    public UniverseExportController(
            UniverseExportService exportService,
            UniverseMemberService memberService
    ) {
        this.exportService = exportService;
        this.memberService = memberService;
    }

    @GetMapping
    public UniverseExportResponse exportUniverse(
            @PathVariable UUID universeId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        memberService.requireRole(universeId, UUID.fromString(jwt.getSubject()), UniverseRole.READER);
        return exportService.exportUniverse(universeId);
    }
}
