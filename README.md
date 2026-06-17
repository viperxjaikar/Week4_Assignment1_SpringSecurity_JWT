# 🔐 Spring Security JWT Authentication

## Week 4 — Assignment 1: Authentication, Authorization & Role-Based Access Control

A **Spring Boot REST API** secured with **JWT (JSON Web Token)** authentication, role-based access control (RBAC), and global exception handling.

---

## 📌 About

This application implements a complete authentication and authorization system. Users register and login to receive a JWT token, which they include in subsequent requests. Endpoints are secured based on roles — `USER` endpoints are accessible by all authenticated users, while `ADMIN` endpoints are restricted to admin users only.

---

## 🚀 API Endpoints

### Public Endpoints (No Token Needed)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and get JWT token |

### User Endpoints (TOKEN Required — USER or ADMIN)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/user/profile` | Get logged-in user's profile |
| GET | `/api/user/dashboard` | User dashboard |

### Admin Endpoints (TOKEN Required — ADMIN Only)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/dashboard` | Admin dashboard |
| GET | `/api/admin/users` | Get all registered users |
| DELETE | `/api/admin/users/{id}` | Delete a user |

---

## 🧠 Concepts Demonstrated

### 1. JWT Authentication
- User registers → password is **BCrypt encoded** → saved to MySQL
- User logs in → credentials verified → **JWT token generated** and returned
- Client sends token in `Authorization: Bearer <token>` header
- `JwtAuthenticationFilter` intercepts every request, extracts & validates token
- Valid token → user set in `SecurityContext` → request proceeds

### 2. Securing REST Endpoints
- `/api/auth/**` → `permitAll()` (public)
- `/api/user/**` → requires authentication (any role)
- `/api/admin/**` → requires `ROLE_ADMIN`
- All other endpoints → require authentication
- Stateless session (`SessionCreationPolicy.STATELESS`) — no cookies

### 3. Role-Based Access Control (RBAC)
- Two roles: `ROLE_USER` and `ROLE_ADMIN`
- `User` entity implements `UserDetails` with `getAuthorities()`
- `SecurityConfig` maps URLs to required roles
- USER accessing `/api/admin/**` → **403 Forbidden**

### 4. Global Exception Handling
- `MethodArgumentNotValidException` → 400 with field-level validation errors
- `BadCredentialsException` → 401 Unauthorized
- `UsernameNotFoundException` → 404 Not Found
- `RuntimeException` → 400 Bad Request (duplicate email, etc.)
- All errors return structured JSON with timestamp, status, message

---

## 📁 Project Structure

```
Week4_Assignment1/
├── pom.xml
├── database_setup.sql
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── com/security/
        │       ├── SpringSecurityJwtApplication.java
        │       ├── config/
        │       │   ├── SecurityConfig.java             # Security rules + RBAC
        │       │   └── JwtAuthenticationFilter.java    # JWT filter
        │       ├── controller/
        │       │   ├── AuthController.java             # Register + Login
        │       │   ├── UserController.java             # User endpoints
        │       │   └── AdminController.java            # Admin-only endpoints
        │       ├── service/
        │       │   ├── AuthService.java                # Register/Login logic
        │       │   ├── JwtService.java                 # Token generate/validate
        │       │   └── CustomUserDetailsService.java   # Load user from DB
        │       ├── repository/
        │       │   └── UserRepository.java
        │       ├── model/
        │       │   ├── User.java                       # Entity + UserDetails
        │       │   └── Role.java                       # ROLE_USER, ROLE_ADMIN
        │       ├── dto/
        │       │   ├── RegisterRequest.java
        │       │   ├── LoginRequest.java
        │       │   └── AuthResponse.java
        │       └── exception/
        │           └── GlobalExceptionHandler.java
        └── resources/
            └── application.properties
```

---

## ⚙️ Setup & Run

### 1. Create MySQL Database
```sql
CREATE DATABASE security_db;
```

### 2. Update `application.properties`
```properties
spring.datasource.password=your_mysql_password
```

### 3. Build & Run
```bash
cd Week4_Assignment1
mvn clean install
mvn spring-boot:run
```

---

## 🧪 Testing with Postman (Step by Step)

### Step 1: Register a USER
```
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
    "name": "Jaikar Ramu",
    "email": "jaikar@email.com",
    "password": "123456",
    "role": "USER"
}
```
**Response (201):**
```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "type": "Bearer",
    "email": "jaikar@email.com",
    "role": "ROLE_USER",
    "message": "Registration successful"
}
```

### Step 2: Register an ADMIN
```
POST http://localhost:8080/api/auth/register
{
    "name": "Admin User",
    "email": "admin@email.com",
    "password": "admin123",
    "role": "ADMIN"
}
```

### Step 3: Login
```
POST http://localhost:8080/api/auth/login
{
    "email": "jaikar@email.com",
    "password": "123456"
}
```
**Copy the `token` from the response.**

### Step 4: Access User Endpoint (with token)
```
GET http://localhost:8080/api/user/profile
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```
**Response (200):**
```json
{
    "id": 1,
    "name": "Jaikar Ramu",
    "email": "jaikar@email.com",
    "role": "ROLE_USER"
}
```

### Step 5: USER tries Admin endpoint → 403 FORBIDDEN
```
GET http://localhost:8080/api/admin/dashboard
Authorization: Bearer <USER_TOKEN>
```
**Response: 403 Forbidden** (access denied — not an admin)

### Step 6: ADMIN accesses Admin endpoint → SUCCESS
```
GET http://localhost:8080/api/admin/users
Authorization: Bearer <ADMIN_TOKEN>
```
**Response (200):** List of all users

### Step 7: No token → 401 UNAUTHORIZED
```
GET http://localhost:8080/api/user/profile
(no Authorization header)
```
**Response: 401 Unauthorized**

### Step 8: Test Validation Errors
```
POST http://localhost:8080/api/auth/register
{ "name": "", "email": "invalid", "password": "12" }
```
**Response (400):**
```json
{
    "error": "Validation Failed",
    "errors": {
        "name": "Name is required",
        "email": "Email must be valid",
        "password": "Password must be at least 6 characters"
    }
}
```

---

## 🔄 How JWT Authentication Works (Flow)

```
1. User sends POST /api/auth/login with email + password
2. AuthService verifies credentials via AuthenticationManager
3. If valid → JwtService generates JWT token (signed with secret key)
4. Token returned to client

5. Client sends GET /api/user/profile with header:
   Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...

6. JwtAuthenticationFilter intercepts the request
7. Extracts token → validates signature + expiry
8. Loads user from database → sets SecurityContext
9. SecurityConfig checks if user's role matches endpoint
10. If authorized → controller handles request
    If not → 403 Forbidden
```

---

## 🛠️ Technologies Used

- **Framework:** Spring Boot 3.2.5
- **Security:** Spring Security 6
- **JWT:** jjwt 0.11.5 (io.jsonwebtoken)
- **Database:** MySQL 8.0 + Spring Data JPA
- **Password:** BCrypt encoding
- **Validation:** Jakarta Bean Validation
- **Language:** Java 17

---

## 👤 Author

**Gonuguntala Jaikar Ramu**

---
