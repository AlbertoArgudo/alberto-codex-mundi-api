package com.alberto.codexmundi.repository;

import com.alberto.codexmundi.domain.EntryRelation;
import com.alberto.codexmundi.domain.RelationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EntryRelationRepository
        extends JpaRepository<EntryRelation, UUID> {

    List<EntryRelation> findAllBySourceEntry_Id(UUID sourceEntryId);

    List<EntryRelation> findAllByTargetEntry_Id(UUID targetEntryId);

    List<EntryRelation> findAllBySourceEntry_IdOrTargetEntry_Id(
            UUID sourceEntryId,
            UUID targetEntryId
    );

    boolean existsBySourceEntry_IdAndTargetEntry_IdAndRelationType(
            UUID sourceEntryId,
            UUID targetEntryId,
            RelationType relationType
    );

    List<EntryRelation> findAllByRelationTypeAndSourceEntry_Universe_Id(
            RelationType relationType,
            UUID universeId
    );
}

