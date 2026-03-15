-- Script để thêm các cột khuyến mãi vào bảng products
-- Run this script in MySQL Workbench or command line

USE webbanhang_db;

-- Thêm cột is_promotion
ALTER TABLE products
ADD COLUMN IF NOT EXISTS is_promotion BOOLEAN DEFAULT FALSE;

-- Thêm cột promotion_percent
ALTER TABLE products
ADD COLUMN IF NOT EXISTS promotion_percent INT DEFAULT 0;

-- Thêm constraint để đảm bảo promotion_percent từ 0 đến 100
ALTER TABLE products
ADD CONSTRAINT check_promotion_percent
CHECK (promotion_percent >= 0 AND promotion_percent <= 100);

-- Hiển thị cấu trúc bảng sau khi cập nhật
DESCRIBE products;

-- Kiểm tra dữ liệu
SELECT * FROM products;

