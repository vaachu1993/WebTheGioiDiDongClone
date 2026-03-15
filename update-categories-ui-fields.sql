-- Migration script to add UI fields for category management
-- Run this script to add slug, icon, level, badge, sort_order columns

USE webbanhang_db;

-- Add slug column for SEO-friendly URLs
ALTER TABLE categories
ADD COLUMN IF NOT EXISTS slug VARCHAR(255) DEFAULT NULL;

-- Add icon column for FontAwesome icon classes
ALTER TABLE categories
ADD COLUMN IF NOT EXISTS icon VARCHAR(100) DEFAULT NULL;

-- Add level column (1=parent, 2=child, etc.)
ALTER TABLE categories
ADD COLUMN IF NOT EXISTS level INT DEFAULT 1;

-- Add badge column for special labels (Hot, New, etc.)
ALTER TABLE categories
ADD COLUMN IF NOT EXISTS badge VARCHAR(50) DEFAULT NULL;

-- Add sort_order column for custom ordering
ALTER TABLE categories
ADD COLUMN IF NOT EXISTS sort_order INT DEFAULT 0;

-- Add indexes for better performance
CREATE INDEX IF NOT EXISTS idx_slug ON categories(slug);
CREATE INDEX IF NOT EXISTS idx_level ON categories(level);
CREATE INDEX IF NOT EXISTS idx_sort_order ON categories(sort_order);

-- Verify changes
DESCRIBE categories;

-- Update existing categories with default values
UPDATE categories SET level = 1 WHERE parent_id IS NULL AND level IS NULL;
UPDATE categories SET level = 2 WHERE parent_id IS NOT NULL AND level IS NULL;
UPDATE categories SET sort_order = 0 WHERE sort_order IS NULL;

-- Show sample data
SELECT id, name, slug, parent_id, icon, image_url, level, badge, sort_order
FROM categories
LIMIT 10;

-- Sample queries:

-- Get all parent categories with children count
-- SELECT c.id, c.name, c.slug, c.icon, c.level, c.badge, c.sort_order,
--        COUNT(ch.id) as children_count
-- FROM categories c
-- LEFT JOIN categories ch ON ch.parent_id = c.id
-- WHERE c.parent_id IS NULL
-- GROUP BY c.id
-- ORDER BY c.sort_order, c.name;

-- Get category hierarchy
-- SELECT
--     CASE WHEN c.parent_id IS NULL THEN c.name ELSE CONCAT('  └─ ', c.name) END as hierarchy,
--     c.slug,
--     c.level,
--     c.icon,
--     c.badge,
--     c.sort_order
-- FROM categories c
-- ORDER BY COALESCE(c.parent_id, c.id), c.sort_order, c.name;

