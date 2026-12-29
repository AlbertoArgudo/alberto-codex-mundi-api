# ADR: Entry Relationships

## Status
Accepted

## Context
Codex Mundi API needs a system to establish relationships between entries within the same universe.

These relationships will allow entries such as characters, locations, organizations and events to be connected, making it possible to represent complex connections between elements of a universe.

Different relationship types may have different rules regarding direction, symmetry and cycles. These rules must be explicitly defined to ensure consistent behavior and data integrity.

## Decisions

### 1. Relationship Direction and Symmetry
- Relationship behavior will depend on its type.
- Each relationship will internally reference a source entry and a target entry.
- Some relationship types will be directed, while others will be symmetric.

**ALLIED_WITH**
- This relationship type will be symmetric.
- A–B and B–A will represent the same relationship.
- The system must prevent storing both orientations as separate relationships.

**PART_OF**
- This relationship type will be directed.
- The source entry represents the element that is part of the target entry.
- For example, a department may be part of an organization.

### 2. Self-Relationships
- An entry cannot be related to itself.
- Source and target entries must always be different, regardless of relationship type.

### 3. Duplicate Relationships
- Duplicate relationships will not be allowed.
- Two entries cannot have multiple relationships of the same type.
- For symmetric relationships such as `ALLIED_WITH`, A–B and B–A must be treated as duplicates.
- Different relationship types between the same entries will be allowed.

### 4. Cycles
- Cycle behavior will depend on the relationship type.

**ALLIED_WITH**
- Cycles will be allowed.
- Multiple entries may form interconnected alliances.

**PART_OF**
- Cycles will not be allowed.
- A relationship must not create a direct or indirect circular dependency.
- For example, if A is part of B and B is part of C, C cannot be part of A.

- Other relationship types may allow cycles unless explicitly restricted by their own rules.

### 5. Deletion Behavior
- When an entry is deleted, all relationships connected to it will be automatically deleted.
- The other entries involved in those relationships will remain unchanged.
- Referential integrity will be enforced at database level.

## Alternatives Considered

- **Making all relationships directed:** Rejected because some relationships, such as `ALLIED_WITH`, are inherently symmetric.
- **Allowing self-relationships:** Rejected to avoid meaningless connections.
- **Allowing duplicate relationships:** Rejected to prevent redundant data.
- **Allowing cycles in every relationship type:** Rejected because certain relationships, such as `PART_OF`, must maintain an acyclic structure.
- **Preventing all cycles:** Rejected because cycles may be valid for some relationship types, such as `ALLIED_WITH`.

## Consequences

- Relationship behavior will be determined by its type.
- Symmetric relationships will not produce duplicate records when their endpoints are reversed.
- Directed relationships will preserve the meaning of source and target.
- `PART_OF` will maintain a hierarchy without circular dependencies.
- Other relationship types will retain flexibility to support complex connections.
- Deletion behavior will prevent orphaned relationships.
- Database constraints and application-level validation will help maintain data integrity.

## Implementation Notes

- Relationships will be implemented as a separate entity.
- Each relationship will reference two entries: source and target.
- Both entries must belong to the same universe.
- Database constraints should prevent self-relationships and duplicate relationships.
- Symmetric relationships must use a consistent representation or equivalent validation to prevent reversed duplicates.
- `PART_OF` cycle detection will require application-level validation, potentially using recursive queries or graph traversal.
- Foreign keys should use `ON DELETE CASCADE`.
- Database constraints and service-level validation should work together to enforce these rules.
- These decisions describe the approved design and do not imply that the functionality has already been implemented.

## Date
2026-12-29