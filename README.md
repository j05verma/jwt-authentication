# JWT Authentication System

A personal backend learning project implementing JWT-based authentication and role-based authorization using Java, Spring Boot, Spring Security, and MongoDB.

## Technology Stack

- Java 17
- Spring Boot
- Spring Security
- Spring Data MongoDB
- MongoDB
- JJWT
- Maven
- Lombok
- Postman

## Features

- User registration and login
- BCrypt password hashing
- JWT-based stateless authentication
- Access token and refresh token management
- Custom authentication filter, manager, and provider
- Role-based authorization (USER and ADMIN)
- Refresh token rotation
- Atomic refresh token updates using MongoTemplate
- Refresh token revocation during logout
- Request validation
- Global exception handling

## Project Architecture

The project follows a layered monolithic architecture.

```text
Client / Postman
       |
Spring Security Filter Chain
       |
JWT Authentication
       |
Controller Layer
       |
Service Layer
       |
Repository Layer
       |
MongoDB
```

## Package Structure

```text
com.example.jwt
├── common
├── config
├── controller
├── dto
├── model
├── repository
├── security
├── service
│   └── impl
└── JwtApplication.java
```

## JWT Authentication Flow

1. The user logs in using email and password.
2. The backend validates the credentials using BCrypt.
3. A signed JWT access token and a refresh token are generated.
4. The client sends the access token in the Authorization header.
5. JwtAuthenticationFilter extracts the token.
6. JwtAuthenticationManager delegates authentication to JwtAuthenticationProvider.
7. The provider validates the token signature, expiration, and claims.
8. Authentication is stored in SecurityContextHolder.
9. Spring Security authorizes the request based on the user's role.

## Token Management

| Feature | Access Token | Refresh Token |
|---|---|---|
| Token type | JWT | Opaque token |
| Expiration | 15 minutes | 7 days |
| Database storage | No | SHA-256 hash |
| Revocation | Not immediate | Supported |
| Purpose | Access protected APIs | Renew access tokens |

Refresh token rotation uses MongoTemplate's atomic findAndModify operation to prevent multiple successful rotations of the same refresh token.

## API Endpoints

| Method | Endpoint | Access |
|---|---|---|
| POST | /public/api/v1/auth/register | Public |
| POST | /public/api/v1/auth/login | Public |
| POST | /public/api/v1/auth/refresh | Refresh Token |
| POST | /public/api/v1/auth/logout | Refresh Token |
| GET | /private/api/v1/user/profile | USER / ADMIN |
| GET | /private/api/admin/v1/dashboard | ADMIN |

## Database Collections

### users

Stores user information, hashed passwords, roles, and audit information.

### refreshTokens

Stores refresh token hashes, user IDs, expiration times, revocation status, and audit information.

## Security Implementation

- Stateless session management
- HS256 JWT signing
- BCrypt password hashing
- SHA-256 refresh token hashing
- SecureRandom refresh token generation
- Role-based access control
- Environment variable-based JWT secret
- Custom 401 Unauthorized and 403 Forbidden responses

## Getting Started

### Prerequisites

- Java 17
- MongoDB
- Git

### Clone Repository

```bash
git clone https://github.com/j05verma/jwt-authentication.git
cd jwt-authentication
```

### Configure JWT Secret

```bash
export JWT_SECRET="$(openssl rand -base64 32)"
```

### MongoDB Configuration

```properties
spring.mongodb.uri=mongodb://localhost:27017/jwt_db
```

Create unique indexes on `users.email` and `refreshTokens.tokenHash` before testing.

### Run Application

```bash
./mvnw spring-boot:run
```

Application URL:

```text
http://localhost:8081
```

## Future Improvements

- Redis-based access token blacklisting
- Rate limiting
- Refresh token reuse detection
- Multi-device session management
- Automated security and concurrency testing
- Dependency security updates

## Project Purpose

This project was developed for personal learning and hands-on understanding of JWT authentication, Spring Security internals, refresh token rotation, and backend security architecture.

It is a learning implementation and is not intended to be production-ready.

## Author

**Jayant Verma**

GitHub: [j05verma](https://github.com/j05verma)
