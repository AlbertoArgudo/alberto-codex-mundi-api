package com.alberto.codexmundi.controller;

import com.alberto.codexmundi.dto.CreateUniverseRequest;
import com.alberto.codexmundi.dto.UniverseResponse;
import com.alberto.codexmundi.dto.UpdateUniverseRequest;
import com.alberto.codexmundi.service.UniverseService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/universes")
public class UniverseController {

    private final UniverseService service;

    public UniverseController(UniverseService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<UniverseResponse> create(
            @Valid @RequestBody CreateUniverseRequest request
    ) {
        UniverseResponse created = service.create(request);
        return ResponseEntity
                .created(URI.create("/api/v1/universes/" + created.id()))
                .body(created);
    }

    @GetMapping
    public List<UniverseResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public UniverseResponse findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public UniverseResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUniverseRequest request
    ) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}