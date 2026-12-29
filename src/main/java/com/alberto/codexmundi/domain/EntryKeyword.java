package com.alberto.codexmundi.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "entry_keywords",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_entry_keyword_normalized",
                        columnNames = {"entry_id", "normalized_value"}
                )
        }
)
public class EntryKeyword {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entry_id", nullable = false)
    private Entry entry;

    @Column(nullable = false, length = 80)
    private String value;

    @Column(name = "normalized_value", nullable = false, length = 80)
    private String normalizedValue;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected EntryKeyword() {
    }

    public EntryKeyword(Entry entry, String value, String normalizedValue) {
        this.entry = entry;
        this.value = value;
        this.normalizedValue = normalizedValue;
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

    public Entry getEntry() {
        return entry;
    }

    public String getValue() {
        return value;
    }

    public String getNormalizedValue() {
        return normalizedValue;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
