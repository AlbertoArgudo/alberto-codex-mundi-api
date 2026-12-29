package com.alberto.codexmundi.service;

import com.alberto.codexmundi.domain.Universe;
import com.alberto.codexmundi.domain.UniverseMember;
import com.alberto.codexmundi.domain.UniverseRole;
import com.alberto.codexmundi.domain.User;
import com.alberto.codexmundi.dto.CreateUniverseRequest;
import com.alberto.codexmundi.dto.UniverseResponse;
import com.alberto.codexmundi.dto.UpdateUniverseRequest;
import com.alberto.codexmundi.repository.UniverseMemberRepository;
import com.alberto.codexmundi.repository.UniverseRepository;
import com.alberto.codexmundi.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class UniverseService {

    private final UniverseRepository repository;
    private final UniverseMemberRepository memberRepository;
    private final UserRepository userRepository;

    public UniverseService(
            UniverseRepository repository,
            UniverseMemberRepository memberRepository,
            UserRepository userRepository
    ) {
        this.repository = repository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public UniverseResponse create(CreateUniverseRequest request, UUID ownerUserId) {
        User owner = userRepository.findById(ownerUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        Universe universe = new Universe(
                request.name().trim(),
                request.description()
        );
        Universe saved = repository.save(universe);
        memberRepository.save(new UniverseMember(saved, owner, UniverseRole.OWNER));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<UniverseResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UniverseResponse findById(UUID id) {
        Universe universe = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Universe not found"
                ));
        return toResponse(universe);
    }

    @Transactional
    public UniverseResponse update(UUID id, UpdateUniverseRequest request) {
        Universe universe = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Universe not found"
                ));
        universe.update(request.name().trim(), request.description());
        Universe saved = repository.save(universe);
        return toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        Universe universe = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Universe not found"
                ));
        repository.delete(universe);
    }

    private UniverseResponse toResponse(Universe universe) {
        return new UniverseResponse(
                universe.getId(),
                universe.getName(),
                universe.getDescription(),
                universe.getCreatedAt()
        );
    }
}
