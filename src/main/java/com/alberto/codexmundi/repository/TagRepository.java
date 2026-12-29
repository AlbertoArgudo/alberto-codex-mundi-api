package com.alberto.codexmundi.repository;

import com.alberto.codexmundi.domain.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TagRepository extends JpaRepository<Tag, UUID> {

    List<Tag> findAllByUniverse_IdOrderByNameAsc(UUID universeId);

    Optional<Tag> findByIdAndUniverse_Id(UUID id, UUID universeId);

    boolean existsByUniverse_IdAndNameIgnoreCase(UUID universeId, String name);
}
