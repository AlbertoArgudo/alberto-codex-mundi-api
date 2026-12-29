package com.alberto.codexmundi.repository;

import com.alberto.codexmundi.domain.UniverseMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UniverseMemberRepository extends JpaRepository<UniverseMember, UUID> {

    List<UniverseMember> findAllByUniverse_Id(UUID universeId);

    Optional<UniverseMember> findByUniverse_IdAndUser_Id(UUID universeId, UUID userId);

    boolean existsByUniverse_IdAndUser_Id(UUID universeId, UUID userId);
}
