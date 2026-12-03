# CloudVault Day 6 — Sharing and Access Control

## Configuration

Add this to `application.properties` (or set the equivalent environment-backed property):

```properties
app.sharing.public-base-url=${APP_PUBLIC_BASE_URL:http://localhost:8080}
```

Set `APP_PUBLIC_BASE_URL` to the backend's externally reachable base URL in deployment. The value is used only to construct the share URL returned when a link is created.

## Database

The `FileShare` entity adds `revoked_at`. If Hibernate schema update is enabled, it can add the column automatically. Otherwise apply:

`src/main/resources/db/migration/V6__file_sharing_revocation.sql`

The script is PostgreSQL-compatible. If Flyway is not configured in this project, run the SQL manually against the CloudVault database; placing a migration file in the project does not execute it by itself.

## Endpoints

All owner-management endpoints require a JWT:

- `POST /api/files/{fileId}/shares/email` — body: `{"email":"recipient@example.com","permission":"VIEW","expiresAt":null}`
- `POST /api/files/{fileId}/shares/link` — body: `{"permission":"DOWNLOAD","expiresAt":null}`
- `GET /api/files/{fileId}/shares`
- `DELETE /api/shares/{shareId}`

Public-link access does not require a JWT:

- `GET /api/shared/{token}` — metadata
- `GET /api/shared/{token}/download` — download (requires DOWNLOAD, EDIT, or SHARE)

Email-share access requires the recipient's JWT and matching account email:

- `GET /api/shared/email/{fileId}` — metadata
- `GET /api/shared/email/{fileId}/download` — download (requires DOWNLOAD, EDIT, or SHARE)

## Permission behavior

- `VIEW`: metadata only
- `DOWNLOAD`: metadata and download
- `EDIT`: metadata and download; reserved for edit operations when those are added
- `SHARE`: metadata and download; reserved for delegated share operations when those are added

The existing project does not yet expose shared-file edit or delegated-share operations, so those permissions do not grant extra operations today.

## Security notes

- Link tokens contain 256 bits of randomness from `SecureRandom` and are URL-safe Base64 encoded.
- Only a SHA-256 hash of a public token is stored in `file_shares.token_hash`.
- A raw token is returned only once, when creating the link. Save it; it cannot be reconstructed from the database hash.
- Expired, revoked, invalid, wrong-type, and insufficient-permission links all return the same not-found response to avoid disclosing private share/file metadata.
- Revocation sets `revoked_at`; it does not delete the share record.
- Email sharing is restricted to an existing CloudVault account. No email notification is sent by this implementation.

## Test

Run from the backend project directory:

```powershell
.\mvnw.cmd clean test
```

`SharingServiceTest` covers invalid, expired, revoked, view-only download denial, and valid metadata access. Also manually verify email recipient mismatch, owner-only share management, and full endpoint behavior with two test accounts in Swagger/Postman.
