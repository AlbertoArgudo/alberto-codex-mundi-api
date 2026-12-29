package com.alberto.codexmundi.service;

import com.alberto.codexmundi.domain.Entry;
import com.alberto.codexmundi.domain.EntryKeyword;
import com.alberto.codexmundi.dto.CreateKeywordRequest;
import com.alberto.codexmundi.dto.KeywordResponse;
import com.alberto.codexmundi.repository.EntryKeywordRepository;
import com.alberto.codexmundi.repository.EntryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class KeywordService {

    private final EntryKeywordRepository keywordRepository;
    private final EntryRepository entryRepository;

    public KeywordService(
            EntryKeywordRepository keywordRepository,
            EntryRepository entryRepository
    ) {
        this.keywordRepository = keywordRepository;
        this.entryRepository = entryRepository;
    }

    @Transactional
    public KeywordResponse create(
            UUID universeId,
            UUID entryId,
            CreateKeywordRequest request
    ) {
        Entry entry = entryRepository.findByIdAndUniverse_Id(entryId, universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entry not found"
                ));

        String value = request.value().trim();
        String normalizedValue = normalize(value);

        if (keywordRepository.existsByEntry_IdAndNormalizedValue(entryId, normalizedValue)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Keyword already exists for this entry"
            );
        }

        EntryKeyword saved = keywordRepository.save(
                new EntryKeyword(entry, value, normalizedValue)
        );
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<KeywordResponse> findAll(UUID universeId, UUID entryId) {
        entryRepository.findByIdAndUniverse_Id(entryId, universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entry not found"
                ));

        return keywordRepository.findAllByEntry_IdOrderByValueAsc(entryId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void delete(UUID universeId, UUID entryId, UUID keywordId) {
        entryRepository.findByIdAndUniverse_Id(entryId, universeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entry not found"
                ));

        EntryKeyword keyword = keywordRepository.findByIdAndEntry_Id(keywordId, entryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Keyword not found"
                ));

        keywordRepository.delete(keyword);
    }

    private String normalize(String value) {
        return value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private KeywordResponse toResponse(EntryKeyword keyword) {
        return new KeywordResponse(
                keyword.getId(),
                keyword.getEntry().getId(),
                keyword.getValue(),
                keyword.getNormalizedValue(),
                keyword.getCreatedAt()
        );
    }
}
