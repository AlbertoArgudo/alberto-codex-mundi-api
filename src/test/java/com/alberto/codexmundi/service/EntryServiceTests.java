package com.alberto.codexmundi.service;

import com.alberto.codexmundi.domain.Entry;
import com.alberto.codexmundi.domain.EntryType;
import com.alberto.codexmundi.domain.Universe;
import com.alberto.codexmundi.dto.CreateEntryRequest;
import com.alberto.codexmundi.dto.EntryResponse;
import com.alberto.codexmundi.dto.UpdateEntryRequest;
import com.alberto.codexmundi.repository.EntryRepository;
import com.alberto.codexmundi.repository.UniverseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntryServiceTests {

    @Mock
    private EntryRepository entryRepository;

    @Mock
    private UniverseRepository universeRepository;

    @Mock
    private EntryVersionService entryVersionService;

    @InjectMocks
    private EntryService entryService;

    @Test
    void createShouldSaveEntryAndCreateInitialVersionWithAuthor() {
        UUID universeId = UUID.randomUUID();
        UUID authorId = UUID.randomUUID();
        Universe universe = mock(Universe.class);
        when(universe.getId()).thenReturn(universeId);

        when(universeRepository.findById(universeId)).thenReturn(Optional.of(universe));
        when(entryRepository.save(any(Entry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateEntryRequest request = new CreateEntryRequest(
                "  Iron Man  ",
                "Tony Stark",
                EntryType.values()[0]
        );

        EntryResponse response = entryService.create(universeId, request, authorId);

        assertEquals("Iron Man", response.title());
        assertEquals("Tony Stark", response.content());
        verify(entryVersionService).createInitialVersion(
                any(Entry.class),
                eq("Entry created"),
                eq(authorId)
        );
    }

    @Test
    void updateShouldEnsureInitialVersionAndSaveNewVersionWithAuthor() {
        UUID universeId = UUID.randomUUID();
        UUID entryId = UUID.randomUUID();
        UUID authorId = UUID.randomUUID();

        Universe universe = mock(Universe.class);
        when(universe.getId()).thenReturn(universeId);

        Entry entry = mock(Entry.class);
        when(entry.getUniverse()).thenReturn(universe);

        when(entryRepository.findByIdAndUniverse_Id(entryId, universeId))
                .thenReturn(Optional.of(entry));
        when(entryRepository.save(entry)).thenReturn(entry);

        UpdateEntryRequest request = new UpdateEntryRequest(
                "  Iron Man Mk II  ",
                "Updated content",
                EntryType.values()[0]
        );

        entryService.update(universeId, entryId, request, authorId);

        verify(entryVersionService).ensureInitialVersion(
                entry,
                "Initial version",
                authorId
        );
        verify(entry).update(
                "Iron Man Mk II",
                "Updated content",
                EntryType.values()[0]
        );
        verify(entryVersionService).saveVersionIfChanged(
                entry,
                "Entry updated",
                authorId
        );
    }
}
