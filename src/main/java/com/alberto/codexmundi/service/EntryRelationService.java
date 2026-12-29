package com.alberto.codexmundi.service;

import com.alberto.codexmundi.domain.Entry;
import com.alberto.codexmundi.domain.EntryRelation;
import com.alberto.codexmundi.domain.RelationType;
import com.alberto.codexmundi.dto.CreateRelationRequest;
import com.alberto.codexmundi.dto.RelationResponse;
import com.alberto.codexmundi.repository.EntryRelationRepository;
import com.alberto.codexmundi.repository.EntryRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class EntryRelationService {

    private final EntryRelationRepository relationRepository;
    private final EntryRepository entryRepository;

    public EntryRelationService(
            EntryRelationRepository relationRepository,
            EntryRepository entryRepository
    ) {
        this.relationRepository = relationRepository;
        this.entryRepository = entryRepository;
    }

    @Transactional
    public RelationResponse create(
            UUID universeId,
            UUID sourceEntryId,
            CreateRelationRequest request
    ) {
        Entry sourceEntry = entryRepository
                .findByIdAndUniverse_Id(sourceEntryId, universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Source entry not found"
                ));

        Entry targetEntry = entryRepository
                .findById(request.targetEntryId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Target entry not found"
                ));

        if (!sourceEntry.getUniverse().getId()
                .equals(targetEntry.getUniverse().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Both entries must belong to the same universe"
            );
        }

        if (sourceEntryId.equals(request.targetEntryId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "An entry cannot have a relationship with itself"
            );
        }

        Entry storedSource = sourceEntry;
        Entry storedTarget = targetEntry;

        if (request.relationType() == RelationType.ALLIED_WITH) {
            if (sourceEntryId.compareTo(request.targetEntryId()) > 0) {
                storedSource = targetEntry;
                storedTarget = sourceEntry;
            }
        }

        boolean alreadyExists = relationRepository
                .existsBySourceEntry_IdAndTargetEntry_IdAndRelationType(
                        storedSource.getId(),
                        storedTarget.getId(),
                        request.relationType()
                );

        if (alreadyExists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This relationship already exists"
            );
        }

        if (request.relationType() == RelationType.PART_OF) {
            if (wouldCreatePartOfCycle(
                    sourceEntryId,
                    request.targetEntryId(),
                    universeId
            )) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "PART_OF relationships cannot contain cycles"
                );
            }
        }

        EntryRelation relation = new EntryRelation(
                storedSource,
                storedTarget,
                request.relationType(),
                request.description()
        );

        EntryRelation savedRelation = relationRepository.save(relation);

        return toResponse(savedRelation);
    }

    @Transactional(readOnly = true)
    public List<RelationResponse> findAllForEntry(
            UUID universeId,
            UUID entryId
    ) {
        entryRepository.findByIdAndUniverse_Id(entryId, universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entry not found"
                ));

        return relationRepository
                .findAllBySourceEntry_IdOrTargetEntry_Id(entryId, entryId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private boolean wouldCreatePartOfCycle(
            UUID sourceEntryId,
            UUID targetEntryId,
            UUID universeId
    ) {
        List<EntryRelation> relations = relationRepository
                .findAllByRelationTypeAndSourceEntry_Universe_Id(
                        RelationType.PART_OF,
                        universeId
                );

        Map<UUID, List<UUID>> graph = new HashMap<>();

        for (EntryRelation relation : relations) {
            UUID sourceId = relation.getSourceEntry().getId();
            UUID targetId = relation.getTargetEntry().getId();

            graph.computeIfAbsent(
                    sourceId,
                    key -> new ArrayList<>()
            ).add(targetId);
        }

        return hasPath(graph, targetEntryId, sourceEntryId);
    }

    private boolean hasPath(
            Map<UUID, List<UUID>> graph,
            UUID start,
            UUID destination
    ) {
        Deque<UUID> pending = new ArrayDeque<>();
        Set<UUID> visited = new HashSet<>();

        pending.push(start);

        while (!pending.isEmpty()) {
            UUID current = pending.pop();

            if (current.equals(destination)) {
                return true;
            }

            if (!visited.add(current)) {
                continue;
            }

            for (UUID neighbor : graph.getOrDefault(
                    current,
                    List.of()
            )) {
                if (!visited.contains(neighbor)) {
                    pending.push(neighbor);
                }
            }
        }

        return false;
    }

    private RelationResponse toResponse(EntryRelation relation) {
        return new RelationResponse(
                relation.getId(),
                relation.getSourceEntry().getId(),
                relation.getTargetEntry().getId(),
                relation.getRelationType(),
                relation.getDescription(),
                relation.getCreatedAt()
        );
    }
}

