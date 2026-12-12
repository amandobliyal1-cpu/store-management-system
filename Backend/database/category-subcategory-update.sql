-- Adds a one-level parent/child category relationship.
-- Existing categories remain top-level categories.
ALTER TABLE categories
    ADD COLUMN parent_category_id BIGINT NULL;

ALTER TABLE categories
    ADD CONSTRAINT fk_categories_parent
    FOREIGN KEY (parent_category_id) REFERENCES categories(id);

CREATE INDEX idx_categories_parent_category_id
    ON categories(parent_category_id);
