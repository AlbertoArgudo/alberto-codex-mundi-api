package com.alberto.codexmundi.repository;

import com.alberto.codexmundi.domain.Entry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EntryRepository extends JpaRepository<Entry, UUID> {
    List<Entry> findAllByUniverse_Id(UUID universeId);
    Optional<Entry> findByIdAndUniverse_Id(UUID id, UUID universeId);
}