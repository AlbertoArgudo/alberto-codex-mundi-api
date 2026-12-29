package com.alberto.codexmundi.repository;

import com.alberto.codexmundi.domain.EntryKeyword;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EntryKeywordRepository extends JpaRepository<EntryKeyword, UUID> {

    List<EntryKeyword> findAllByEntry_IdOrderByValueAsc(UUID entryId);

    Optional<EntryKeyword> findByIdAndEntry_Id(UUID id, UUID entryId);

    boolean existsByEntry_IdAndNormalizedValue(UUID entryId, String normalizedValue);
}
