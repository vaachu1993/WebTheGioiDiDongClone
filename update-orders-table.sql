-- Script để cập nhật bảng orders với các trường mới
-- Chạy script này nếu bảng orders đã tồn tại nhưng thiếu các trường

USE webbanhang;

-- Kiểm tra và thêm trường phone nếu chưa có
ALTER TABLE orders
ADD COLUMN IF NOT EXISTS phone VARCHAR(20) AFTER customer_name;

-- Kiểm tra và thêm trường total_amount nếu chưa có
ALTER TABLE orders
ADD COLUMN IF NOT EXISTS total_amount DOUBLE AFTER phone;

-- Kiểm tra và thêm trường order_date nếu chưa có
ALTER TABLE orders
ADD COLUMN IF NOT EXISTS order_date DATETIME DEFAULT CURRENT_TIMESTAMP AFTER total_amount;

-- Hiển thị cấu trúc bảng orders sau khi cập nhật
DESCRIBE orders;

-- Hiển thị cấu trúc bảng order_details
DESCRIBE order_details;

-- Xem dữ liệu orders (nếu có)
SELECT * FROM orders;

-- Xem dữ liệu order_details với thông tin sản phẩm (nếu có)
SELECT
    od.id,
    o.customer_name,
    p.name as product_name,
    od.quantity,
    p.price,
    (od.quantity * p.price) as subtotal,
    o.order_date
FROM order_details od
JOIN orders o ON od.order_id = o.id
JOIN products p ON od.product_id = p.id
ORDER BY o.order_date DESC;

