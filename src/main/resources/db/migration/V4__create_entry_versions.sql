CREATE TABLE entry_versions (
    id UUID PRIMARY KEY,
    entry_id UUID NOT NULL REFERENCES entries(id) ON DELETE CASCADE,
    version_number INTEGER NOT NULL,
    title VARCHAR(160) NOT NULL,
    content TEXT,
    type VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    change_note VARCHAR(500),
    CONSTRAINT uq_entry_version UNIQUE (entry_id, version_number)
);