# Hướng dẫn kiểm tra nhanh dự án `springboot-category-api` (Mục 2 + Mục 3 + Mục 4)

Tài liệu này giúp kiểm tra nhanh toàn bộ chức năng đã triển khai trong project:
- **Mục 2:** RESTful API CRUD Category + Upload file (`StorageService`).
- **Mục 3:** Cấu hình Swagger 3 (OpenAPI 3) trên Spring Boot 3.
- **Mục 4:** Giao diện Web Bootstrap 5 + jQuery AJAX gọi RESTful API cho cả **Category** và **Product** (bài tập thêm).

---

## 1. Kiểm tra nhanh bằng Maven Test (không cần bật server)

Chạy lệnh sau tại thư mục project:

```bash
cd /home/truong/Documents/workspace-spring-tools-for-eclipse-5.4.0.RELEASE/springboot-category-api
mvn clean test
```

**Kết quả mong đợi:** `Tests run: 2, Failures: 0, Errors: 0` và `BUILD SUCCESS`.  
Bộ test tự động kiểm tra:
- CRUD `Category` (`/api/category`, `/addCategory`, `/getCategory`, `/updateCategory`, `/deleteCategory`) + upload & đọc ảnh icon.
- CRUD `Product` (`/api/product`, `/addProduct`, `/updateProduct`, `/deleteProduct`) + upload & đọc ảnh sản phẩm.
- Trang giao diện AJAX (`/admin/categories/ajax`, `/admin/products/ajax`).
- Tài liệu OpenAPI Swagger 3 (`/v3/api-docs`).

---

## 2. Chạy ứng dụng thực tế (kết nối MySQL)

Đảm bảo MySQL đang chạy ở `localhost:3306` (user `root` / pass `123456` — DB `springboot_category_api_db` sẽ tự động được tạo).

```bash
cd /home/truong/Documents/workspace-spring-tools-for-eclipse-5.4.0.RELEASE/springboot-category-api
mvn spring-boot:run
```

Khi thấy dòng `Started SpringbootCategoryApiApplication` và `uploads` trong log là server đã sẵn sàng ở cổng **8082**.

---

## 3. Danh sách URL cần kiểm tra trên trình duyệt

| Chức năng | Đường dẫn | Kỳ vọng |
|---|---|---|
| Trang chủ (tự chuyển hướng) | http://localhost:8082/ | Chuyển sang trang Category AJAX |
| **Category CRUD bằng AJAX (Mục 4)** | http://localhost:8082/admin/categories/ajax | Hiển thị bảng Category, nút **Thêm Category Ajax**, nút **Sửa** / **Xóa** hoạt động không reload trang |
| **Product CRUD bằng AJAX (Bài tập thêm)** | http://localhost:8082/admin/products/ajax | Hiển thị bảng Product, chọn Category trong dropdown, thêm/sửa/xóa kèm upload ảnh |
| **Swagger 3 UI (Mục 3)** | http://localhost:8082/swagger-ui.html | Hiển thị đầy đủ `category-api-controller` và `product-api-controller` |
| OpenAPI JSON | http://localhost:8082/v3/api-docs | Trả về JSON đặc tả OpenAPI 3 |

---

## 4. Checklist kiểm tra thao tác trên giao diện AJAX

### A. Trang Category (`/admin/categories/ajax`)
- [ ] Nhấn **Thêm Category Ajax** → nhập tên (ví dụ: `Quần Áo Trẻ em`), chọn 1 file ảnh → nhấn **Add** → dòng mới xuất hiện ngay kèm ảnh thumbnail.
- [ ] Thử thêm lại cùng tên → hiện thông báo lỗi `Category đã tồn tại trong hệ thống`.
- [ ] Nhấn nút **Sửa** (màu vàng) → đổi tên (không cần chọn lại ảnh) → nhấn **Cập nhật** → tên đổi mới nhưng ảnh cũ vẫn được giữ nguyên.
- [ ] Nhấn nút **Xóa** (màu đỏ) → xác nhận → dòng bị xóa khỏi bảng và DB.

### B. Trang Product (`/admin/products/ajax`)
- [ ] Tạo ít nhất 1 Category trước.
- [ ] Nhấn **Thêm Product Ajax** → điền tên sản phẩm, chọn Category, giá, giảm giá, số lượng, mô tả, ảnh → nhấn **Thêm** → sản phẩm hiển thị trong bảng.
- [ ] Nhấn nút **Sửa** → thay đổi giá/tên → nhấn **Cập nhật** → bảng cập nhật lại dữ liệu mới.
- [ ] Nhấn nút **Xóa** → xác nhận → sản phẩm bị xóa.

---

## 5. Kiểm tra nhanh REST API bằng `curl` (tùy chọn)

```bash
# 1. Lấy danh sách Category
curl -s http://localhost:8082/api/category | jq .

# 2. Thêm Category mới (không kèm file)
curl -s -X POST http://localhost:8082/api/category/addCategory \
  -F "categoryName=Thời trang Nam" | jq .

# 3. Lấy Category theo ID (thay 1 bằng ID thực tế)
curl -s -X POST "http://localhost:8082/api/category/getCategory?id=1" | jq .

# 4. Cập nhật Category
curl -s -X PUT http://localhost:8082/api/category/updateCategory \
  -F "categoryId=1" \
  -F "categoryName=Thời trang Nam 2026" | jq .

# 5. Xóa Category
curl -s -X DELETE "http://localhost:8082/api/category/deleteCategory?categoryId=1" | jq .
```

---

## 6. Ghi chú cấu hình nhanh nếu cần đổi
- **Đổi cổng hoặc thông tin MySQL:** sửa trong `src/main/resources/application.properties`.
- **Thư mục lưu file upload:** mặc định tại `uploads/` ngay trong thư mục gốc của project (`storage.location=uploads`).
