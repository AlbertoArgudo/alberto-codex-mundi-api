package com.alberto.codexmundi.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "universe_members",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_universe_member",
                        columnNames = {"universe_id", "user_id"}
                )
        }
)
public class UniverseMember {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "universe_id", nullable = false)
    private Universe universe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UniverseRole role;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected UniverseMember() {
    }

    public UniverseMember(Universe universe, User user, UniverseRole role) {
        this.universe = universe;
        this.user = user;
        this.role = role;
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

    public Universe getUniverse() {
        return universe;
    }

    public User getUser() {
        return user;
    }

    public UniverseRole getRole() {
        return role;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void updateRole(UniverseRole role) {
        this.role = role;
    }
}
