package com.alberto.codexmundi.service;

import com.alberto.codexmundi.domain.Tag;
import com.alberto.codexmundi.domain.Universe;
import com.alberto.codexmundi.dto.CreateTagRequest;
import com.alberto.codexmundi.dto.TagResponse;
import com.alberto.codexmundi.repository.TagRepository;
import com.alberto.codexmundi.repository.UniverseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class TagService {

    private final TagRepository tagRepository;
    private final UniverseRepository universeRepository;

    public TagService(TagRepository tagRepository, UniverseRepository universeRepository) {
        this.tagRepository = tagRepository;
        this.universeRepository = universeRepository;
    }

    @Transactional
    public TagResponse create(UUID universeId, CreateTagRequest request) {
        Universe universe = universeRepository.findById(universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Universe not found"
                ));

        String name = request.name().trim();

        if (tagRepository.existsByUniverse_IdAndNameIgnoreCase(universeId, name)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Tag already exists in this universe"
            );
        }

        Tag saved = tagRepository.save(new Tag(universe, name));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TagResponse> findAll(UUID universeId) {
        if (!universeRepository.existsById(universeId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Universe not found"
            );
        }

        return tagRepository.findAllByUniverse_IdOrderByNameAsc(universeId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void delete(UUID universeId, UUID tagId) {
        Tag tag = tagRepository.findByIdAndUniverse_Id(tagId, universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tag not found"
                ));

        tagRepository.delete(tag);
    }

    private TagResponse toResponse(Tag tag) {
        return new TagResponse(
                tag.getId(),
                tag.getUniverse().getId(),
                tag.getName(),
                tag.getCreatedAt()
        );
    }
}
