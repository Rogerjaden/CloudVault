# ☁️ CloudVault

**A Secure, Scalable Cloud File Storage and Sharing Platform**

CloudVault is a full-stack cloud storage application built with **Spring Boot, React, and PostgreSQL**. It enables users to securely upload, organize, manage, and share files through a centralized platform.

Designed with backend engineering principles in mind, CloudVault focuses on secure authentication, access control, storage management, file-sharing permissions, and scalable architecture.

---

## 🚀 Features

### 🔐 Authentication & Security
- User registration and login.
- JWT-based authentication.
- Secure password hashing.
- Role-based access control.
- Protected REST APIs.
- Restricted administrator registration.

### 📁 File Management
- Upload and download files.
- Create and manage nested folders.
- Rename and delete files.
- Search files and folders.
- File metadata management.
- Configurable file size restrictions.

### 🤝 File Sharing
- Share files with other users through email.
- Generate public sharing links.
- Manage file-sharing permissions.
- Control access to shared resources.
- View files shared with you.

### 💾 Storage Management
- User-specific storage quotas.
- Storage usage tracking.
- File size validation.
- Local file-system storage.
- PostgreSQL-based metadata persistence.

### 🛡️ Access Control
- Three platform roles.
- Ownership-based authorization.
- Permission validation for shared files.
- Secure file access and download endpoints.

---

## 🛠️ Tech Stack

| Category | Technologies |
|---|---|
| Backend | Java, Spring Boot |
| Security | Spring Security, JWT |
| ORM | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Frontend | React, JavaScript |
| Build Tool | Maven |
| API Documentation | Swagger / OpenAPI |
| Testing | JUnit 5, Mockito, Spring Boot Test |
| Version Control | Git, GitHub |

---

## 🏗️ Architecture

CloudVault follows a layered monolithic architecture, separating application responsibilities into independent layers.

```text
                  React Frontend
                        |
                        | REST API
                        |
                Spring Boot Backend
                        |
          +-------------+-------------+
          |             |             |
      Controller     Service       Security
          |             |             |
          +-------------+-------------+
                        |
                  Repository
                        |
                 Spring Data JPA
                        |
                   PostgreSQL
                        |
              Local File Storage
```

### Backend Architecture

- **Controller Layer:** Handles HTTP requests and API responses.
- **Service Layer:** Contains business logic and application rules.
- **Repository Layer:** Handles database operations through Spring Data JPA.
- **Security Layer:** Manages JWT authentication and authorization.
- **Storage Layer:** Handles physical file storage and retrieval.

---

## 📂 Project Structure

```text
CloudVault/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── pom.xml
│   └── mvnw
│
├── frontend/
│   ├── src/
│   ├── public/
│   ├── package.json
│   └── vite.config.js
│
├── docs/
│   ├── requirements.md
│   ├── architecture.md
│   └── api-contracts.md
│
└── README.md
```

---

## ⚙️ Getting Started

### Prerequisites

Make sure you have installed:

- Java 17 or compatible configured project JDK
- Node.js and npm
- PostgreSQL database
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/Rogerjaden/CloudVault.git

cd CloudVault
```

### 2. Backend Setup

```bash
cd backend
```

Configure your database and application environment variables.

Example configuration:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update

jwt.secret=${JWT_SECRET}
```

Start the backend:

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

### 3. Frontend Setup

Open another terminal:

```bash
cd frontend

npm install
```

Configure the frontend API URL in `.env`:

```env
VITE_API_BASE_URL=http://localhost:8080
```

Start the frontend:

```bash
npm run dev
```

---

## 🧪 Testing

CloudVault uses the following testing technologies:

- JUnit 5 for unit testing.
- Mockito for service-layer dependency mocking.
- Spring Boot Test for application integration testing.
- Repository and API testing.

Run backend tests:

```bash
cd backend

./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```

---

## 🔒 Security Considerations

- JWT-based stateless authentication.
- Password hashing using Spring Security.
- Role-based authorization.
- File ownership validation.
- Sharing permission verification.
- Environment-based secret configuration.
- Storage quota enforcement.

---

## 🗺️ Future Enhancements

- Redis caching and distributed coordination.
- File version history.
- Cloud object storage integration (AWS S3).
- Docker containerization.
- Advanced file preview and thumbnail generation.
- Background processing for large files.
- Improved observability and monitoring.

---

## 🎯 Engineering Concepts Demonstrated

CloudVault explores practical backend engineering concepts:

- RESTful API design.
- Layered architecture.
- Authentication and authorization.
- Database relationships and constraints.
- Transaction management.
- File upload and download handling.
- Resource ownership and access control.
- Storage quota management.
- Unit and integration testing.
- Scalable backend design.

---

## 👨‍💻 Author

**Roger Jaden**

- GitHub: [@Rogerjaden](https://github.com/Rogerjaden)
- Portfolio: [rogerjaden-portfolio](https://rogerjaden-portfolio.onrender.com/)

---

⭐ If you find this project interesting, consider giving it a star!