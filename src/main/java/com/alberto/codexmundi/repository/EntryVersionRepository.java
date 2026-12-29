package com.alberto.codexmundi.repository;

import com.alberto.codexmundi.domain.EntryVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EntryVersionRepository extends JpaRepository<EntryVersion, UUID> {

    List<EntryVersion> findAllByEntry_IdOrderByVersionNumberAsc(UUID entryId);

    Optional<EntryVersion> findTopByEntry_IdOrderByVersionNumberDesc(UUID entryId);

    Optional<EntryVersion> findByEntry_IdAndVersionNumber(UUID entryId, Integer versionNumber);
}
