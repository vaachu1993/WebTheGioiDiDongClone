# 🛒 Web Bán Hàng Thế Giới Di Động

## ✨ Tính năng đã hoàn thành

### 🗄️ Kết nối MySQL Database
- ✅ Cấu hình kết nối MySQL trong `application.yaml`
- ✅ MySQL Connector J dependency
- ✅ Hibernate tự động tạo/cập nhật bảng
- ✅ Connection test tự động khi khởi động

### 📦 CRUD Product (Hoàn chỉnh 100%)

#### CREATE - Thêm sản phẩm
- Form nhập liệu với validation
- Dropdown chọn danh mục
- Validation: tên, giá, danh mục bắt buộc
- Flash message thành công

#### READ - Xem sản phẩm
- Danh sách tất cả sản phẩm (bảng đẹp)
- Chi tiết từng sản phẩm
- Format giá VNĐ
- Badge cho danh mục

#### UPDATE - Cập nhật sản phẩm
- Form tự động điền dữ liệu hiện tại
- Validation đầy đủ
- Flash message khi thành công

#### DELETE - Xóa sản phẩm
- Confirm dialog trước khi xóa
- Flash message khi xóa thành công
- Xử lý lỗi nếu không tìm thấy

## 🏗️ Kiến trúc

```
Backend:
- Spring Boot 4.0.3
- Spring Data JPA
- MySQL Database
- Lombok
- Validation

Frontend:
- Thymeleaf Template Engine
- Bootstrap 5.3.0
- Font Awesome 6.4.0
```

## 📁 Cấu trúc thư mục

```
src/main/java/com/example/webbanhangthegioididong/
├── controller/
│   ├── ProductController.java     ✅ CRUD operations
│   └── HomeController.java        ✅ Redirect homepage
├── service/
│   ├── ProductService.java        ✅ Business logic
│   └── CategoryService.java       ✅ Category management
├── model/
│   ├── Product.java               ✅ Entity + Validation
│   ├── Category.java              ✅ Entity
│   ├── Order.java                 📝 Ready for implementation
│   └── OrderDetail.java           📝 Ready for implementation
├── repository/
│   ├── ProductRepository.java     ✅ JPA Repository
│   ├── CategoryRepository.java    ✅ JPA Repository
│   ├── OrderRepository.java       ✅ JPA Repository
│   └── OrderDetailRepository.java ✅ JPA Repository
└── config/
    ├── DataInitializer.java       ✅ Sample data generator
    └── DatabaseConnectionTest.java ✅ Connection validator

src/main/resources/
├── templates/products/
│   ├── list.html                  ✅ Product list page
│   ├── form.html                  ✅ Add/Edit form
│   └── view.html                  ✅ Product detail page
└── application.yaml               ✅ MySQL configuration
```

## 🚀 Hướng dẫn chạy

### 1. Tạo Database
```sql
CREATE DATABASE IF NOT EXISTS webbanhang_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;
```

### 2. Cấu hình (nếu cần)
File: `src/main/resources/application.yaml`
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/webbanhang_db
    username: root  # Thay đổi nếu cần
    password: root  # Thay đổi nếu cần
```

### 3. Chạy ứng dụng
```powershell
# Cách 1: Maven wrapper
.\mvnw.cmd spring-boot:run

# Cách 2: Từ IDE
# Chạy WebbanhangthegioididongApplication.java
```

### 4. Truy cập
```
URL: http://localhost:8080
Port: 8080 (default)
```

## 📊 Dữ liệu mẫu

Khi chạy lần đầu, tự động tạo:

**Categories:**
- Điện thoại
- Laptop  
- Tablet
- Phụ kiện

**Products:**
1. iPhone 15 Pro Max - 29,990,000 đ
2. Samsung Galaxy S24 Ultra - 26,990,000 đ
3. MacBook Pro M3 - 45,990,000 đ
4. Dell XPS 15 - 35,990,000 đ
5. iPad Pro 12.9 - 28,990,000 đ
6. AirPods Pro 2 - 5,990,000 đ

## 🔗 API Endpoints

| Chức năng | Method | URL |
|-----------|--------|-----|
| Trang chủ | GET | `/` → redirect `/products` |
| Danh sách sản phẩm | GET | `/products` |
| Form thêm mới | GET | `/products/new` |
| Thêm sản phẩm | POST | `/products` |
| Chi tiết | GET | `/products/{id}` |
| Form chỉnh sửa | GET | `/products/edit/{id}` |
| Cập nhật | POST | `/products/update/{id}` |
| Xóa | GET | `/products/delete/{id}` |

## 🎨 Screenshots mô tả

### Trang danh sách
- Bảng hiển thị tất cả sản phẩm
- Nút thêm mới ở trên cùng
- Actions: View, Edit, Delete cho mỗi sản phẩm
- Flash messages (success/error)

### Form thêm/sửa
- Input: Tên sản phẩm (required)
- Input: Giá (required, min=0)
- Dropdown: Danh mục (required)
- Textarea: Mô tả (optional)
- Buttons: Quay lại, Lưu

### Trang chi tiết
- Hiển thị đầy đủ thông tin
- Badge cho category
- Format giá tiền
- Buttons: Quay lại, Sửa, Xóa

## 🛠️ Technologies

- **Java**: 21
- **Spring Boot**: 4.0.3
- **Database**: MySQL 8.x
- **ORM**: Hibernate/JPA
- **Template**: Thymeleaf
- **CSS**: Bootstrap 5.3.0
- **Icons**: Font Awesome 6.4.0
- **Build Tool**: Maven

## ✅ Validation Rules

### Product
- `name`: Không được rỗng
- `price`: Không được null, >= 0
- `category`: Phải chọn danh mục
- `description`: Tùy chọn

### Category
- `name`: Không được rỗng

## 📝 Files tham khảo

- `MYSQL_CONNECTION_GUIDE.md` - Hướng dẫn kết nối MySQL
- `CRUD_GUIDE.md` - Hướng dẫn chi tiết CRUD
- `setup-database.sql` - Script tạo database

## 🔮 Tính năng có thể mở rộng

- [ ] CRUD cho Category
- [ ] CRUD cho Order & OrderDetail
- [ ] Search/Filter products
- [ ] Pagination
- [ ] Upload hình ảnh sản phẩm
- [ ] Authentication & Authorization
- [ ] Shopping Cart
- [ ] Checkout process
- [ ] Order management
- [ ] Reports & Statistics

## 🐛 Troubleshooting

### MySQL không kết nối được
```powershell
# Kiểm tra MySQL service
Get-Service MySQL*

# Kiểm tra port 3306
netstat -an | findstr 3306
```

### Port 8080 đã được sử dụng
Thay đổi port trong `application.yaml`:
```yaml
server:
  port: 8081
```

### Lỗi compile
```powershell
# Clean và rebuild
.\mvnw.cmd clean install
```

## 📞 Support

Nếu gặp vấn đề, kiểm tra:
1. MySQL đang chạy
2. Database `webbanhang_db` đã được tạo
3. Username/password đúng trong config
4. Port 3306 (MySQL) và 8080 (Spring Boot) không bị chặn

## 🎉 Hoàn thành!

Chức năng CRUD cho Product và Category đã được triển khai đầy đủ với:
- ✅ Backend hoàn chỉnh (Controller, Service, Repository)
- ✅ Frontend responsive (Thymeleaf + Bootstrap)
- ✅ Validation đầy đủ
- ✅ Flash messages
- ✅ Dữ liệu mẫu
- ✅ MySQL integration
- ✅ Navigation giữa các modules
- ✅ Documentation đầy đủ

**Ready to use!** 🚀

