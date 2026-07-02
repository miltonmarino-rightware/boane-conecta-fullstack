# Boane Conecta Fullstack

This repository contains the full-stack application for Boane Conecta, an institutional municipal/citizen services platform. It comprises a React/Vite/TypeScript frontend and a new Java Spring Boot backend.

## Repository Structure

```
boane-conecta-fullstack/
├── frontend/             # Existing React frontend application
├── backend/              # New Java Spring Boot backend application
├── docker-compose.yml    # Docker Compose for local development
├── .env.example          # Example environment variables
├── .gitignore            # Git ignore file
└── docs/                 # Project documentation
    ├── ARCHITECTURE.md
    ├── API_CONTRACT.md
    ├── DATABASE.md
    ├── SECURITY.md
    └── DEPLOYMENT.md
```

## Stack

### Frontend

*   **Framework:** React
*   **Build Tool:** Vite
*   **Language:** TypeScript

### Backend

*   **Language:** Java 21
*   **Framework:** Spring Boot 3.x
*   **Build Tool:** Maven
*   **Database:** PostgreSQL
*   **Persistence:** Spring Data JPA / Hibernate
*   **Database Migration:** Flyway
*   **Security:** Spring Security, JWT access tokens, refresh tokens, BCrypt password hashing, role-based access control
*   **Validation:** Bean Validation / Jakarta Validation

## How to Run the Full System (Docker Compose)

This method uses Docker Compose to run both the backend and a PostgreSQL database. The frontend can then be run separately and configured to connect to the backend.

1.  **Copy Environment Variables:**
    ```bash
    cp .env.example .env
    ```
    Edit the `.env` file to configure your database and JWT settings.

2.  **Start Services:**
    ```bash
    docker-compose up --build
    ```
    This will build the backend Docker image, start the PostgreSQL container, and run the backend application.

3.  **Run Frontend:**
    Navigate to the `frontend` directory and follow its `README.md` instructions. Typically:
    ```bash
    cd frontend
    npm install
    npm run dev
    ```

## How to Run Backend Only

1.  **Ensure PostgreSQL is running:** You can use the `docker-compose up -d postgres` command from the root directory if you don't have a local PostgreSQL instance.
2.  **Configure Environment Variables:** Ensure your `.env` file has the correct database connection details.
3.  **Run Spring Boot Application:**
    ```bash
    cd backend
    ./mvnw spring-boot:run
    ```

## How to Run Frontend Only

Navigate to the `frontend` directory and follow its `README.md` instructions. Typically:

```bash
cd frontend
npm install
npm run dev
```

## Environment Variables

Copy `.env.example` to `.env` and fill in the values. These variables are used by `docker-compose.yml` and the backend application.

```bash
cp .env.example .env
```

## Default Admin Credentials

For initial setup and testing, a `SUPER_ADMIN` user is created with the following credentials:

*   **Email:** `admin@boane.gov.mz`
*   **Password:** `ChangeMe123!`

**Important:** Change this password immediately in a production environment.

## Authentication Flow

The application uses a JWT-based authentication system with both access and refresh tokens.

### Registration
*   **Endpoint:** `POST /api/v1/auth/register`
*   **Description:** Registers a new user with the `CITIZEN` role.
*   **Request Body:**
    ```json
    {
      "fullName": "John Doe",
      "email": "john.doe@example.com",
      "password": "securePassword123"
    }
    ```
*   **Response:** Returns an access token, refresh token, and user information.

### Login
*   **Endpoint:** `POST /api/v1/auth/login`
*   **Description:** Authenticates a user and provides access and refresh tokens.
*   **Request Body:**
    ```json
    {
      "email": "john.doe@example.com",
      "password": "securePassword123"
    }
    ```
*   **Response:** Returns an access token, refresh token, and user information.

### Token Refresh
*   **Endpoint:** `POST /api/v1/auth/refresh`
*   **Description:** Uses a valid refresh token to obtain a new access token.
*   **Request Body:**
    ```json
    {
      "refreshToken": "<your_refresh_token>"
    }
    ```
*   **Response:** Returns a new access token and the same refresh token.

### Logout
*   **Endpoint:** `POST /api/v1/auth/logout`
*   **Description:** Revokes the current user's refresh token, effectively logging them out.
*   **Authentication:** Requires a valid access token in the `Authorization` header.

### Example cURL Commands

#### Register
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
-H "Content-Type: application/json" \
-d '{ "fullName": "Test User", "email": "test@example.com", "password": "password123" }'
```

#### Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
-H "Content-Type: application/json" \
-d '{ "email": "test@example.com", "password": "password123" }'
```

#### Refresh Token
```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
-H "Content-Type: application/json" \
-d '{ "refreshToken": "<REFRESH_TOKEN_FROM_LOGIN>" }'
```

#### Access Protected Endpoint (e.g., Health Check with Auth)
```bash
curl -X GET http://localhost:8080/api/v1/health \
-H "Authorization: Bearer <ACCESS_TOKEN_FROM_LOGIN_OR_REFRESH>"
```

## API Overview

The backend exposes a REST API under the `/api/v1` prefix. Refer to `docs/API_CONTRACT.md` for a detailed list of endpoints, request/response formats, and authentication requirements.

## Troubleshooting

*   **Database connection issues:** Ensure your PostgreSQL container is running and accessible. Check the `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD` in your `.env` file.
*   **Backend startup failures:** Review the backend logs for error messages. Common issues include incorrect database configuration or missing dependencies.
*   **Frontend build errors:** Ensure all frontend dependencies are installed (`npm install`) and check for any syntax errors in the frontend code.

## Next Steps for Frontend Integration

The frontend currently contains Supabase integration. The next step is to modify the frontend to consume the new backend REST API. This involves:

1.  **Updating API calls:** Replace Supabase client calls with HTTP requests to the new Spring Boot backend endpoints.
2.  **Authentication flow:** Integrate the frontend with the JWT-based authentication and refresh token mechanism provided by the backend.
3.  **Data models:** Adjust frontend data models (interfaces/types) to match the backend DTOs.
4.  **Error handling:** Implement consistent error handling based on the backend's API response standard.

Refer to `docs/API_CONTRACT.md` for detailed backend API specifications.
