# APIShield — Secure API Access & Abuse Detection Platform

APIShield is a Spring Boot REST API security project designed to protect backend APIs against common access-control and abuse scenarios.

It implements JWT authentication, role-based authorization, resource ownership checks, request rate limiting, brute-force login detection and security audit logging.

## Features

- **JWT Authentication:** User registration, BCrypt password hashing and JWT-based login.
- **Role-Based Access Control (RBAC):** Separate `USER` and `ADMIN` permissions.
- **Resource-Level Authorization:** Prevents users from accessing other users' orders (IDOR protection).
- **Rate Limiting:** Tracks requests by IP address and blocks requests exceeding the configured limit.
- **Brute-Force Detection:** Tracks repeated failed login attempts and temporarily blocks suspicious IP addresses.
- **Security Audit Logging:** Records registration, successful and failed logins, and IP-blocking events.
- **PostgreSQL Persistence:** Stores users, orders and security events.
- **Automated Tests:** Unit and integration tests for authentication, authorization, IDOR, rate limiting and brute-force detection.
- **Docker Deployment:** Runs the Spring Boot application and PostgreSQL in separate containers.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming |
| Spring Boot 3.5.7 | Application framework |
| Spring Security | Authentication and authorization |
| Spring Data JPA / Hibernate | Database persistence |
| PostgreSQL 17 | Relational database |
| JWT (JJWT) | Token-based authentication |
| BCrypt | Password hashing |
| Maven | Dependency and build management |
| JUnit / Mockito | Automated testing |
| Docker / Docker Compose | Containerization and deployment |

## Architecture

```text
                 Client
                   |
                   v
           Spring Boot API
                   |
          Spring Security
                   |
          JWT Authentication
                   |
       +-----------+-----------+
       |           |           |
       v           v           v
   Rate Limit   RBAC       IDOR Checks
       |           |           |
       +-----------+-----------+
                   |
             Service Layer
                   |
                   v
              PostgreSQL
           /       |       \
       Users     Orders   Security
                          Events
```

## API Endpoints

**Live Base URL:** `https://apishield-888p.onrender.com`

**Local Base URL:** `http://localhost:8080`

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a user |
| POST | `/api/auth/login` | Public | Authenticate and receive JWT |
| GET | `/api/check` | Public | Test request rate limiting |
| GET | `/api/me` | Authenticated | Get current user information |
| GET | `/api/admin/users` | ADMIN | List users |
| POST | `/api/orders` | Authenticated | Create an order |
| GET | `/api/orders` | Authenticated | Get current user's orders |
| GET | `/api/orders/{id}` | Authenticated | Get an order with ownership validation |

### Registration

`POST /api/auth/register`

Request:

```json
{
  "username": "DockerTest",
  "email": "dockertest@example.com",
  "password": "YourTestPassword123"
}
```

### Login

`POST /api/auth/login`

Request:

```json
{
  "email": "dockertest@example.com",
  "password": "YourTestPassword123"
}
```

Successful login returns a JWT token.

### Access a protected endpoint

Include the token in the HTTP request:

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

Example:

```http
GET /api/me
Authorization: Bearer YOUR_JWT_TOKEN
```

### Create an order

`POST /api/orders`

Request:

```json
{
  "productName": "Laptop"
}
```

Users can access only orders belonging to their own account.

## Security Configuration

Current application-level settings:

| Security feature | Configuration |
|---|---|
| Request rate limit | 5 requests per IP per 60 seconds |
| Brute-force threshold | 6 failed login attempts |
| Brute-force time window | 15 minutes |
| Temporary IP block | 15 minutes |
| Password hashing | BCrypt |
| Authentication | JWT |
| Authorization | USER / ADMIN roles |

**Current implementation limitations:** Rate-limit and brute-force tracking use in-memory storage. They are not distributed across multiple application instances and their state is lost when the application restarts.

## Interactive API Documentation — Swagger

APIShield uses Swagger UI (OpenAPI) to provide interactive API documentation.

Swagger allows developers to:
- View all available API endpoints.
- Understand request parameters and response formats.
- Execute API requests directly from the browser.
- Authenticate using JWT tokens to test protected endpoints.

## Live Deployment

APIShield is deployed on Render.

- **Base URL:** [https://apishield-888p.onrender.com](https://apishield-888p.onrender.com)
- **Swagger UI:** [https://apishield-888p.onrender.com/swagger-ui/index.html](https://apishield-888p.onrender.com/swagger-ui/index.html)

### API Documentation

Use Swagger UI to explore and test the available REST API endpoints.

For authenticated endpoints:
1. Register a user.
2. Log in to receive a JWT token.
3. Click **Authorize** in Swagger UI.
4. Enter your JWT token.
5. Execute protected API requests.

### Local Development

For local development, Swagger UI is available at:

[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

### Testing authenticated endpoints

1. Open Swagger UI.
2. Execute `/api/auth/login` with valid credentials.
3. Copy the JWT token from the response.
4. Click **Authorize** in Swagger UI.
5. Enter the token using the Bearer authentication scheme.
6. Execute protected endpoints such as `/api/me` and `/api/orders`.

### OpenAPI Specification

The generated API specification is available at:

**Live:**
```text
https://apishield-888p.onrender.com/v3/api-docs
```

**Local:**
```text
http://localhost:8080/v3/api-docs
```

Swagger documentation is publicly accessible, but protected API endpoints still require valid authentication and authorization.

## Run Locally

### Requirements

- Java 17
- PostgreSQL
- Maven
- IntelliJ IDEA or another Java IDE

### Configuration

Set these environment variables before starting the application:

```text
DB_URL=jdbc:postgresql://localhost:5432/apishield
DB_USERNAME=postgres
DB_PASSWORD=your_database_password
JWT_SECRET=your_base64_encoded_secret
JWT_EXPIRATION=3600000
```

Do not commit actual credentials or JWT secrets.

### Run the application

Run `ApiShieldApplication.java` from your IDE, or use Maven if installed:

```bash
mvn spring-boot:run
```

The API will be available at:

```text
http://localhost:8080
```

## Run with Docker

### Requirements

- Docker Desktop
- Docker Compose

Create a `.env` file in the project root:

```env
DB_USERNAME=postgres
DB_PASSWORD=your_database_password
JWT_SECRET=your_base64_encoded_secret
JWT_EXPIRATION=3600000
```

Build and start the services:

```bash
docker compose build
docker compose up -d
```

Check running containers:

```bash
docker compose ps
```

View application logs:

```bash
docker compose logs -f apishield
```

Stop the containers:

```bash
docker compose down
```

The Compose configuration maps the application to port `8080` and PostgreSQL to host port `5433`.

PostgreSQL data is stored in a persistent Docker volume.

## Run Tests

Run the test suite from IntelliJ's Maven tool window, or use:

```bash
mvn test
```

The project has passed a full regression run with **19 tests, 0 failures and 0 errors**.

The integration tests use a separate test database. Do not configure the test profile for normal application use.

## Project Structure

```text
APIShield/
├── src/
│   ├── main/
│   │   ├── java/com/apishield/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── requests/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-docker.properties
│   │       └── application-prod.properties
│   └── test/
├── Dockerfile
├── .dockerignore
├── docker-compose.yml
├── .gitignore
├── pom.xml
└── README.md
```

## Future Improvements

- Redis-based distributed rate limiting
- Persistent brute-force tracking
- API Gateway integration
- Kafka-based security event processing
- Monitoring with Prometheus and Grafana
- Database schema migrations with Flyway
- Production security hardening

## Project Status

Core authentication, authorization, abuse detection, audit logging, database integration, automated security testing and Docker deployment have been implemented and tested.

The project is still undergoing documentation and production-hardening work.

## Author

Developed as a Java Spring Boot backend security portfolio project.