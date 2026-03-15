-- Migration script to add hierarchical category support
-- Run this script to add parent_id and image_url columns to categories table

USE webbanhang_db;

-- Add parent_id column for hierarchical structure
ALTER TABLE categories
ADD COLUMN IF NOT EXISTS parent_id BIGINT DEFAULT NULL;

-- Add image_url column for category icons/thumbnails
ALTER TABLE categories
ADD COLUMN IF NOT EXISTS image_url VARCHAR(500) DEFAULT NULL;

-- Add foreign key constraint (optional but recommended)
-- This ensures parent_id references a valid category
ALTER TABLE categories
ADD CONSTRAINT fk_category_parent
FOREIGN KEY (parent_id) REFERENCES categories(id)
ON DELETE RESTRICT;  -- Prevent deleting parent if it has children

-- Add index for faster queries
CREATE INDEX IF NOT EXISTS idx_parent_id ON categories(parent_id);

-- Verify changes
DESCRIBE categories;

-- Example queries after migration:

-- Get all parent categories (level 1)
-- SELECT * FROM categories WHERE parent_id IS NULL;

-- Get all child categories
-- SELECT * FROM categories WHERE parent_id IS NOT NULL;

-- Get children of a specific category (e.g., category id = 1)
-- SELECT * FROM categories WHERE parent_id = 1;

-- Get category with its parent name
-- SELECT c.id, c.name, c.parent_id, p.name as parent_name
-- FROM categories c
-- LEFT JOIN categories p ON c.parent_id = p.id;

-- Count children per category
-- SELECT parent_id, COUNT(*) as children_count
-- FROM categories
-- WHERE parent_id IS NOT NULL
-- GROUP BY parent_id;

