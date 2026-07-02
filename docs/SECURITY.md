# Security Architecture

This document details the security measures and architecture implemented in the Boane Conecta backend application.

## Password Hashing

User passwords are never stored in plain text. Instead, they are securely hashed using **BCrypt** algorithm. BCrypt is a strong, adaptive hashing function that incorporates a salt, making it resistant to rainbow table attacks and brute-force attempts. The `PasswordEncoder` bean in Spring Security is configured to use BCrypt.

## JWT (JSON Web Tokens)

**JSON Web Tokens (JWT)** are used for stateless authentication. This allows the backend to remain stateless, which is beneficial for scalability.

### JWT Lifecycle
- **Access Tokens:** Short-lived tokens (configured via `app.jwt.access-expiration`) issued upon successful login. These tokens are used to authenticate subsequent requests to protected resources. They contain `userId`, `email`, and `roles` claims.
- **Refresh Tokens:** Longer-lived tokens (configured via `app.jwt.refresh-expiration`) used to obtain new access tokens once the current access token expires. These are cryptographically secure random strings, and their SHA-256 hashes are stored in the database. The raw refresh token is returned to the client only once upon creation.

JWTs are signed using a strong secret key (configured via `JWT_SECRET` environment variable) to ensure their integrity and authenticity. The `JwtService` component handles the generation, validation, and parsing of JWTs. Access tokens include claims for `userId` and `roles`.

## Role-Based Access Control (RBAC)

**Role-Based Access Control (RBAC)** is implemented using Spring Security to manage access to different API endpoints based on the user's assigned roles. The following roles are defined:

*   `SUPER_ADMIN`: Full access to all system functionalities.
*   `ADMIN`: Can manage most institutional modules.
*   `MANAGER`: Can review requests, complaints, payments, appointments, and reports.
*   `EDITOR`: Can manage public content (news, notices, projects, tenders, gallery, FAQs).
*   `EMPLOYEE`: Can process operational workflows (requests, complaints, documents, appointments).
*   `CITIZEN`: Can access only their own resources (profile, requests, documents, complaints, payments, appointments, notifications).

### Public Routes
- `GET /api/v1/health`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/refresh`
- `GET /api/v1/public/**`

### Protected Routes
- `/api/v1/citizen/**`: Requires `CITIZEN` role.
- `/api/v1/admin/**`: Requires `SUPER_ADMIN`, `ADMIN`, `MANAGER`, `EDITOR`, or `EMPLOYEE` roles.
- All other endpoints require authentication.

Access rules are defined in `SecurityConfig` using `requestMatchers` and can be further refined with method-level security annotations (`@PreAuthorize`) in controllers and services.

### Admin Bootstrap
On application startup, `AdminBootstrap` ensures that all defined roles exist in the database and creates a default `SUPER_ADMIN` user if one does not already exist. Default credentials: `admin@boane.gov.mz` / `ChangeMe123!`

## Ownership Checks

For sensitive citizen-specific resources (e.g., `/api/v1/citizen/requests/{id}`), **ownership checks** are enforced in the service layer. This ensures that a `CITIZEN` user can only access or modify resources that belong to them, even if they have a valid token for the `CITIZEN` role.

## CORS (Cross-Origin Resource Sharing)

**CORS** is configured to allow the frontend application to make requests to the backend. The allowed origins are specified in the `application.yml` file, typically using the `FRONTEND_URL` environment variable.

## File Upload Security

File upload functionality includes several security measures to prevent common vulnerabilities:

*   **File Size Validation:** Limits the maximum size of uploaded files to prevent denial-of-service attacks.
*   **MIME Type Validation:** Restricts uploaded files to a predefined list of allowed MIME types (e.g., `application/pdf`, `image/png`, `image/jpeg`) to prevent execution of malicious scripts.
*   **Path Traversal Prevention:** Internal filenames are generated and stored, and file paths are carefully constructed to prevent attackers from accessing arbitrary files on the server.
*   **Authorization for Download:** Download endpoints require authentication and perform ownership/admin checks to ensure only authorized users can access specific documents.

## Audit Logs

An **audit logging** mechanism is in place to record significant security-related events and user actions. This includes:

*   User authentication attempts.
*   Changes to user roles or permissions.
*   Creation, update, or deletion of sensitive data.
*   IP address and user agent of the actor.

Audit logs are stored in the `audit_logs` table and are crucial for security monitoring, incident response, and compliance.

## Rate Limiting Recommendation

While not implemented in this initial version, it is highly recommended to implement **rate limiting** on authentication endpoints (e.g., login, registration) to mitigate brute-force attacks and credential stuffing. This can be achieved using external tools (e.g., API Gateway, WAF) or a dedicated library within the application (e.g., using Redis for tracking request counts).
