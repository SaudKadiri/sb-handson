# Auth Project Documentation

## Project Overview

This is a **Spring Boot Authentication & Authorization** project that implements JWT (JSON Web Token) based security using the JJWT library. It demonstrates how to authenticate users and protect endpoints with role-based access control.

## Key Features

- **JWT Token Generation & Validation** - Uses JJWT library for secure token management
- **Spring Security Integration** - Implements authentication and authorization
- **Role-Based Access Control** - Support for different user roles (ADMIN, USER)
- **Stateless Authentication** - Session-less API using JWT tokens
- **In-Memory User Store** - Pre-configured users for testing
- **Protected Endpoints** - Secured REST endpoints that require valid JWT tokens
- **Public Endpoints** - Open endpoints for login and public access

## Project Structure

```
auth/
├── src/main/java/com/blest/auth/
│   ├── AuthApplication.java              # Spring Boot entry point
│   ├── config/
│   │   └── SecurityConfig.java            # Spring Security & JWT configuration
│   ├── controller/
│   │   ├── AuthController.java            # Login endpoint
│   │   ├── HelloController.java           # Public endpoints
│   │   └── StudentController.java         # Protected endpoint
│   ├── filter/
│   │   └── JwtAuthFilter.java             # JWT validation filter
│   └── util/
│       └── JwtUtil.java                   # JWT generation & validation utilities
├── src/main/resources/
│   ├── application.properties             # Application configuration
│   └── META-INF/
│       └── additional-spring-configuration-metadata.json
├── src/test/java/
│   └── AuthApplicationTests.java          # Unit tests
├── pom.xml                                # Maven dependencies
└── README.md                              # Project documentation
```

## Core Components

### JwtUtil
Utility class for JWT operations:
- `generateToken(username, role)` - Creates a signed JWT token
- `validateToken(token)` - Verifies token signature and expiration
- `getUsernameFromToken(token)` - Extracts username from token
- `getRoleFromToken(token)` - Extracts user role from token

**Purpose:** For defining utility methods like `getUsernameFromToken`, token generation, and validation.

### JwtAuthFilter
Request filter that:
- Extracts JWT token from Authorization header (Bearer token)
- Validates token using JwtUtil
- Sets authentication in Spring Security context

### AuthController
Provides login endpoint:
- `POST /public/auth/login` - Authenticates user and returns JWT token

### SecurityConfig
Spring Security configuration:
- Defines password encoding (BCrypt)
- Configures in-memory user details
- Sets up stateless session management
- Registers JWT filter in security chain

## Spring Security + JJWT Tutorial

### Overview
1. **JJWT** helps us generate and validate the JWT Token
2. **Spring Security** manages authentication and authorization

### Required Files

#### util/JwtUtil
For defining the utility methods like `getUsernameFromToken` and other JWT operations:
- Token generation with claims
- Token validation
- Claims extraction (username, role, expiration)

## API Endpoints

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/public/` | Public | Greeting message |
| POST | `/public/auth/login` | Public | User login & token generation |
| GET | `/students/` | Protected | List of students (requires ADMIN/USER role) |

## Authentication Flow

1. **User Login** → Send credentials to `POST /public/auth/login`
2. **Token Generation** → Server validates credentials and returns JWT token
3. **Request** → Include token in Authorization header: `Bearer <token>`
4. **Validation** → JwtAuthFilter validates token
5. **Access** → Request granted if token is valid and user has required role

## Default Users

```
Username: saud    | Password: saud0   | Role: ADMIN
Username: harry   | Password: harry0  | Role: USER
```

## Configuration

### application.properties

```properties
spring.application.name=auth
jwt.secret-key=MySuperSecretKeyForJWTsThatShouldBeVeryLong123
jwt.ttl=PT1H30M
```

- **jwt.secret-key** - Secret key for signing tokens (use strong key in production)
- **jwt.ttl** - Token time-to-live (1 hour 30 minutes)

## Dependencies

Key dependencies in pom.xml:

- **Spring Boot Starter Web** - REST API framework
- **Spring Boot Starter Security** - Authentication & authorization
- **JJWT** (v0.13.0) - JWT token generation and validation
  - jjwt-api
  - jjwt-impl
  - jjwt-jackson
- **SpringDoc OpenAPI** - API documentation (Swagger UI)

## Running the Project

```bash
# Build the project
./mvnw clean package

# Run the application
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## Testing the API

### 1. Login and Get Token
```bash
curl -X POST http://localhost:8080/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"saud","password":"saud0"}'
```

### 2. Access Protected Resource
```bash
curl -X GET http://localhost:8080/students/ \
  -H "Authorization: Bearer <your-jwt-token>"
```

## Security Notes

⚠️ **Important for Production:**
- Replace the hardcoded secret key with a strong, randomly generated one
- Store secrets in environment variables or secure vaults
- Use HTTPS in production
- Implement token refresh mechanism
- Add rate limiting to login endpoint
- Use external user store (database) instead of in-memory users