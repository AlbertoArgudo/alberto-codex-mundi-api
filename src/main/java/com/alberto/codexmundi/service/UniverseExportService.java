package com.alberto.codexmundi.service;

import com.alberto.codexmundi.dto.EntryResponse;
import com.alberto.codexmundi.dto.TagResponse;
import com.alberto.codexmundi.dto.UniverseExportResponse;
import com.alberto.codexmundi.dto.UniverseResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class UniverseExportService {

    private final UniverseService universeService;
    private final EntryService entryService;
    private final TagService tagService;

    public UniverseExportService(
            UniverseService universeService,
            EntryService entryService,
            TagService tagService
    ) {
        this.universeService = universeService;
        this.entryService = entryService;
        this.tagService = tagService;
    }

    @Transactional(readOnly = true)
    public UniverseExportResponse exportUniverse(UUID universeId) {
        UniverseResponse universe = universeService.findById(universeId);
        List<EntryResponse> entries = entryService.findAll(universeId);
        List<TagResponse> tags = tagService.findAll(universeId);

        return new UniverseExportResponse(
                "1.0",
                Instant.now(),
                universe,
                entries,
                tags
        );
    }
}
