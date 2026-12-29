package com.alberto.codexmundi.service;

import com.alberto.codexmundi.domain.Entry;
import com.alberto.codexmundi.domain.Universe;
import com.alberto.codexmundi.dto.CreateEntryRequest;
import com.alberto.codexmundi.dto.EntryResponse;
import com.alberto.codexmundi.dto.UpdateEntryRequest;
import com.alberto.codexmundi.repository.EntryRepository;
import com.alberto.codexmundi.repository.UniverseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class EntryService {

    private final EntryRepository entryRepository;
    private final UniverseRepository universeRepository;
    private final EntryVersionService entryVersionService;

    public EntryService(
            EntryRepository entryRepository,
            UniverseRepository universeRepository,
            EntryVersionService entryVersionService
    ) {
        this.entryRepository = entryRepository;
        this.universeRepository = universeRepository;
        this.entryVersionService = entryVersionService;
    }

    @Transactional
    public EntryResponse create(UUID universeId, CreateEntryRequest request) {
        return create(universeId, request, null);
    }

    @Transactional
    public EntryResponse create(UUID universeId, CreateEntryRequest request, UUID authorUserId) {
        Universe universe = universeRepository.findById(universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Universe not found"
                ));

        Entry entry = new Entry(
                universe,
                request.title().trim(),
                request.content(),
                request.type()
        );

        Entry savedEntry = entryRepository.save(entry);

        entryVersionService.createInitialVersion(
                savedEntry,
                "Entry created",
                authorUserId
        );

        return toResponse(savedEntry);
    }

    @Transactional(readOnly = true)
    public List<EntryResponse> findAll(UUID universeId) {
        if (!universeRepository.existsById(universeId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Universe not found"
            );
        }

        return entryRepository.findAllByUniverse_Id(universeId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EntryResponse findById(UUID universeId, UUID entryId) {
        Entry entry = entryRepository.findByIdAndUniverse_Id(entryId, universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entry not found"
                ));

        return toResponse(entry);
    }

    @Transactional
    public EntryResponse update(
            UUID universeId,
            UUID entryId,
            UpdateEntryRequest request
    ) {
        return update(universeId, entryId, request, null);
    }

    @Transactional
    public EntryResponse update(
            UUID universeId,
            UUID entryId,
            UpdateEntryRequest request,
            UUID authorUserId
    ) {
        Entry entry = entryRepository.findByIdAndUniverse_Id(entryId, universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entry not found"
                ));

        entryVersionService.ensureInitialVersion(
                entry,
                "Initial version",
                authorUserId
        );

        entry.update(
                request.title().trim(),
                request.content(),
                request.type()
        );

        Entry updatedEntry = entryRepository.save(entry);

        entryVersionService.saveVersionIfChanged(
                updatedEntry,
                "Entry updated",
                authorUserId
        );

        return toResponse(updatedEntry);
    }

    @Transactional
    public void delete(UUID universeId, UUID entryId) {
        Entry entry = entryRepository.findByIdAndUniverse_Id(entryId, universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entry not found"
                ));

        entryRepository.delete(entry);
    }

    private EntryResponse toResponse(Entry entry) {
        return new EntryResponse(
                entry.getId(),
                entry.getUniverse().getId(),
                entry.getTitle(),
                entry.getContent(),
                entry.getType(),
                entry.getCreatedAt(),
                entry.getUpdatedAt()
        );
    }
}
