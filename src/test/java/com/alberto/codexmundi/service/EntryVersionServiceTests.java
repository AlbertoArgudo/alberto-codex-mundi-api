package com.alberto.codexmundi.service;

import com.alberto.codexmundi.domain.Entry;
import com.alberto.codexmundi.domain.EntryType;
import com.alberto.codexmundi.domain.EntryVersion;
import com.alberto.codexmundi.domain.User;
import com.alberto.codexmundi.dto.EntryVersionResponse;
import com.alberto.codexmundi.repository.EntryRepository;
import com.alberto.codexmundi.repository.EntryVersionRepository;
import com.alberto.codexmundi.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntryVersionServiceTests {

    @Mock
    private EntryVersionRepository entryVersionRepository;

    @Mock
    private EntryRepository entryRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EntryVersionService entryVersionService;

    @Test
    void createInitialVersionShouldCreateVersionOne() {
        Entry entry = mockEntry();

        when(entryVersionRepository.save(any(EntryVersion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        entryVersionService.createInitialVersion(entry, "Initial version");

        ArgumentCaptor<EntryVersion> captor =
                ArgumentCaptor.forClass(EntryVersion.class);

        verify(entryVersionRepository).save(captor.capture());

        assertEquals(1, captor.getValue().getVersionNumber());
        assertEquals("Iron Man", captor.getValue().getTitle());
        assertEquals("Tony Stark", captor.getValue().getContent());
    }

    @Test
    void createInitialVersionShouldRecordAuthor() {
        Entry entry = mockEntry();
        UUID authorId = UUID.randomUUID();
        User author = mock(User.class);
        when(author.getId()).thenReturn(authorId);

        when(userRepository.findById(authorId)).thenReturn(Optional.of(author));
        when(entryVersionRepository.save(any(EntryVersion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        entryVersionService.createInitialVersion(entry, "Initial version", authorId);

        ArgumentCaptor<EntryVersion> captor =
                ArgumentCaptor.forClass(EntryVersion.class);

        verify(entryVersionRepository).save(captor.capture());

        assertEquals(1, captor.getValue().getVersionNumber());
        assertEquals(authorId, captor.getValue().getCreatedBy().getId());
    }

    @Test
    void saveVersionIfChangedShouldCreateNewVersion() {
        Entry entry = mockEntry();

        EntryVersion previousVersion = mock(EntryVersion.class);

        lenient().when(previousVersion.getTitle()).thenReturn("Old title");
        lenient().when(previousVersion.getContent()).thenReturn("Old content");
        lenient().when(previousVersion.getType()).thenReturn(EntryType.values()[0]);
        when(previousVersion.getVersionNumber()).thenReturn(1);

        when(entryVersionRepository.findTopByEntry_IdOrderByVersionNumberDesc(
                entry.getId()
        )).thenReturn(Optional.of(previousVersion));

        when(entryVersionRepository.save(any(EntryVersion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        entryVersionService.saveVersionIfChanged(entry, "Updated entry");

        ArgumentCaptor<EntryVersion> captor =
                ArgumentCaptor.forClass(EntryVersion.class);

        verify(entryVersionRepository).save(captor.capture());

        assertEquals(2, captor.getValue().getVersionNumber());
        assertEquals("Iron Man", captor.getValue().getTitle());
        assertEquals("Tony Stark", captor.getValue().getContent());
    }

    @Test
    void saveVersionIfChangedShouldRecordAuthorOnUpdate() {
        Entry entry = mockEntry();
        UUID authorId = UUID.randomUUID();
        User author = mock(User.class);
        when(author.getId()).thenReturn(authorId);

        EntryVersion previousVersion = mock(EntryVersion.class);
        lenient().when(previousVersion.getTitle()).thenReturn("Old title");
        lenient().when(previousVersion.getContent()).thenReturn("Old content");
        lenient().when(previousVersion.getType()).thenReturn(EntryType.values()[0]);
        when(previousVersion.getVersionNumber()).thenReturn(1);

        when(userRepository.findById(authorId)).thenReturn(Optional.of(author));
        when(entryVersionRepository.findTopByEntry_IdOrderByVersionNumberDesc(entry.getId()))
                .thenReturn(Optional.of(previousVersion));
        when(entryVersionRepository.save(any(EntryVersion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        entryVersionService.saveVersionIfChanged(entry, "Updated entry", authorId);

        ArgumentCaptor<EntryVersion> captor = ArgumentCaptor.forClass(EntryVersion.class);
        verify(entryVersionRepository).save(captor.capture());

        assertEquals(2, captor.getValue().getVersionNumber());
        assertEquals(authorId, captor.getValue().getCreatedBy().getId());
    }

    @Test
    void saveVersionIfChangedShouldNotCreateVersionWhenNothingChanged() {
        Entry entry = mockEntry();

        EntryVersion previousVersion = mock(EntryVersion.class);

        when(previousVersion.getTitle()).thenReturn("Iron Man");
        when(previousVersion.getContent()).thenReturn("Tony Stark");
        when(previousVersion.getType()).thenReturn(EntryType.values()[0]);

        when(entryVersionRepository.findTopByEntry_IdOrderByVersionNumberDesc(
                entry.getId()
        )).thenReturn(Optional.of(previousVersion));

        entryVersionService.saveVersionIfChanged(entry, "No changes");

        verify(entryVersionRepository, never()).save(any(EntryVersion.class));
    }

    @Test
    void restoreVersionOneAfterVersionThreeShouldCreateVersionFour() {
        Entry entry = mockEntry();

        EntryVersion versionOne = mock(EntryVersion.class);
        EntryVersion versionThree = mock(EntryVersion.class);

        when(versionOne.getTitle()).thenReturn("Original title");
        when(versionOne.getContent()).thenReturn("Original content");
        when(versionOne.getType()).thenReturn(EntryType.values()[0]);

        when(versionThree.getVersionNumber()).thenReturn(3);

        when(entryVersionRepository.findByEntry_IdAndVersionNumber(
                entry.getId(), 1
        )).thenReturn(Optional.of(versionOne));

        when(entryVersionRepository.findTopByEntry_IdOrderByVersionNumberDesc(
                entry.getId()
        )).thenReturn(Optional.of(versionThree));

        when(entryVersionRepository.save(any(EntryVersion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        entryVersionService.restoreVersion(entry, 1);

        verify(entry).update(
                "Original title",
                "Original content",
                EntryType.values()[0]
        );

        ArgumentCaptor<EntryVersion> captor =
                ArgumentCaptor.forClass(EntryVersion.class);

        verify(entryVersionRepository).save(captor.capture());

        assertEquals(4, captor.getValue().getVersionNumber());
        assertEquals("Original title", captor.getValue().getTitle());
        assertEquals("Original content", captor.getValue().getContent());

        verify(entryVersionRepository, never()).delete(any(EntryVersion.class));
    }

    @Test
    void restoreVersionWithAuthorShouldRecordCreatedById() {
        UUID universeId = UUID.randomUUID();
        UUID authorId = UUID.randomUUID();
        Entry entry = mockEntry();
        User author = mock(User.class);
        when(author.getId()).thenReturn(authorId);

        EntryVersion versionOne = mock(EntryVersion.class);
        EntryVersion versionThree = mock(EntryVersion.class);

        when(versionOne.getTitle()).thenReturn("Original title");
        when(versionOne.getContent()).thenReturn("Original content");
        when(versionOne.getType()).thenReturn(EntryType.values()[0]);
        when(versionThree.getVersionNumber()).thenReturn(3);

        when(entryRepository.findByIdAndUniverse_Id(entry.getId(), universeId))
                .thenReturn(Optional.of(entry));
        when(userRepository.findById(authorId))
                .thenReturn(Optional.of(author));
        when(entryVersionRepository.findByEntry_IdAndVersionNumber(entry.getId(), 1))
                .thenReturn(Optional.of(versionOne));
        when(entryVersionRepository.findTopByEntry_IdOrderByVersionNumberDesc(entry.getId()))
                .thenReturn(Optional.of(versionThree));
        when(entryVersionRepository.save(any(EntryVersion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EntryVersionResponse response = entryVersionService.restoreVersion(
                universeId,
                entry.getId(),
                1,
                authorId
        );

        assertEquals(4, response.versionNumber());
        assertEquals(authorId, response.createdById());
        verify(entryRepository).save(entry);
        verify(entryVersionRepository, never()).delete(any(EntryVersion.class));
    }

    private Entry mockEntry() {
        Entry entry = mock(Entry.class);

        lenient().when(entry.getId()).thenReturn(UUID.randomUUID());
        lenient().when(entry.getTitle()).thenReturn("Iron Man");
        lenient().when(entry.getContent()).thenReturn("Tony Stark");
        lenient().when(entry.getType()).thenReturn(EntryType.values()[0]);

        return entry;
    }
}
