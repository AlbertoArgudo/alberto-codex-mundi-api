CREATE TABLE entries (
    id UUID PRIMARY KEY,
    universe_id UUID NOT NULL,
    title VARCHAR(160) NOT NULL,
    content TEXT,
    type VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_entries_universe
        FOREIGN KEY (universe_id)
        REFERENCES universes(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_entries_universe_id ON entries(universe_id);
CREATE INDEX idx_entries_title ON entries(title);