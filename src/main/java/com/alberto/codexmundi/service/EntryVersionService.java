package com.alberto.codexmundi.service;

import com.alberto.codexmundi.domain.Entry;
import com.alberto.codexmundi.domain.EntryVersion;
import com.alberto.codexmundi.domain.User;
import com.alberto.codexmundi.dto.EntryVersionResponse;
import com.alberto.codexmundi.repository.EntryRepository;
import com.alberto.codexmundi.repository.EntryVersionRepository;
import com.alberto.codexmundi.repository.UserRepository;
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
    private final UserRepository userRepository;

    public EntryVersionService(
            EntryVersionRepository entryVersionRepository,
            EntryRepository entryRepository,
            UserRepository userRepository
    ) {
        this.entryVersionRepository = entryVersionRepository;
        this.entryRepository = entryRepository;
        this.userRepository = userRepository;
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
        return restoreVersion(universeId, entryId, versionNumber, null);
    }

    @Transactional
    public EntryVersionResponse restoreVersion(
            UUID universeId,
            UUID entryId,
            int versionNumber,
            UUID authorUserId
    ) {
        Entry entry = entryRepository.findByIdAndUniverse_Id(entryId, universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entry not found"
                ));

        User author = resolveAuthor(authorUserId);
        EntryVersion restored = restoreVersionInternal(entry, versionNumber, author);
        entryRepository.save(entry);
        return toResponse(restored);
    }

    @Transactional
    public void createInitialVersion(Entry entry, String changeNote) {
        createInitialVersion(entry, changeNote, (User) null);
    }

    @Transactional
    public void createInitialVersion(Entry entry, String changeNote, UUID authorUserId) {
        createInitialVersion(entry, changeNote, resolveAuthor(authorUserId));
    }

    @Transactional
    public void createInitialVersion(Entry entry, String changeNote, User author) {
        EntryVersion version = new EntryVersion(
                entry,
                1,
                entry.getTitle(),
                entry.getContent(),
                entry.getType(),
                changeNote,
                author
        );

        entryVersionRepository.save(version);
    }

    @Transactional
    public void ensureInitialVersion(Entry entry, String changeNote) {
        ensureInitialVersion(entry, changeNote, (User) null);
    }

    @Transactional
    public void ensureInitialVersion(Entry entry, String changeNote, UUID authorUserId) {
        ensureInitialVersion(entry, changeNote, resolveAuthor(authorUserId));
    }

    @Transactional
    public void ensureInitialVersion(Entry entry, String changeNote, User author) {
        boolean hasVersions = entryVersionRepository
                .findTopByEntry_IdOrderByVersionNumberDesc(entry.getId())
                .isPresent();

        if (!hasVersions) {
            createInitialVersion(entry, changeNote, author);
        }
    }

    @Transactional
    public void saveVersionIfChanged(Entry entry, String changeNote) {
        saveVersionIfChanged(entry, changeNote, (User) null);
    }

    @Transactional
    public void saveVersionIfChanged(Entry entry, String changeNote, UUID authorUserId) {
        saveVersionIfChanged(entry, changeNote, resolveAuthor(authorUserId));
    }

    @Transactional
    public void saveVersionIfChanged(Entry entry, String changeNote, User author) {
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
                changeNote,
                author
        );

        entryVersionRepository.save(newVersion);
    }

    @Transactional
    public void restoreVersion(Entry entry, int versionNumber) {
        restoreVersionInternal(entry, versionNumber, null);
    }

    private EntryVersion restoreVersionInternal(Entry entry, int versionNumber, User author) {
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
                "Restored version " + versionNumber,
                author
        );

        return entryVersionRepository.save(restoredVersion);
    }

    private User resolveAuthor(UUID authorUserId) {
        if (authorUserId == null) {
            return null;
        }
        return userRepository.findById(authorUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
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
                version.getChangeNote(),
                version.getCreatedBy() != null ? version.getCreatedBy().getId() : null
        );
    }
}
