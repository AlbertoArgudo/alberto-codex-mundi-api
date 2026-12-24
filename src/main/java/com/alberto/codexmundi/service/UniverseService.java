package com.alberto.codexmundi.service;

import com.alberto.codexmundi.domain.Universe;
import com.alberto.codexmundi.dto.CreateUniverseRequest;
import com.alberto.codexmundi.dto.UniverseResponse;
import com.alberto.codexmundi.dto.UpdateUniverseRequest;
import com.alberto.codexmundi.repository.UniverseRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class UniverseService {

    private final UniverseRepository repository;

    public UniverseService(UniverseRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public UniverseResponse create(CreateUniverseRequest request) {
        Universe universe = new Universe(
                request.name().trim(),
                request.description()
        );
        return toResponse(repository.save(universe));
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
                        HttpStatus.NOT_FOUND, "Universe not found"
                ));
        return toResponse(universe);
    }

    @Transactional
    public UniverseResponse update(UUID id, UpdateUniverseRequest request) {
        Universe universe = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Universe not found: " + id));
        universe.update(request.name().trim(), request.description());
        Universe saved = repository.save(universe);
        return toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        Universe universe = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Universe not found: " + id));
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