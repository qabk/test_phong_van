# Session Notes — Student Management API

## Date: 2026-05-22

---

## Project Overview

Spring Boot RESTful API for student management (CRUD + pagination + search).
Source: `requirements.md`

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.3.x |
| Build | Maven |
| Persistence | Spring Data JPA + Hibernate |
| Database | H2 (in-memory) |
| Password | BCrypt (Spring Security Crypto) |
| Validation | Jakarta Bean Validation |
| API Docs | SpringDoc OpenAPI 3 (Swagger UI) |
| Mapping | MapStruct |
| Boilerplate | Lombok |

---

## Module / Package Structure

```
com.example.studentmanagement
├── config/
│   ├── OpenApiConfig.java           # Swagger/OpenAPI bean config
│   └── PasswordEncoderConfig.java   # BCryptPasswordEncoder bean
├── controller/
│   └── StudentController.java
├── dto/
│   ├── request/
│   │   ├── CreateStudentRequest.java
│   │   ├── UpdateStudentInfoRequest.java
│   │   └── UpdateStudentPasswordRequest.java
│   └── response/
│       ├── StudentResponse.java
│       └── PagedResponse.java
├── entity/
│   └── Student.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   └── DuplicateResourceException.java
├── filter/
│   └── RequestLoggingFilter.java    # Logs method, path, body; masks password fields
├── mapper/
│   └── StudentMapper.java           # MapStruct: Student <-> DTOs
├── repository/
│   ├── StudentRepository.java       # Interface (JPA)
│   └── StudentRepositoryCustom.java # Interface for dynamic search queries
└── service/
    ├── StudentService.java          # Interface (DDD boundary)
    └── impl/
        └── StudentServiceImpl.java
```

**DDD layering rule:** Controller depends only on `StudentService` (interface). `StudentServiceImpl` depends only on `StudentRepository` (interface). No cross-layer direct class references.

---

## API Endpoints (v1.1.0)

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/v1/students` | Create student |
| `GET` | `/api/v1/students` | List + search (paginated) |
| `GET` | `/api/v1/students/{id}` | Get by ID |
| `PATCH` | `/api/v1/students/{id}/info` | Update profile info (email, fullName, phoneNumber) |
| `PATCH` | `/api/v1/students/{id}/password` | Update password (requires oldPassword + newPassword) |
| `DELETE` | `/api/v1/students/{id}` | Delete student |

---

## Key Design Decisions

- **Password storage:** BCrypt with auto-generated salt. Never returned in any response.
- **Split update:** `PATCH /info` handles safe fields; `PATCH /password` is a separate privileged operation requiring current password verification.
- **Password change flow:** verify `oldPassword` matches stored BCrypt hash → hash `newPassword` with new salt → save.
- **Request logging:** `RequestLoggingFilter` (or `HandlerInterceptor`) logs HTTP method, URI, headers, and body. Fields named `password`, `oldPassword`, `newPassword` are replaced with `[MASKED]` before logging.
- **Search:** `?search=` does case-insensitive `LIKE %value%` across `username`, `email`, `fullName`.
- **Pagination response:** wraps Spring `Page<T>` into custom `PagedResponse<T>` (page, size, totalElements, totalPages, last).
- **Username immutable:** cannot be changed after creation.
- **Error shape:** all 4xx/5xx responses use consistent `ErrorResponse` (timestamp, status, error, message, path).

---

## Artifacts

| File | Description |
|---|---|
| `requirements.md` | Original + updated requirements |
| `docs/openapi.yaml` | OpenAPI 3.0 spec (Swagger) — v1.1.0 |
| `sessions.md` | This file — session notes |

---

## Requirements Change Log

### v1.0 (initial)
- Basic CRUD + pagination + search
- H2 database, BCrypt password, REST/JSON

### v1.1 (2026-05-22 update)
- `PUT /students/{id}` replaced by two `PATCH` endpoints:
  - `PATCH /students/{id}/info` — update profile fields only
  - `PATCH /students/{id}/password` — requires `oldPassword` + `newPassword`
- Added request logging with password field masking
- Enforced DDD-style interface-based layering (Controller → Service interface → Repository interface)
