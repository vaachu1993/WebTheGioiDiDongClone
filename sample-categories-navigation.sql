-- Sample data for dynamic category navigation testing
-- This creates a 3-level hierarchy with icons, images, badges, and sorting

USE webbanhang;

-- Clear existing categories (optional - comment out if you want to keep existing data)
-- DELETE FROM categories;
-- ALTER TABLE categories AUTO_INCREMENT = 1;

-- ========================================
-- LEVEL 1 CATEGORIES (Navbar)
-- ========================================

INSERT INTO categories (name, slug, parent_id, icon, image_url, level, badge, sort_order)
VALUES
('Điện thoại', 'dien-thoai', NULL, 'fas fa-mobile-alt', NULL, 1, NULL, 0),
('Laptop', 'laptop', NULL, 'fas fa-laptop', NULL, 1, NULL, 1),
('Phụ kiện', 'phu-kien', NULL, 'fas fa-plug', NULL, 1, 'Hot', 2),
('Smartwatch', 'smartwatch', NULL, 'fas fa-clock', NULL, 1, NULL, 3),
('Đồng hồ', 'dong-ho', NULL, 'fas fa-watch', NULL, 1, NULL, 4),
('Tablet', 'tablet', NULL, 'fas fa-tablet-alt', NULL, 1, NULL, 5),
('Máy cũ, Thu cũ', 'may-cu-thu-cu', NULL, 'fas fa-recycle', NULL, 1, NULL, 6),
('Màn hình, Máy in', 'man-hinh-may-in', NULL, 'fas fa-desktop', NULL, 1, NULL, 7),
('Sim, Thẻ cào', 'sim-the-cao', NULL, 'fas fa-sim-card', NULL, 1, NULL, 8);

-- ========================================
-- LEVEL 2 CATEGORIES (Dropdown Groups)
-- ========================================

-- Under "Phụ kiện" (ID = 3)
INSERT INTO categories (name, slug, parent_id, icon, image_url, level, badge, sort_order)
VALUES
('Phụ kiện di động', 'phu-kien-di-dong', 3, NULL, NULL, 2, NULL, 0),
('Phụ kiện laptop, PC', 'phu-kien-laptop-pc', 3, NULL, NULL, 2, NULL, 1),
('Thiết bị âm thanh', 'thiet-bi-am-thanh', 3, NULL, NULL, 2, NULL, 2),
('Camera', 'camera', 3, NULL, NULL, 2, 'Hot', 3);

-- Under "Máy cũ, Thu cũ" (ID = 7)
INSERT INTO categories (name, slug, parent_id, icon, image_url, level, badge, sort_order)
VALUES
('Máy cũ, Thu cũ', 'may-cu-thu-cu-group', 7, NULL, NULL, 2, NULL, 0);

-- Under "Màn hình, Máy in" (ID = 8)
INSERT INTO categories (name, slug, parent_id, icon, image_url, level, badge, sort_order)
VALUES
('PC, Màn hình', 'pc-man-hinh', 8, NULL, NULL, 2, NULL, 0),
('Linh kiện PC', 'linh-kien-pc', 8, NULL, NULL, 2, NULL, 1),
('Máy in', 'may-in-group', 8, NULL, NULL, 2, NULL, 2),
('USB, Ổ cứng', 'usb-o-cung', 8, NULL, NULL, 2, NULL, 3);

-- Under "Sim, Thẻ cào" (ID = 9)
INSERT INTO categories (name, slug, parent_id, icon, image_url, level, badge, sort_order)
VALUES
('Tiện ích thanh toán', 'tien-ich-thanh-toan', 9, NULL, NULL, 2, NULL, 0),
('Bảo hành - Bảo hiểm', 'bao-hanh-bao-hiem', 9, NULL, NULL, 2, NULL, 1),
('Tiện ích viễn thông', 'tien-ich-vien-thong', 9, NULL, NULL, 2, NULL, 2),
('Tiện ích khác', 'tien-ich-khac', 9, NULL, NULL, 2, NULL, 3);

-- ========================================
-- LEVEL 3 CATEGORIES (Dropdown Items)
-- ========================================

-- Under "Phụ kiện di động" (ID = 10)
INSERT INTO categories (name, slug, parent_id, icon, image_url, level, badge, sort_order)
VALUES
('Sạc dự phòng', 'sac-du-phong', 10, NULL, NULL, 3, NULL, 0),
('Sạc, cáp', 'sac-cap', 10, NULL, NULL, 3, NULL, 1),
('Ốp lưng điện thoại', 'op-lung-dien-thoai', 10, NULL, NULL, 3, 'Hot', 2),
('Miếng dán', 'mieng-dan', 10, NULL, NULL, 3, NULL, 3),
('Miếng dán Camera', 'mieng-dan-camera', 10, NULL, NULL, 3, NULL, 4),
('Túi đựng AirPods', 'tui-dung-airpods', 10, NULL, NULL, 3, NULL, 5),
('AirTag', 'airtag', 10, NULL, NULL, 3, 'New', 6);

-- Under "Phụ kiện laptop, PC" (ID = 11)
INSERT INTO categories (name, slug, parent_id, icon, image_url, level, badge, sort_order)
VALUES
('Hub, cáp chuyển đổi', 'hub-cap-chuyen-doi', 11, NULL, NULL, 3, NULL, 0),
('Chuột máy tính', 'chuot-may-tinh', 11, NULL, NULL, 3, NULL, 1),
('Bàn phím', 'ban-phim', 11, NULL, NULL, 3, NULL, 2),
('Router - Thiết bị mạng', 'router-thiet-bi-mang', 11, NULL, NULL, 3, NULL, 3),
('Balo, túi chống sốc', 'balo-tui-chong-soc', 11, NULL, NULL, 3, 'New', 4);

-- Under "Thiết bị âm thanh" (ID = 12)
INSERT INTO categories (name, slug, parent_id, icon, image_url, level, badge, sort_order)
VALUES
('Tai nghe Bluetooth', 'tai-nghe-bluetooth', 12, NULL, NULL, 3, 'New', 0),
('Tai nghe dây', 'tai-nghe-day', 12, NULL, NULL, 3, NULL, 1),
('Tai nghe chụp tai', 'tai-nghe-chup-tai', 12, NULL, NULL, 3, NULL, 2),
('Tai nghe thể thao', 'tai-nghe-the-thao', 12, NULL, NULL, 3, NULL, 3),
('Loa', 'loa', 12, NULL, NULL, 3, 'Hot', 4),
('Micro', 'micro', 12, NULL, NULL, 3, NULL, 5);

-- Under "Camera" (ID = 13)
INSERT INTO categories (name, slug, parent_id, icon, image_url, level, badge, sort_order)
VALUES
('Camera Giám Sát', 'camera-giam-sat', 13, NULL, NULL, 3, 'Hot', 0),
('Camera trong nhà', 'camera-trong-nha', 13, NULL, NULL, 3, NULL, 1),
('Camera ngoài trời', 'camera-ngoai-troi', 13, NULL, NULL, 3, NULL, 2),
('Camera hành trình', 'camera-hanh-trinh', 13, NULL, NULL, 3, 'Hot', 3),
('Camera Năng Lượng mặt trời', 'camera-nang-luong-mat-troi', 13, NULL, NULL, 3, NULL, 4),
('Camera 4G', 'camera-4g', 13, NULL, NULL, 3, NULL, 5);

-- Under "PC, Màn hình" (ID = 16)
INSERT INTO categories (name, slug, parent_id, icon, image_url, level, badge, sort_order)
VALUES
('Máy tính để bàn', 'may-tinh-de-ban', 16, NULL, NULL, 3, NULL, 0),
('PC văn phòng', 'pc-van-phong', 16, NULL, NULL, 3, NULL, 1),
('PC Gaming', 'pc-gaming', 16, NULL, NULL, 3, NULL, 2),
('Màn hình máy tính', 'man-hinh-may-tinh', 16, NULL, NULL, 3, NULL, 3),
('Màn hình Gaming', 'man-hinh-gaming', 16, NULL, NULL, 3, NULL, 4);

-- Verify the tree structure
SELECT
    c1.id AS L1_ID,
    c1.name AS L1_Name,
    c1.sort_order AS L1_Sort,
    c2.id AS L2_ID,
    c2.name AS L2_Name,
    c2.sort_order AS L2_Sort,
    c3.id AS L3_ID,
    c3.name AS L3_Name,
    c3.badge AS L3_Badge,
    c3.sort_order AS L3_Sort
FROM categories c1
LEFT JOIN categories c2 ON c2.parent_id = c1.id
LEFT JOIN categories c3 ON c3.parent_id = c2.id
WHERE c1.parent_id IS NULL
ORDER BY c1.sort_order, c2.sort_order, c3.sort_order;

-- Count categories by level
SELECT level, COUNT(*) as count
FROM categories
GROUP BY level
ORDER BY level;

-- Expected result:
-- Level 1: 9 categories (navbar)
-- Level 2: ~13 categories (groups)
-- Level 3: ~30+ categories (items)

