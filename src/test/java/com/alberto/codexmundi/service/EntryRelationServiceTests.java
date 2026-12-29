package com.alberto.codexmundi.service;

import com.alberto.codexmundi.domain.Entry;
import com.alberto.codexmundi.domain.EntryRelation;
import com.alberto.codexmundi.domain.RelationType;
import com.alberto.codexmundi.domain.Universe;
import com.alberto.codexmundi.dto.CreateRelationRequest;
import com.alberto.codexmundi.repository.EntryRelationRepository;
import com.alberto.codexmundi.repository.EntryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntryRelationServiceTests {

    @Mock
    private EntryRelationRepository relationRepository;

    @Mock
    private EntryRepository entryRepository;

    @InjectMocks
    private EntryRelationService relationService;

    @Test
    void shouldRejectSelfRelation() {
        UUID universeId = UUID.randomUUID();
        UUID entryId = UUID.randomUUID();
        Entry entry = mockEntry(entryId, universeId);

        when(entryRepository.findByIdAndUniverse_Id(entryId, universeId))
                .thenReturn(Optional.of(entry));
        when(entryRepository.findById(entryId))
                .thenReturn(Optional.of(entry));

        CreateRelationRequest request = new CreateRelationRequest(
                entryId,
                RelationType.ALLIED_WITH,
                "Self"
        );

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> relationService.create(universeId, entryId, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(relationRepository, never()).save(any());
    }

    @Test
    void shouldRejectEntriesFromDifferentUniverses() {
        UUID universeA = UUID.randomUUID();
        UUID universeB = UUID.randomUUID();
        UUID sourceId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();

        Entry source = mockEntry(sourceId, universeA);
        Entry target = mockEntry(targetId, universeB);

        when(entryRepository.findByIdAndUniverse_Id(sourceId, universeA))
                .thenReturn(Optional.of(source));
        when(entryRepository.findById(targetId))
                .thenReturn(Optional.of(target));

        CreateRelationRequest request = new CreateRelationRequest(
                targetId,
                RelationType.MEMBER_OF,
                "Cross universe"
        );

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> relationService.create(universeA, sourceId, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(relationRepository, never()).save(any());
    }

    @Test
    void shouldNormalizeSymmetricAlliedWithRelation() {
        UUID universeId = UUID.randomUUID();
        UUID firstId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID secondId = UUID.fromString("00000000-0000-0000-0000-000000000002");

        Entry first = mockEntry(firstId, universeId);
        Entry second = mockEntry(secondId, universeId);

        when(entryRepository.findByIdAndUniverse_Id(secondId, universeId))
                .thenReturn(Optional.of(second));
        when(entryRepository.findById(firstId))
                .thenReturn(Optional.of(first));
        when(relationRepository.existsBySourceEntry_IdAndTargetEntry_IdAndRelationType(
                firstId,
                secondId,
                RelationType.ALLIED_WITH
        )).thenReturn(false);
        when(relationRepository.save(any(EntryRelation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateRelationRequest request = new CreateRelationRequest(
                firstId,
                RelationType.ALLIED_WITH,
                "Allies"
        );

        relationService.create(universeId, secondId, request);

        ArgumentCaptor<EntryRelation> captor = ArgumentCaptor.forClass(EntryRelation.class);
        verify(relationRepository).save(captor.capture());

        assertEquals(firstId, captor.getValue().getSourceEntry().getId());
        assertEquals(secondId, captor.getValue().getTargetEntry().getId());
    }

    @Test
    void shouldRejectDuplicateSymmetricRelation() {
        UUID universeId = UUID.randomUUID();
        UUID firstId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID secondId = UUID.fromString("00000000-0000-0000-0000-000000000002");

        Entry first = mockEntry(firstId, universeId);
        Entry second = mockEntry(secondId, universeId);

        when(entryRepository.findByIdAndUniverse_Id(secondId, universeId))
                .thenReturn(Optional.of(second));
        when(entryRepository.findById(firstId))
                .thenReturn(Optional.of(first));
        when(relationRepository.existsBySourceEntry_IdAndTargetEntry_IdAndRelationType(
                firstId,
                secondId,
                RelationType.ALLIED_WITH
        )).thenReturn(true);

        CreateRelationRequest request = new CreateRelationRequest(
                firstId,
                RelationType.ALLIED_WITH,
                "Duplicate"
        );

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> relationService.create(universeId, secondId, request)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(relationRepository, never()).save(any());
    }

    @Test
    void shouldRejectMultiLevelPartOfCycle() {
        UUID universeId = UUID.randomUUID();
        UUID aId = UUID.randomUUID();
        UUID bId = UUID.randomUUID();
        UUID cId = UUID.randomUUID();

        Entry a = mockEntry(aId, universeId);
        Entry b = mockEntry(bId, universeId);
        Entry c = mockEntry(cId, universeId);

        when(entryRepository.findByIdAndUniverse_Id(cId, universeId))
                .thenReturn(Optional.of(c));
        when(entryRepository.findById(aId))
                .thenReturn(Optional.of(a));
        when(relationRepository.existsBySourceEntry_IdAndTargetEntry_IdAndRelationType(
                cId,
                aId,
                RelationType.PART_OF
        )).thenReturn(false);

        EntryRelation aToB = new EntryRelation(a, b, RelationType.PART_OF, null);
        EntryRelation bToC = new EntryRelation(b, c, RelationType.PART_OF, null);

        when(relationRepository.findAllByRelationTypeAndSourceEntry_Universe_Id(
                RelationType.PART_OF,
                universeId
        )).thenReturn(List.of(aToB, bToC));

        CreateRelationRequest request = new CreateRelationRequest(
                aId,
                RelationType.PART_OF,
                "Cycle"
        );

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> relationService.create(universeId, cId, request)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(relationRepository, never()).save(any());
    }

    private Entry mockEntry(UUID entryId, UUID universeId) {
        Universe universe = mock(Universe.class);
        lenient().when(universe.getId()).thenReturn(universeId);

        Entry entry = mock(Entry.class);
        lenient().when(entry.getId()).thenReturn(entryId);
        lenient().when(entry.getUniverse()).thenReturn(universe);
        return entry;
    }
}
