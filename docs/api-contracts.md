# CloudVault — API Contracts

**Version:** 1.0  
**Status:** MVP Design  
**Base URL:** `/api`

## 1. Overview

CloudVault exposes RESTful APIs for authenticated users to manage files, folders, and sharing permissions.

### API conventions

- Base path: `/api`
- Data format: JSON
- Authentication: JWT Bearer Token
- File uploads: `multipart/form-data`
- File downloads: Binary response with an appropriate content type
- Date format: ISO 8601 UTC

Protected endpoints require:

```http
Authorization: Bearer <access_token>
```

### Standard success response

```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": {}
}
```

### Standard error response

```json
{
  "success": false,
  "message": "Resource not found",
  "errorCode": "RESOURCE_NOT_FOUND",
  "timestamp": "2026-11-11T10:30:00Z",
  "path": "/api/files/123"
}
```

---

## 2. Authentication APIs

### 2.1 Register User

**POST** `/auth/register`  
Authentication: Not required.

Request:

```json
{
  "name": "Roger",
  "email": "roger@example.com",
  "password": "StrongPassword123!"
}
```

Success: `201 Created`

Response:

```json
{
  "success": true,
  "message": "Registration successful",
  "data": {
    "id": 1,
    "name": "Roger",
    "email": "roger@example.com"
  }
}
```

Possible errors: `400 Bad Request` for invalid input; `409 Conflict` for an already registered email.

### 2.2 Login

**POST** `/auth/login`  
Authentication: Not required.

Request:

```json
{
  "email": "roger@example.com",
  "password": "StrongPassword123!"
}
```

Success: `200 OK`

Response:

```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "<jwt>",
    "tokenType": "Bearer",
    "expiresIn": 900,
    "user": {
      "id": 1,
      "name": "Roger",
      "email": "roger@example.com"
    }
  }
}
```

Possible errors: `400 Bad Request`; `401 Unauthorized` for invalid credentials.

### 2.3 Logout

**POST** `/auth/logout`  
Authentication: Required.

Success: `204 No Content`.

The server shall revoke the relevant refresh-token session, if refresh tokens are implemented. If access-token revocation is implemented, its identifier shall remain revoked until token expiration. A stateless access JWT cannot be invalidated merely by deleting it from the client.

### 2.4 Get Current User

**GET** `/auth/me`  
Authentication: Required.

Success: `200 OK`.

Returns the authenticated user's ID, name, and email.

---

## 3. Folder APIs

### 3.1 Create Folder

**POST** `/folders`  
Authentication: Required.

Request:

```json
{
  "name": "Projects",
  "parentFolderId": null
}
```

For a nested folder:

```json
{
  "name": "CloudVault",
  "parentFolderId": 10
}
```

Success: `201 Created`.

The response contains the new folder's ID, name, parent ID, owner ID, and creation timestamp.

Possible errors: `400 Bad Request` for invalid names; `403 Forbidden` or `404 Not Found` if the supplied parent folder is not accessible.

### 3.2 List Folder Contents

**GET** `/folders/{folderId}/contents`  
Authentication: Required.

Query parameters:

- `page` — page number, default `0`
- `size` — page size, default `20`
- `sort` — sorting option, default `name,asc`

Success: `200 OK`.

Returns folder metadata, child folders, files, and pagination metadata. Root-level contents are retrieved using:

**GET** `/folders/root/contents`

Possible errors: `401 Unauthorized`, `403 Forbidden`, `404 Not Found`.

### 3.3 Get Folder Details

**GET** `/folders/{folderId}`  
Authentication: Required.

Success: `200 OK`.

Returns folder metadata and parent-folder information.

### 3.4 Rename Folder

**PATCH** `/folders/{folderId}`  
Authentication: Required.

Request:

```json
{
  "name": "Updated Projects"
}
```

Success: `200 OK`.

Possible errors: `400 Bad Request`, `403 Forbidden`, `404 Not Found`.

### 3.5 Delete Folder

**DELETE** `/folders/{folderId}`  
Authentication: Required.

Success: `204 No Content`.

Business rules:

- Deletion is recursive.
- Descendant folders and their files are deleted.
- Associated file shares are revoked.
- Associated storage objects are permanently removed, subject to reliable cleanup handling.
- Users cannot delete another user's folders.

---

## 4. File APIs

### 4.1 Upload File

**POST** `/files/upload`  
Authentication: Required.  
Content-Type: `multipart/form-data`.

| Field | Type | Required |
|---|---|---|
| `file` | MultipartFile | Yes |
| `folderId` | Long | No |

Success: `201 Created`.

Example response:

```json
{
  "success": true,
  "message": "File uploaded successfully",
  "data": {
    "id": 101,
    "name": "resume.pdf",
    "size": 245760,
    "contentType": "application/pdf",
    "folderId": 15,
    "createdAt": "2026-11-11T10:30:00Z"
  }
}
```

Possible errors:

- `400 Bad Request` — invalid file or request
- `401 Unauthorized` — authentication required
- `403 Forbidden` — no permission to upload into folder
- `413 Content Too Large` — file exceeds configured limit
- `415 Unsupported Media Type` — unsupported content type
- `500 Internal Server Error` — storage failure

### 4.2 List Files

**GET** `/files`  
Authentication: Required.

Query parameters:

- `folderId` — optional folder filter
- `page` — default `0`
- `size` — default `20`
- `sort` — default `createdAt,desc`

Success: `200 OK`.

Returns paginated file metadata visible to the authenticated user.

### 4.3 Get File Details

**GET** `/files/{fileId}`  
Authentication: Required.

Success: `200 OK`.

Returns file metadata if the user owns the file or has authorized access.

### 4.4 Download File

**GET** `/files/{fileId}/download`  
Authentication: Required.

Success: `200 OK`.

Returns binary content with an appropriate `Content-Type` and a safe `Content-Disposition` filename.

Possible errors: `401 Unauthorized`, `403 Forbidden`, `404 Not Found`, `410 Gone`.

### 4.5 Delete File

**DELETE** `/files/{fileId}`  
Authentication: Required.

Success: `204 No Content`.

Business rules:

- Only the owner can delete a file.
- Associated sharing permissions are revoked.
- File content is permanently removed from storage.
- Cleanup failures are handled through a retryable cleanup mechanism.

---

## 5. File Sharing APIs

CloudVault supports direct sharing with a recipient email address and link-based sharing using a secure, revocable token.

### 5.1 Share File With User

**POST** `/files/{fileId}/shares`  
Authentication: Required.

Request:

```json
{
  "recipientEmail": "recipient@example.com",
  "permission": "READ"
}
```

Success: `201 Created`.

Response:

```json
{
  "success": true,
  "message": "File shared successfully",
  "data": {
    "shareId": 501,
    "fileId": 101,
    "recipientEmail": "recipient@example.com",
    "permission": "READ",
    "createdAt": "2026-11-11T10:30:00Z"
  }
}
```

Possible errors: `400 Bad Request`, `403 Forbidden`, `404 Not Found`, `409 Conflict`.

The initial MVP supports `READ` permission. `WRITE` permission can be introduced later with explicit authorization rules.

### 5.2 Generate Shareable Link

**POST** `/files/{fileId}/shares/link`  
Authentication: Required.

Request:

```json
{
  "permission": "READ",
  "expiresInHours": 24
}
```

Success: `201 Created`.

Response:

```json
{
  "success": true,
  "data": {
    "shareId": 502,
    "shareUrl": "https://cloudvault.example/share/<token>",
    "permission": "READ",
    "expiresAt": "2026-11-12T10:30:00Z"
  }
}
```

Security requirements:

- Generate a cryptographically secure random token.
- Store only its hash in the database.
- Return the raw token only during creation.
- Enforce expiration and revocation on the backend.
- Never expose the stored token hash.

### 5.3 Access Shared File

**GET** `/shares/{token}`  
Authentication: Not required for link-based sharing.

Success: `200 OK`.

Returns authorized file metadata and sharing details. The token must be validated for existence, expiration, and revocation.

### 5.4 Download Shared File

**GET** `/shares/{token}/download`  
Authentication: Not required for link-based sharing.

Success: `200 OK`.

Returns file content only if the link is valid, unexpired, and not revoked.

Direct recipient sharing requires the recipient to authenticate.

### 5.5 List File Shares

**GET** `/files/{fileId}/shares`  
Authentication: Required. Owner only.

Success: `200 OK`.

Returns sharing records, including their status and expiration information. Never return stored token hashes.

### 5.6 Revoke Share

**DELETE** `/shares/{shareId}`  
Authentication: Required. Owner only.

Success: `204 No Content`.

Revoked shares shall immediately stop granting access.

---

## 6. Authorization Matrix

| Operation | Owner | Direct recipient (READ) | Link holder (READ) |
|---|---|---|---|
| View file metadata | Yes | Yes | Yes |
| Download file | Yes | Yes | Yes |
| Upload file | Yes | No | No |
| Rename file | Yes | No | No |
| Delete file | Yes | No | No |
| Share file | Yes | No | No |
| Revoke share | Yes | No | No |

Private folders and unrelated files are never accessible through a file share.

---

## 7. HTTP Status Code Standards

| Status | Meaning |
|---|---|
| 200 | Successful retrieval or update |
| 201 | Resource created |
| 204 | Successful operation without response body |
| 400 | Invalid request or validation failure |
| 401 | Authentication required or invalid |
| 403 | Authenticated but unauthorized |
| 404 | Resource not found |
| 409 | Conflict or duplicate operation |
| 410 | Resource or share permanently unavailable |
| 413 | Request/file too large |
| 415 | Unsupported media type |
| 429 | Rate limit exceeded |
| 500 | Unexpected server error |

---

## 8. API Design Principles

- Use resource-oriented REST endpoints.
- Use DTOs rather than exposing JPA entities.
- Validate all request inputs.
- Enforce authorization in backend services.
- Use pagination for collection endpoints.
- Use consistent error response structures.
- Never expose internal storage keys to unauthorized clients.
- Make upload and deletion operations safe against partial failures.
- Ensure shared links cannot bypass file ownership and permission checks.

---

## 9. Future API Enhancements

Not part of the initial MVP:

- File version history.
- Chunked uploads and resumable uploads.
- File search and advanced filtering.
- Bulk file operations.
- User activity and audit logs.
- Storage usage and quota management.
- Notification APIs.
