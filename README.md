# 📝 Todolist — Ứng dụng quản lý công việc

Ứng dụng quản lý công việc (todo list) full-stack gồm:

| Thành phần | Công nghệ | Thư mục |
|---|---|---|
| Backend | Spring Boot 4.1 (Java 21), Spring Data JPA, PostgreSQL | [`todolist-backend/`](todolist-backend) |
| Frontend | React 19 + TypeScript, Vite, Tailwind CSS v4 | [`todolist-frontend/`](todolist-frontend) |
| Database | PostgreSQL 17 (chạy bằng Docker) | `todolist-backend/docker-compose.yml` |

**Tính năng:** hiển thị danh sách công việc (có phân trang), thêm / sửa / xóa công việc, đánh dấu hoàn thành hoặc chưa hoàn thành, tìm kiếm theo từ khóa và lọc theo trạng thái.

---

## 1. Yêu cầu cài đặt trước

Máy của bạn cần có sẵn:

- **JDK 21** trở lên — kiểm tra bằng `java -version`
- **Docker Desktop** (để chạy PostgreSQL) — kiểm tra bằng `docker --version`
- **Node.js 20** trở lên kèm npm — kiểm tra bằng `node -v`

> Không cần cài Maven — dự án đã có sẵn Maven Wrapper (`mvnw`).

---

## 2. Khởi động nhanh (3 bước)

Mở terminal tại thư mục gốc của dự án, sau đó:

### Bước 1 — Khởi động database (PostgreSQL)

```bash
cd todolist-backend
docker compose up -d
```

Lần chạy đầu tiên, file [`init.sql`](todolist-backend/init.sql) sẽ **tự động tạo bảng và sinh sẵn 50 công việc mẫu** với dữ liệu ngẫu nhiên.

### Bước 2 — Chạy backend (cổng 8080)

Vẫn trong thư mục `todolist-backend`:

```bash
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

Đợi đến khi log hiện `Started TodolistApplication` là backend đã sẵn sàng.
Kiểm tra nhanh: mở http://localhost:8080/api/v1/tasks

### Bước 3 — Chạy frontend (cổng 5173)

Mở terminal mới tại thư mục gốc:

```bash
cd todolist-frontend
npm install
npm run dev
```

Mở trình duyệt tại **http://localhost:5173** — xong! 🎉

> Frontend đã cấu hình sẵn proxy `/api` → `http://localhost:8080` (trong `vite.config.ts`), nên không cần cấu hình CORS.

---

## 3. Cấu trúc dự án

```
todolist/
├── todolist-backend/
│   ├── src/main/java/com/thang/todolist/
│   │   ├── controller/      # REST API endpoints
│   │   ├── service/         # Nghiệp vụ (business logic)
│   │   ├── repository/      # Truy vấn dữ liệu (JPA + Specification)
│   │   ├── entity/          # Ánh xạ bảng database
│   │   ├── dto/             # Request / Response objects
│   │   ├── exception/       # AppException + Global error handler
│   │   └── common/          # Enum trạng thái, hằng số hệ thống
│   ├── docker-compose.yml   # PostgreSQL 17
│   └── init.sql             # Tạo bảng + sinh dữ liệu mẫu
└── todolist-frontend/
    └── src/
        ├── components/      # TaskCard, TaskModal, Pagination
        ├── api.ts           # Gọi API (fetch client)
        ├── types.ts         # Kiểu dữ liệu TypeScript
        └── App.tsx          # Màn hình chính
```

---

## 4. API chính

Tất cả response đều bọc trong envelope `ApiResult` (`data` / `pagination` / `error`).

| Method | Endpoint | Mô tả |
|---|---|---|
| `GET` | `/api/v1/tasks?keyword=&status=&page=0&size=10` | Danh sách + tìm kiếm + lọc + phân trang |
| `GET` | `/api/v1/tasks/{id}` | Xem chi tiết một công việc |
| `POST` | `/api/v1/tasks` | Tạo công việc mới |
| `PUT` | `/api/v1/tasks/{id}` | Sửa tên / mô tả |
| `PATCH` | `/api/v1/tasks/{id}` | Đổi trạng thái (`TODO` / `IN_PROGRESS` / `COMPLETED`) |
| `DELETE` | `/api/v1/tasks/{id}` | Xóa công việc |

Ví dụ tạo công việc:

```bash
curl -X POST http://localhost:8080/api/v1/tasks \
  -H "Content-Type: application/json" \
  -d '{"name": "Học Spring Boot", "description": "Hoàn thành todolist"}'
```

---

## 5. Cấu hình database

Thông số mặc định (khai báo trong `docker-compose.yml` và `application.yml`):

| Thông số | Giá trị |
|---|---|
| Host | `localhost:5432` |
| Database | `todolist` |
| Username | `todolist` |
| Password | `todolist` |

---

## 6. Xử lý sự cố thường gặp

| Vấn đề | Cách khắc phục |
|---|---|
| Backend báo `Connection to localhost:5432 refused` | Docker chưa chạy — mở Docker Desktop rồi chạy lại `docker compose up -d` trong `todolist-backend/` |
| Cổng 8080 hoặc 5173 đang bị chiếm | Tắt tiến trình đang dùng cổng đó, hoặc đổi cổng (`server.port` trong `application.yml` / `--port` cho Vite) |
| Muốn làm mới dữ liệu mẫu | `docker compose down -v` rồi `docker compose up -d` (xóa volume → `init.sql` chạy lại từ đầu) |
| Frontend báo "Cannot reach the server" | Backend chưa khởi động xong — đợi log `Started TodolistApplication` rồi bấm **Retry** |
