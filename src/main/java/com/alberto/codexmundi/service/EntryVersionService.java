package com.alberto.codexmundi.service;

import com.alberto.codexmundi.domain.Entry;
import com.alberto.codexmundi.domain.EntryVersion;
import com.alberto.codexmundi.dto.EntryVersionResponse;
import com.alberto.codexmundi.repository.EntryRepository;
import com.alberto.codexmundi.repository.EntryVersionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class EntryVersionService {

    private final EntryVersionRepository entryVersionRepository;
    private final EntryRepository entryRepository;

    public EntryVersionService(
            EntryVersionRepository entryVersionRepository,
            EntryRepository entryRepository
    ) {
        this.entryVersionRepository = entryVersionRepository;
        this.entryRepository = entryRepository;
    }

    @Transactional(readOnly = true)
    public List<EntryVersionResponse> findAllForEntry(UUID universeId, UUID entryId) {
        entryRepository.findByIdAndUniverse_Id(entryId, universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entry not found"
                ));

        return entryVersionRepository.findAllByEntry_IdOrderByVersionNumberAsc(entryId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EntryVersionResponse findVersion(UUID universeId, UUID entryId, int versionNumber) {
        entryRepository.findByIdAndUniverse_Id(entryId, universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entry not found"
                ));

        EntryVersion version = entryVersionRepository
                .findByEntry_IdAndVersionNumber(entryId, versionNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entry version not found"
                ));

        return toResponse(version);
    }

    @Transactional
    public EntryVersionResponse restoreVersion(UUID universeId, UUID entryId, int versionNumber) {
        Entry entry = entryRepository.findByIdAndUniverse_Id(entryId, universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entry not found"
                ));

        EntryVersion restored = restoreVersionInternal(entry, versionNumber);
        entryRepository.save(entry);
        return toResponse(restored);
    }

    @Transactional
    public void createInitialVersion(Entry entry, String changeNote) {
        EntryVersion version = new EntryVersion(
                entry,
                1,
                entry.getTitle(),
                entry.getContent(),
                entry.getType(),
                changeNote
        );

        entryVersionRepository.save(version);
    }

    @Transactional
    public void ensureInitialVersion(Entry entry, String changeNote) {
        boolean hasVersions = entryVersionRepository
                .findTopByEntry_IdOrderByVersionNumberDesc(entry.getId())
                .isPresent();

        if (!hasVersions) {
            createInitialVersion(entry, changeNote);
        }
    }

    @Transactional
    public void saveVersionIfChanged(Entry entry, String changeNote) {
        EntryVersion latestVersion = entryVersionRepository
                .findTopByEntry_IdOrderByVersionNumberDesc(entry.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Previous entry version not found"
                ));

        boolean changed =
                !Objects.equals(latestVersion.getTitle(), entry.getTitle())
                        || !Objects.equals(latestVersion.getContent(), entry.getContent())
                        || !Objects.equals(latestVersion.getType(), entry.getType());

        if (!changed) {
            return;
        }

        EntryVersion newVersion = new EntryVersion(
                entry,
                latestVersion.getVersionNumber() + 1,
                entry.getTitle(),
                entry.getContent(),
                entry.getType(),
                changeNote
        );

        entryVersionRepository.save(newVersion);
    }

    @Transactional
    public void restoreVersion(Entry entry, int versionNumber) {
        restoreVersionInternal(entry, versionNumber);
    }

    private EntryVersion restoreVersionInternal(Entry entry, int versionNumber) {
        EntryVersion versionToRestore = entryVersionRepository
                .findByEntry_IdAndVersionNumber(entry.getId(), versionNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entry version not found"
                ));

        EntryVersion latestVersion = entryVersionRepository
                .findTopByEntry_IdOrderByVersionNumberDesc(entry.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Latest entry version not found"
                ));

        entry.update(
                versionToRestore.getTitle(),
                versionToRestore.getContent(),
                versionToRestore.getType()
        );

        EntryVersion restoredVersion = new EntryVersion(
                entry,
                latestVersion.getVersionNumber() + 1,
                versionToRestore.getTitle(),
                versionToRestore.getContent(),
                versionToRestore.getType(),
                "Restored version " + versionNumber
        );

        return entryVersionRepository.save(restoredVersion);
    }

    private EntryVersionResponse toResponse(EntryVersion version) {
        return new EntryVersionResponse(
                version.getId(),
                version.getEntry().getId(),
                version.getVersionNumber(),
                version.getTitle(),
                version.getContent(),
                version.getType(),
                version.getCreatedAt(),
                version.getChangeNote()
        );
    }
}
