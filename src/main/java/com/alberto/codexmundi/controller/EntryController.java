package com.alberto.codexmundi.controller;

import com.alberto.codexmundi.dto.CreateEntryRequest;
import com.alberto.codexmundi.dto.EntryResponse;
import com.alberto.codexmundi.dto.UpdateEntryRequest;
import com.alberto.codexmundi.service.EntryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/universes/{universeId}/entries")
public class EntryController {

    private final EntryService entryService;

    public EntryController(EntryService entryService) {
        this.entryService = entryService;
    }

    @PostMapping
    public ResponseEntity<EntryResponse> create(
            @PathVariable UUID universeId,
            @Valid @RequestBody CreateEntryRequest request) {
        EntryResponse created = entryService.create(universeId, request);
        URI location = URI.create("/api/v1/universes/" + universeId
                + "/entries/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public List<EntryResponse> findAll(@PathVariable UUID universeId) {
        return entryService.findAll(universeId);
    }

    @GetMapping("/{entryId}")
    public EntryResponse findById(@PathVariable UUID universeId,
                                  @PathVariable UUID entryId) {
        return entryService.findById(universeId, entryId);
    }

    @PutMapping("/{entryId}")
    public EntryResponse update(
            @PathVariable UUID universeId,
            @PathVariable UUID entryId,
            @Valid @RequestBody UpdateEntryRequest request) {
        return entryService.update(universeId, entryId, request);
    }

    @DeleteMapping("/{entryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID universeId,
                       @PathVariable UUID entryId) {
        entryService.delete(universeId, entryId);
    }
}