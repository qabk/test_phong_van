<!-- Yêu cầu phát triển RESTful API quản lý User bằng Spring Boot

1. Mục tiêu
Xây dựng một RESTful API cho phép thực hiện các thao tác quản lý thông tin người dùng (User) bao gồm: tạo mới, xem chi tiết, cập nhật, xóa và tìm kiếm danh sách. API được phát triển bằng Spring Boot, tuân thủ chuẩn REST, trả về dữ liệu dạng JSON.
2. Thực thể (Entity)
User gồm các trường cơ bản:
• id (Long, auto increment, khóa chính)
• username (String, unique, không rỗng)
• email (String, unique, định dạng email hợp lệ)
• fullName (String, không rỗng)
• password (String, được mã hóa, không trả về trong response)
• phoneNumber (String, optional)
• createdAt (Datetime, auto-generate)
• updatedAt (Datetime, auto-update)
3. Các API chính
- Tạo mới User
- Lấy danh sách User (phân trang & tìm kiếm)
- Lấy thông tin chi tiết User
- Cập nhật User
- Xóa User
  -->

  # Requirements
  
  ## 1. Yêu cầu chức năng
  - xây dựng chức năng quản lí học sinh
  - CRUD thêm sửa xóa
  - REST. JSON
  - Lấy danh sách User (phân trang & tìm kiếm)
  - Lấy thông tin chi tiết User

  ## Yêu cầu phi chức năng
  - hệ thống lưu trữ user có thể mở rộng được
  - password: salt
  - db: h2

## Bổ sung
- update : patch api
- update chia làm 2, update info, update password
- update password cần đúng old password new password
- log request with body (k log password)
- viết áp dụng DDD (tương đối thôi), các controller --> service --> repository gọi qua interface của nhau


 