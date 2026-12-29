package com.alberto.codexmundi.service;

import com.alberto.codexmundi.domain.Universe;
import com.alberto.codexmundi.domain.UniverseMember;
import com.alberto.codexmundi.domain.UniverseRole;
import com.alberto.codexmundi.domain.User;
import com.alberto.codexmundi.dto.AddMemberRequest;
import com.alberto.codexmundi.dto.UniverseMemberResponse;
import com.alberto.codexmundi.repository.UniverseMemberRepository;
import com.alberto.codexmundi.repository.UniverseRepository;
import com.alberto.codexmundi.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class UniverseMemberService {

    private final UniverseMemberRepository memberRepository;
    private final UniverseRepository universeRepository;
    private final UserRepository userRepository;

    public UniverseMemberService(
            UniverseMemberRepository memberRepository,
            UniverseRepository universeRepository,
            UserRepository userRepository
    ) {
        this.memberRepository = memberRepository;
        this.universeRepository = universeRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public UniverseMemberResponse addMember(UUID universeId, AddMemberRequest request) {
        Universe universe = universeRepository.findById(universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Universe not found"
                ));

        String email = request.email().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        if (memberRepository.existsByUniverse_IdAndUser_Id(universeId, user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User is already a member of this universe"
            );
        }

        UniverseMember saved = memberRepository.save(
                new UniverseMember(universe, user, request.role())
        );
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<UniverseMemberResponse> findAll(UUID universeId) {
        if (!universeRepository.existsById(universeId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Universe not found"
            );
        }

        return memberRepository.findAllByUniverse_Id(universeId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void requireRole(UUID universeId, UUID userId, UniverseRole minimumRole) {
        UniverseMember member = memberRepository.findByUniverse_IdAndUser_Id(universeId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Access denied to this universe"
                ));

        if (roleRank(member.getRole()) < roleRank(minimumRole)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Insufficient permissions for this action"
            );
        }
    }

    private int roleRank(UniverseRole role) {
        return switch (role) {
            case READER -> 1;
            case EDITOR -> 2;
            case OWNER -> 3;
        };
    }

    private UniverseMemberResponse toResponse(UniverseMember member) {
        return new UniverseMemberResponse(
                member.getId(),
                member.getUniverse().getId(),
                member.getUser().getId(),
                member.getUser().getEmail(),
                member.getUser().getDisplayName(),
                member.getRole(),
                member.getCreatedAt()
        );
    }
}
