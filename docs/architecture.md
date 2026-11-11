# CloudVault — System Architecture

**Version:** 1.0  
**Status:** MVP Architecture Design

## 1. Architecture Overview

CloudVault follows a modular monolithic architecture with a layered backend design.

The application consists of:

1. React frontend for user interaction.
2. Spring Boot backend for business logic and REST APIs.
3. PostgreSQL for persistent relational data.
4. File storage service for actual file content.
5. Redis for caching and temporary data in a later implementation stage.
6. Kafka for asynchronous processing in future enhancements.

The initial system runs as a single Spring Boot application with logically separated modules. This keeps development and testing manageable while leaving room for future evolution.

## 2. High-Level Architecture

```mermaid
flowchart TD
    U[User] --> FE[React + Vite Frontend]
    FE --> API[Spring Boot REST API]

    API --> SEC[Spring Security + JWT]
    API --> AUTH[Authentication Module]
    API --> FOLDER[Folder Module]
    API --> FILE[File Module]
    API --> SHARE[Sharing Module]

    AUTH --> DB[(PostgreSQL)]
    FOLDER --> DB
    FILE --> DB
    SHARE --> DB

    FILE --> STORAGE[File Storage Service]
    STORAGE --> LOCAL[Local Storage - MVP]

    API -. Future .-> REDIS[(Redis Cache)]
    FILE -. Future .-> KAFKA[Kafka]
    KAFKA -.-> WORKER[Background Workers]
    WORKER -.-> STORAGE
```

## 3. Technology Stack

### 3.1 Backend

| Technology | Responsibility |
|---|---|
| Java 17+ | Primary programming language |
| Spring Boot | Backend application framework |
| Spring Web | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | ORM implementation |
| Spring Security | Authentication and authorization |
| JWT | Stateless access-token authentication |
| Bean Validation | Request validation |
| Maven | Dependency and build management |
| JUnit 5 | Unit and integration testing |
| Mockito | Mocking dependencies |
| Testcontainers | Integration testing with real dependencies |

### 3.2 Frontend

| Technology | Responsibility |
|---|---|
| React | User interface |
| Vite | Development server and build tooling |
| JavaScript | Frontend application logic |
| Axios | HTTP communication with backend |

### 3.3 Database and Storage

| Technology | Responsibility |
|---|---|
| PostgreSQL | Persistent relational data |
| Redis | Caching, counters and temporary state (future) |
| Local filesystem | Initial file storage implementation |
| Cloud object storage | Future scalable file storage |

### 3.4 Infrastructure and DevOps

| Technology | Responsibility |
|---|---|
| Docker | Containerization |
| Docker Compose | Local multi-container environment |
| Git and GitHub | Version control |
| GitHub Actions | CI/CD automation |
| Cloud hosting | Application deployment |
| Kafka | Future asynchronous event processing |

## 4. Backend Architecture

CloudVault uses a layered architecture.

### 4.1 Presentation Layer

Components:

- REST controllers
- Request DTOs
- Response DTOs
- Request validation

Responsibilities:

- Receive HTTP requests.
- Validate request structures.
- Call appropriate services.
- Return HTTP responses.

Controllers must not contain business logic or directly interact with repositories.

### 4.2 Service Layer

Components:

- AuthenticationService
- UserService
- FolderService
- FileService
- SharingService

Responsibilities:

- Execute business rules.
- Verify ownership and permissions.
- Coordinate repositories and storage services.
- Manage transaction boundaries.
- Handle application workflows.

### 4.3 Repository Layer

Technologies: Spring Data JPA, Hibernate, PostgreSQL.

Responsibilities:

- CRUD operations.
- Custom queries.
- Pagination and sorting.
- Entity persistence and relationships.

### 4.4 Domain and Entity Layer

Initial entities:

- User
- Folder
- File
- FileShare

Responsibilities:

- Represent persistent domain data.
- Define entity relationships.
- Support database constraints.
- Model the core business domain.

### 4.5 Infrastructure Layer

Components:

- StorageService
- LocalStorageService
- Security configuration
- JWT utilities
- Redis integration (future)
- Kafka integration (future)

Business services should depend on abstractions rather than specific storage implementations.

## 5. Backend Package Structure

```text
com.cloudvault
│
├── auth/
│   ├── controller/
│   ├── service/
│   ├── dto/
│   └── security/
│
├── user/
│   ├── entity/
│   ├── repository/
│   ├── service/
│   └── dto/
│
├── folder/
│   ├── controller/
│   ├── entity/
│   ├── repository/
│   ├── service/
│   └── dto/
│
├── file/
│   ├── controller/
│   ├── entity/
│   ├── repository/
│   ├── service/
│   ├── dto/
│   └── storage/
│
├── sharing/
│   ├── controller/
│   ├── entity/
│   ├── repository/
│   ├── service/
│   └── dto/
│
├── config/
├── exception/
└── common/
    ├── response/
    ├── validation/
    └── util/
```

Keep modules organized by business feature. Avoid creating unnecessary abstractions or classes before they are needed.

## 6. Database Architecture

PostgreSQL is the primary source of truth for CloudVault.

### 6.1 User

Stores registered user information, account identification, authentication-related information, and ownership relationships.

### 6.2 Folder

Stores folder metadata and hierarchy.

Relationships:

- Many folders can belong to one user.
- A folder may have one parent folder.
- A folder may contain multiple child folders.

A nullable `parent_id` represents a root folder. The application must prevent circular folder hierarchies.

### 6.3 File

Stores metadata for uploaded files:

- File ID
- Owner ID
- Folder ID
- Original filename
- Storage key
- File size
- Content type
- Creation timestamp

Actual file content is stored outside PostgreSQL.

### 6.4 FileShare

Stores file-sharing permissions and supports:

- Direct recipient sharing.
- Shareable-link access.
- Permission level.
- Expiration.
- Revocation.
- Secure token hash for link-based sharing.

Database constraints and indexes protect data integrity and improve query performance.

## 7. File Storage Architecture

File content and file metadata are stored separately.

### Metadata storage

PostgreSQL stores file identity, owner, folder, original filename, storage key, content type, file size, and creation timestamp.

### Content storage

The actual file bytes are stored using a dedicated storage service.

Initial implementation:

```text
Spring Boot
    |
    v
StorageService (Interface)
    |
    v
LocalStorageService
    |
    v
Local Filesystem
```

Future implementation:

```text
Spring Boot
    |
    v
StorageService (Interface)
    |
    v
ObjectStorageService
    |
    v
Cloud Object Storage
```

This abstraction allows storage implementations to change without rewriting file-management business logic.

### Upload workflow

1. User sends an authenticated upload request.
2. Spring Security authenticates the user.
3. Backend validates the file and target folder.
4. FileService generates a unique storage key.
5. StorageService writes the file content.
6. File metadata is persisted in PostgreSQL.
7. Backend returns the created file metadata.

### Download workflow

1. User requests a file download.
2. Backend authenticates the user.
3. Backend checks ownership or sharing permissions.
4. FileService retrieves file metadata.
5. StorageService retrieves the file content.
6. Backend streams the content to the client.

### Failure handling

Database and filesystem operations cannot participate in one ordinary atomic transaction.

The implementation must account for:

- Storage failure before metadata persistence.
- Database failure after file upload.
- Missing storage objects.
- Failed cleanup operations.

Use compensating cleanup and retryable deletion where appropriate. Do not assume `@Transactional` can roll back filesystem operations.

## 8. Security Architecture

CloudVault uses Spring Security and JWT authentication.

### Authentication flow

```mermaid
sequenceDiagram
    participant User
    participant Frontend
    participant Backend
    participant Database

    User->>Frontend: Enter email and password
    Frontend->>Backend: POST /api/auth/login
    Backend->>Database: Find user
    Database-->>Backend: User details
    Backend->>Backend: Verify password
    Backend-->>Frontend: JWT access token
    Frontend-->>User: Login successful
```

### Protected API flow

```mermaid
sequenceDiagram
    participant Client
    participant Security as JWT Filter
    participant API as Controller
    participant Service

    Client->>Security: Request + Bearer JWT
    Security->>Security: Validate token
    Security->>Security: Set authentication
    Security->>API: Continue request
    API->>Service: Execute operation
    Service->>Service: Check ownership/permissions
    Service-->>API: Result
    API-->>Client: HTTP response
```

### Security responsibilities

- Password hashing.
- JWT signature and expiration validation.
- Endpoint-level authentication.
- Resource-level authorization.
- Ownership verification.
- Share-link validation.
- Input validation.
- Secure file handling.

Authentication alone is insufficient. Every operation involving a file or folder must verify whether the authenticated user is authorized to perform that operation.

## 9. Redis Integration — Future Enhancement

Redis will be introduced after the core MVP is functional.

### 9.1 Folder Listing Cache

Cache frequently requested folder metadata and contents.

Example key:

```text
cloudvault:folder:{userId}:{folderId}
```

Invalidate relevant entries when folder contents change. Cache keys must account for user-specific visibility.

### 9.2 Rate Limiting

Use Redis counters to limit requests to sensitive endpoints, such as login and share-link access.

Example:

```text
cloudvault:rate-limit:login:{clientKey}
```

### 9.3 Token Revocation

Store revoked access-token identifiers with expiration matching the token's remaining lifetime, if access-token revocation is required.

### 9.4 Temporary Upload State

Store temporary upload-session metadata for future chunked uploads.

### Redis design principles

- PostgreSQL remains the source of truth.
- Cached values must be safely invalidated.
- Cache misses must fall back to PostgreSQL.
- Redis failure must not compromise file ownership or authorization.
- Never rely on Redis as the only permanent record of important business data.

## 10. Kafka Integration — Future Enhancement

Kafka will be introduced when CloudVault needs asynchronous processing and event-driven workflows.

Potential events:

- `FILE_UPLOADED`
- `FILE_DELETED`
- `FILE_SHARED`
- `FILE_ACCESS_REQUESTED`

Example future architecture:

```mermaid
flowchart TD
    API[Spring Boot Application]
    API --> DB[(PostgreSQL)]
    API --> OUTBOX[Transactional Outbox]
    OUTBOX --> KAFKA[Kafka]
    KAFKA --> CLEAN[File Cleanup Worker]
    KAFKA --> NOTIFY[Notification Worker]
    KAFKA --> AUDIT[Audit Worker]
    CLEAN --> STORAGE[File Storage]
```

Potential responsibilities:

- Asynchronous file cleanup.
- Email notifications.
- File processing.
- Activity logging.
- Background tasks.

For reliable event publishing, use the transactional outbox pattern rather than assuming a database transaction and Kafka publish are atomic.

Consumers should be idempotent because events can be delivered more than once.

Kafka is not required for basic file upload, download, or sharing operations.

## 11. Deployment Architecture

The initial development environment will use Docker Compose.

Planned services:

```text
CloudVault
│
├── frontend
│   └── React + Vite
│
├── backend
│   └── Spring Boot
│
├── postgres
│   └── PostgreSQL
│
├── redis (future)
│   └── Redis
│
└── kafka (future)
    └── Kafka broker
```

Deployment considerations:

- Containerize the backend and frontend.
- Use environment variables for configuration and secrets.
- Persist PostgreSQL data using volumes in local development.
- Persist local file storage using a mounted volume.
- Configure CORS for approved frontend origins.
- Use HTTPS in deployed environments.
- Keep database credentials and JWT signing secrets out of source control.

## 12. Testing Architecture

CloudVault will use multiple levels of testing.

| Testing type | Technology | Purpose |
|---|---|---|
| Unit testing | JUnit 5 | Test business logic |
| Mock-based testing | Mockito | Isolate service dependencies |
| Integration testing | Spring Boot Test | Test application integration |
| Database integration | Testcontainers | Test against real PostgreSQL |
| API testing | Postman | Validate REST endpoints |
| Security testing | Spring Security Test | Validate authorization |

Critical scenarios:

- Unauthorized file access.
- Cross-user folder access.
- Invalid JWT.
- Duplicate registration.
- Invalid share links.
- Expired sharing permissions.
- Concurrent file operations.
- Storage failures and cleanup.
- Nested folder deletion.

## 13. Scalability and Future Evolution

### Phase 1 — Core Application

- Modular monolithic backend.
- React frontend.
- PostgreSQL.
- Local file storage.
- JWT authentication.
- File and folder management.
- Direct and link-based sharing.

### Phase 2 — Performance and Reliability

- Redis caching.
- Distributed rate limiting.
- Cloud object storage.
- Improved file streaming.
- Better observability.
- Automated CI/CD.

### Phase 3 — Asynchronous Processing

- Kafka event publishing.
- Transactional outbox.
- Background workers.
- Asynchronous cleanup.
- Notifications and audit processing.

### Phase 4 — Advanced Capabilities

- Chunked uploads.
- Resumable uploads.
- Storage quotas.
- File versioning.
- Advanced search.
- Monitoring and performance optimization.

Microservices may be considered only when independent scaling, deployment, or organizational requirements justify the additional complexity.

## 14. Key Architecture Decisions

| Decision | Choice | Reason |
|---|---|---|
| Backend architecture | Modular monolith | Simpler development and testing |
| Primary database | PostgreSQL | Relational data integrity |
| ORM | Spring Data JPA + Hibernate | Maintainable persistence |
| Authentication | Spring Security + JWT | API authentication |
| File storage | Storage abstraction | Easy provider replacement |
| Initial storage | Local filesystem | Simple MVP development |
| Cache | Redis (future) | Reduce repeated queries |
| Messaging | Kafka (future) | Asynchronous processing |
| Deployment | Docker | Reproducible environment |
| Testing | JUnit, Mockito, Testcontainers | Application reliability |

## 15. Architecture Principles

1. Keep business logic independent of infrastructure details.
2. Enforce authorization at the backend.
3. Treat PostgreSQL as the source of truth.
4. Separate file metadata from file content.
5. Design for failure in storage and asynchronous workflows.
6. Use transactions and database constraints to protect consistency.
7. Add caching only where it provides measurable benefits.
8. Introduce distributed technologies when actual requirements justify them.
9. Test critical business and security rules.
10. Prefer maintainability and correctness over unnecessary architectural complexity.
