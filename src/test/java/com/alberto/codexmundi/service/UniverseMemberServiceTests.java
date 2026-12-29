package com.alberto.codexmundi.service;

import com.alberto.codexmundi.domain.UniverseMember;
import com.alberto.codexmundi.domain.UniverseRole;
import com.alberto.codexmundi.repository.UniverseMemberRepository;
import com.alberto.codexmundi.repository.UniverseRepository;
import com.alberto.codexmundi.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UniverseMemberServiceTests {

    @Mock
    private UniverseMemberRepository memberRepository;

    @Mock
    private UniverseRepository universeRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UniverseMemberService memberService;

    @Test
    void shouldRejectNonMemberWithForbidden() {
        UUID universeId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(memberRepository.findByUniverse_IdAndUser_Id(universeId, userId))
                .thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> memberService.requireRole(universeId, userId, UniverseRole.READER)
        );

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void shouldRejectReaderForEditorAction() {
        UUID universeId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UniverseMember member = mock(UniverseMember.class);
        when(member.getRole()).thenReturn(UniverseRole.READER);

        when(memberRepository.findByUniverse_IdAndUser_Id(universeId, userId))
                .thenReturn(Optional.of(member));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> memberService.requireRole(universeId, userId, UniverseRole.EDITOR)
        );

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void shouldRejectEditorForOwnerAction() {
        UUID universeId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UniverseMember member = mock(UniverseMember.class);
        when(member.getRole()).thenReturn(UniverseRole.EDITOR);

        when(memberRepository.findByUniverse_IdAndUser_Id(universeId, userId))
                .thenReturn(Optional.of(member));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> memberService.requireRole(universeId, userId, UniverseRole.OWNER)
        );

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void shouldAllowOwnerForAllRoles() {
        UUID universeId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UniverseMember member = mock(UniverseMember.class);
        when(member.getRole()).thenReturn(UniverseRole.OWNER);

        when(memberRepository.findByUniverse_IdAndUser_Id(universeId, userId))
                .thenReturn(Optional.of(member));

        assertDoesNotThrow(() -> memberService.requireRole(universeId, userId, UniverseRole.READER));
        assertDoesNotThrow(() -> memberService.requireRole(universeId, userId, UniverseRole.EDITOR));
        assertDoesNotThrow(() -> memberService.requireRole(universeId, userId, UniverseRole.OWNER));
    }
}
