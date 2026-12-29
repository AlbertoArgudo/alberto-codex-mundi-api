package com.alberto.codexmundi.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "entry_versions",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_entry_version",
                        columnNames = {"entry_id", "version_number"}
                )
        }
)
public class EntryVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entry_id", nullable = false)
    private Entry entry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EntryType type;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "change_note", length = 500)
    private String changeNote;

    protected EntryVersion() {
    }

    public EntryVersion(
            Entry entry,
            Integer versionNumber,
            String title,
            String content,
            EntryType type,
            String changeNote
    ) {
        this(entry, versionNumber, title, content, type, changeNote, null);
    }

    public EntryVersion(
            Entry entry,
            Integer versionNumber,
            String title,
            String content,
            EntryType type,
            String changeNote,
            User createdBy
    ) {
        this.entry = entry;
        this.versionNumber = versionNumber;
        this.title = title;
        this.content = content;
        this.type = type;
        this.changeNote = changeNote;
        this.createdBy = createdBy;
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

    public User getCreatedBy() {
        return createdBy;
    }

    public Integer getVersionNumber() {
        return versionNumber;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public EntryType getType() {
        return type;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getChangeNote() {
        return changeNote;
    }
}
