# Ví dụ 1 — Spring Boot 4.1.1 + Spring Security 7 + MapStruct + Thymeleaf (Không dùng Layout Dialect)

> **Môn học:** Lập trình Web (WEBPR330479) — Spring Security 7  
> **Đề bài:** Cho bảng `User`, `Role`, xây dựng chức năng đăng nhập bằng Email, hiển thị thông tin người dùng tại `header.html`. Sử dụng Spring Boot 4, Spring Security, MapStruct, Thymeleaf, tổ chức layout **không dùng Layout Dialect**.

---

## 1. Đối chiếu đầy đủ yêu cầu đề bài

| Yêu cầu đề bài | Cách triển khai trong project | Vị trí mã nguồn |
| :--- | :--- | :--- |
| **Spring Boot 4 + Spring Security 7** | `spring-boot-starter-parent:4.1.1`, `SecurityFilterChain`, `@EnableMethodSecurity`, `BCryptPasswordEncoder` | `pom.xml`, `SecurityConfig.java` |
| **Bảng `Role` & `User`** | Quan hệ `1 Role - n User`, email duy nhất, mật khẩu mã hóa BCrypt, cột `nvarchar` hỗ trợ tiếng Việt | `entity/Role.java`, `entity/User.java` |
| **Đăng nhập bằng Email** | `usernameParameter("email")`, `CustomUserDetailsService` tải user kèm role qua `JOIN FETCH` (không phân biệt hoa/thường) | `SecurityConfig.java`, `CustomUserDetailsService.java` |
| **Hiển thị thông tin user ở `header.html`** | `thymeleaf-extras-springsecurity6` (`sec:authorize`, `sec:authentication="name"`), badge vai trò + form Logout có CSRF token | `templates/fragments/header.html` |
| **MapStruct (Entity ↔ DTO)** | `UserMapper` chuyển đổi 2 chiều `User` ↔ `UserDTO`, được gọi thực tế trong `UserServiceImpl` cho Home, Profile và Admin Dashboard | `mapper/UserMapper.java`, `service/impl/UserServiceImpl.java` |
| **Thymeleaf không dùng Layout Dialect** | Không khai báo `thymeleaf-layout-dialect`; tái sử dụng `head`, `header`, `footer` thuần bằng `th:fragment` & `th:replace` | `templates/layouts/layout.html`, `templates/fragments/header.html` |
| **Biến môi trường `.env` + SQL Server** | Nạp `optional:file:.env[.properties]`, kèm `.env.example`, `.gitignore` chặn `.env`, và profile `h2` chạy nhanh để test | `application.properties`, `.env.example`, `application-h2.properties` |

---

## 2. Kiến trúc & Luồng hoạt động

```text
Browser ──► Spring Security FilterChain (UTF-8 Filter → FormLogin / CSRF / Authorization)
                │
                ├─ POST /login (email, password)
                │     └──► CustomUserDetailsService ──► UserRepository.findByEmailWithRole()
                │                                           │
                │            ┌── ROLE_ADMIN ──► Redirect /dashboard
                │            ├── ROLE_USER  ──► Redirect /
                │            ├── Disabled   ──► Redirect /login?disabled=true
                │            └── Sai thông tin ► Redirect /login?error=true
                │
                ├─ GET / , /profile , /dashboard
                │     └──► Controller ──► UserService ──► UserMapper (MapStruct) ──► Thymeleaf View
                │                                                                       └── th:replace (No Layout Dialect)
                └─ POST /logout (CSRF)
                      └──► Hủy Session + Xóa JSESSIONID ──► Redirect /login?logout=true
```

### Các cải tiến so với tài liệu mẫu gốc
1. **Loại bỏ lỗi biên dịch từ mã mẫu gốc:** Gỡ bỏ tham chiếu `Product`, `AuthService`, `CategoryRepository` chưa tồn tại ở Ví dụ 1; bổ sung import `@Size` cho `LoginDTO`.
2. **Khắc phục lỗi 403 oan sau khi đăng nhập:** Dùng `AuthenticationSuccessHandler` điều hướng theo vai trò (`ADMIN` → `/dashboard`, `USER` → `/`) và bổ sung đầy đủ `HomeController`, `DashboardController`, trang 403 `/access-denied`.
3. **Tránh `StackOverflowError` trên JPA Entity:** Dùng `@Getter/@Setter` + `@ToString(exclude = ...)` thay cho `@Data` ở quan hệ 2 chiều `Role` ↔ `User`.
4. **Chuẩn hóa tên file chữ thường:** Đảm bảo tương thích tuyệt đối trên hệ điều hành Linux (case-sensitive).

---

## 3. Cấu trúc thư mục

```text
vidu1/
├── pom.xml
├── .env.example
├── .gitignore
├── README.md
└── src/
    ├── main/
    │   ├── java/vn/iotstar/
    │   │   ├── Springboot18Application.java
    │   │   ├── config/
    │   │   │   ├── DataInitializer.java       # Seed roles & 3 tài khoản demo
    │   │   │   ├── EncodingConfig.java        # Bộ lọc UTF-8 toàn cục
    │   │   │   └── SecurityConfig.java        # Cấu hình Spring Security 7
    │   │   ├── controller/
    │   │   │   ├── AuthController.java        # GET /login, GET /access-denied
    │   │   │   ├── HomeController.java        # GET /, GET /profile
    │   │   │   └── DashboardController.java   # GET /dashboard (ROLE_ADMIN)
    │   │   ├── dto/
    │   │   │   ├── LoginDTO.java
    │   │   │   └── UserDTO.java
    │   │   ├── entity/
    │   │   │   ├── Role.java
    │   │   │   └── User.java
    │   │   ├── mapper/
    │   │   │   └── UserMapper.java            # MapStruct Entity <-> DTO
    │   │   ├── repository/
    │   │   │   ├── RoleRepository.java
    │   │   │   └── UserRepository.java
    │   │   ├── security/
    │   │   │   └── CustomUserDetailsService.java
    │   │   └── service/
    │   │       ├── UserService.java
    │   │       └── impl/UserServiceImpl.java
    │   └── resources/
    │       ├── application.properties         # Cấu hình SQL Server + .env
    │       ├── application-h2.properties      # Profile H2 chạy nhanh không cần DB ngoài
    │       ├── static/css/app.css
    │       └── templates/
    │           ├── auth/login.html
    │           ├── error/access-denied.html
    │           ├── fragments/header.html
    │           ├── layouts/layout.html
    │           ├── dashboard.html
    │           ├── home.html
    │           └── profile.html
    └── test/java/vn/iotstar/
        ├── mapper/UserMapperTest.java
        └── SecurityFlowIntegrationTest.java
```

---

## 4. Hướng dẫn cài đặt & chạy ứng dụng

### Yêu cầu môi trường
- **JDK 21+** (`java -version`)
- **Maven 3.8+** (`mvn -version`)
- **SQL Server** (hoặc chạy nhanh bằng profile `h2`)

### Cách 1: Chạy với SQL Server (chuẩn đề bài)
1. Tạo database `webst4` trên SQL Server.
2. Sao chép file `.env.example` thành `.env` và điền thông tin kết nối:
   ```bash
   cp .env.example .env
   ```
3. Khởi chạy ứng dụng:
   ```bash
   mvn spring-boot:run
   ```

### Cách 2: Chạy nhanh với H2 In-Memory (không cần cấu hình DB)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Truy cập: **http://localhost:8080**

---

## 5. Tài khoản mẫu (tự động khởi tạo bởi `DataInitializer`)

| Vai trò | Email đăng nhập | Mật khẩu | Trạng thái | Kết quả mong đợi |
| :--- | :--- | :--- | :--- | :--- |
| `ADMIN` | `trungnh@hcmute.edu.vn` | `123456` | Active | Redirect `/dashboard`, xem danh sách user, header hiện email + badge `ADMIN` |
| `USER` | `user@iotstar.vn` | `123456` | Active | Redirect `/`, xem được `/profile`, vào `/dashboard` bị chặn 403 (`/access-denied`) |
| `USER` | `locked@iotstar.vn` | `123456` | Disabled | Bị từ chối đăng nhập với thông báo tài khoản đang bị khóa |

---

## 6. Kiểm thử tự động

Chạy toàn bộ unit test (MapStruct) và integration test (Spring Security + MockMvc):

```bash
mvn test
```
