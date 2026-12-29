CREATE TABLE entry_relations (
    id UUID PRIMARY KEY,
    source_entry_id UUID NOT NULL REFERENCES entries(id) ON DELETE CASCADE,
    target_entry_id UUID NOT NULL REFERENCES entries(id) ON DELETE CASCADE,
    relation_type VARCHAR(40) NOT NULL,
    description VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_relation_not_self CHECK (source_entry_id <> target_entry_id),
    CONSTRAINT uq_entry_relation UNIQUE (source_entry_id, target_entry_id, relation_type)
);

CREATE INDEX idx_relations_source ON entry_relations(source_entry_id);
CREATE INDEX idx_relations_target ON entry_relations(target_entry_id);