package com.alberto.codexmundi.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "entry_relations")
public class EntryRelation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_entry_id", nullable = false)
    private Entry sourceEntry;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "target_entry_id", nullable = false)
    private Entry targetEntry;

    @Enumerated(EnumType.STRING)
    @Column(name = "relation_type", nullable = false, length = 40)
    private RelationType relationType;

    @Column(length = 500)
    private String description;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected EntryRelation() {
    }

    public EntryRelation(
            Entry sourceEntry,
            Entry targetEntry,
            RelationType relationType,
            String description
    ) {
        this.sourceEntry = sourceEntry;
        this.targetEntry = targetEntry;
        this.relationType = relationType;
        this.description = description;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public Entry getSourceEntry() {
        return sourceEntry;
    }

    public Entry getTargetEntry() {
        return targetEntry;
    }

    public RelationType getRelationType() {
        return relationType;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

