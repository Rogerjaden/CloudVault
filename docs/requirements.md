# CloudVault — Software Requirements Specification

## 1. Project Overview

CloudVault is a cloud-drive application that allows users to securely store, organize, retrieve, and share files.

The application provides user authentication, nested folder management, file upload and download, and controlled file sharing. It is designed as a portfolio project to demonstrate backend engineering, REST API design, database modeling, application security, testing, and deployment practices.

## 2. Project Goals and Scope

### 2.1 Goals

- Build a secure file storage and sharing application.
- Design maintainable REST APIs using Java and Spring Boot.
- Store file metadata in PostgreSQL and file content through a dedicated storage service.
- Enforce ownership and access permissions on the backend.
- Implement automated unit and integration tests.
- Containerize the application and prepare it for deployment.

### 2.2 In Scope — MVP

- User registration and authentication.
- Folder creation, renaming, listing, and deletion.
- Nested folder hierarchy.
- File upload, listing, download, and deletion.
- Sharing files with specific recipients.
- Generating shareable links with expiration and access controls.
- Input validation and consistent error responses.
- Automated tests for core business rules and authorization.

### 2.3 Out of Scope — Initial MVP

- Real-time collaborative document editing.
- Native mobile applications.
- File version history.
- Distributed microservices.
- Advanced antivirus scanning.
- Enterprise subscription and billing features.

These features may be considered after the MVP is stable.

## 3. User Roles

### 3.1 Registered User

A registered user can manage their own files and folders, upload and download files, and share files with other users or through controlled links.

### 3.2 File Owner

The owner controls the file, can delete it, and can create or revoke sharing permissions.

### 3.3 Share Recipient

A recipient can access a file only within the permissions granted by the owner. Read-only access does not permit modifying or deleting the owner's file.

For the MVP, these are application roles and access relationships, not necessarily three separate account types.

## 4. Functional Requirements

### FR-01: User Registration

- The system shall allow users to register with a name, email address, and password.
- The system shall validate required fields and email format.
- Email addresses shall be unique, using a database constraint.
- Passwords shall be stored as secure password hashes, never as plaintext.

### FR-02: Authentication

- The system shall allow registered users to authenticate.
- Protected endpoints shall require valid authentication.
- Invalid credentials shall not grant access.
- The application shall define a secure logout and token-expiration strategy.

### FR-03: Folder Management

- Users shall be able to create folders.
- Users shall be able to rename and delete their own folders.
- Folders may contain child folders.
- Users shall be able to list the contents of a folder.
- The backend shall prevent users from accessing or modifying another user's private folders.

### FR-04: File Upload

- Authenticated users shall be able to upload files.
- The system shall validate file size and permitted file types.
- File metadata shall be stored in PostgreSQL.
- File content shall be stored through a dedicated storage service.
- The system shall associate each file with its owner and, optionally, a folder.
- Failed uploads shall not leave inconsistent database records or inaccessible orphaned files without a recovery strategy.

### FR-05: File Listing and Download

- Users shall be able to list their files.
- Users shall be able to filter files by folder.
- Users shall be able to download files they own or are authorized to access.
- Download operations shall enforce authorization on the backend.

### FR-06: File Deletion

- Users shall be able to delete their own files.
- The system shall remove or schedule removal of the associated file content.
- Associated sharing permissions shall be revoked when a file is deleted.
- Unauthorized users shall not be able to delete another user's file.

### FR-07: File Sharing

- Owners shall be able to share files with specified email addresses.
- Owners shall be able to select an appropriate permission, such as READ.
- Owners shall be able to revoke sharing access.
- Recipients shall not gain access to unrelated files or folders.
- The system shall define how invitations to unregistered email addresses are handled.

### FR-08: Shareable Links

- Owners shall be able to generate links for individual files.
- Links shall use unpredictable tokens.
- The database shall store a token hash rather than the raw token.
- Links may have an expiration time and shall support revocation.
- Expired, revoked, or invalid links shall not grant access.
- Link access shall be limited to the specific file and permission granted.

### FR-09: Error Handling

- The API shall return appropriate HTTP status codes.
- Validation errors shall identify invalid inputs without exposing sensitive information.
- Unexpected errors shall return a consistent response format.
- Internal stack traces and secrets shall not be exposed to clients.

## 5. Non-Functional Requirements

### NFR-01: Security

- Enforce authentication on protected endpoints.
- Enforce ownership and sharing permissions on every relevant operation.
- Hash passwords using BCrypt or an appropriate password-hashing algorithm.
- Validate uploaded files and enforce configurable size limits.
- Keep credentials and signing keys outside source control.
- Avoid exposing internal storage paths and sensitive tokens.

### NFR-02: Performance

- File listing shall support pagination.
- Database queries shall use appropriate indexes.
- Large files shall be transferred without unnecessarily loading the entire file into application memory.
- Performance targets shall be established and measured during testing.

### NFR-03: Reliability and Consistency

- Failed operations shall return clear errors.
- Database updates shall use transactions where appropriate.
- File storage and database changes shall have a cleanup or recovery strategy for partial failures.
- Concurrent requests shall not bypass authorization or cause inconsistent sharing records.

### NFR-04: Maintainability

- Separate controllers, services, repositories, DTOs, and entities where appropriate.
- Keep business rules in the service layer.
- Use centralized validation and exception handling.
- Write unit and integration tests for critical workflows.

### NFR-05: Scalability

- Use a storage-service abstraction so local storage can later be replaced by object storage.
- Avoid keeping file content inside PostgreSQL for the initial design.
- Keep modules sufficiently independent to support future architectural changes.

## 6. Business Rules

### BR-01: Ownership

Every file and folder shall have an owner. A user may access private resources only when they own them or have explicitly authorized access.

### BR-02: Folder Hierarchy

A root folder has no parent. A child folder references its parent folder.

A folder cannot be its own parent, and the system shall prevent circular folder hierarchies.

### BR-03: Folder Deletion

The initial policy shall be recursive deletion: deleting a folder deletes its descendants and their files.

The implementation must clean up associated storage objects and sharing records. Partial failures must be handled safely.

### BR-04: Naming

File and folder names shall not be blank and shall be subject to length limits.

The initial policy shall allow duplicate names in the same folder. Resource IDs, rather than names, identify individual files and folders.

### BR-05: File Limits

Maximum file size and allowed file types shall be configurable. The application shall reject files that violate those limits.

The initial values shall be decided before implementing upload validation.

### BR-06: Sharing Permissions

Only owners may grant or revoke sharing access. A recipient may access only the resources and actions permitted by the share record.

### BR-07: Share-Link Expiration

A share link shall be rejected after its expiration time or revocation. Expiration must be checked by the backend, not only by the frontend.

## 7. Constraints and Assumptions

- Backend: Java and Spring Boot.
- Database: PostgreSQL.
- Persistence: Spring Data JPA and Hibernate.
- Security: Spring Security and JWT-based authentication.
- Frontend: React and Vite.
- Testing: JUnit 5 and Mockito, with integration tests as appropriate.
- Local development: Docker where useful.
- File content: local storage behind a storage-service abstraction during initial development.
- Future deployment: object storage may replace local storage without changing core business logic.
- The MVP will initially be a modular monolith rather than a microservices architecture.

## 8. Acceptance Criteria

### AC-01: Registration and Authentication

- A valid user can register.
- Duplicate email registration is rejected.
- Passwords are not stored in plaintext.
- Protected endpoints reject unauthenticated requests.

### AC-02: Folder Management

- A user can create, rename, list, and delete their folders.
- Nested folders can be created and retrieved.
- Circular parent relationships are rejected.
- A user cannot access another user's private folders.

### AC-03: File Operations

- An authorized user can upload and download a valid file.
- File metadata matches the stored content.
- Oversized or disallowed files are rejected.
- Unauthorized downloads and deletions are rejected.
- Deleted files cannot be downloaded.

### AC-04: Sharing

- An owner can grant and revoke access to a file.
- A recipient can access only the permitted file.
- Expired or revoked share links are rejected.
- Sharing does not grant access to unrelated private resources.

### AC-05: Quality

- Core service logic has automated tests.
- Authorization and invalid-input scenarios are tested.
- API errors use a consistent format.
- The application can be started from documented development instructions.

## 9. Future Enhancements

- Cloud object storage integration.
- Redis caching and distributed rate limiting.
- Kafka-based asynchronous file processing.
- File versioning and recovery.
- Background cleanup jobs.
- Audit logs and observability.
- CI/CD and cloud deployment.
- Carefully justified service extraction if scale or independent deployment requires it.