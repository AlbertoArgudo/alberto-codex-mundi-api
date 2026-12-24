package com.alberto.codexmundi.repository;

import com.alberto.codexmundi.domain.Universe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UniverseRepository extends JpaRepository<Universe, UUID> {
    boolean existsById(UUID id);
}