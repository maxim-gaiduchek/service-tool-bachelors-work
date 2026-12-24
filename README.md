# 🛠️ Service Tool — CMMS + CRM System for Forklift Service Management

## 📘 Overview

**Service Tool** is a web-based information system designed as a combined **CMMS**
(Computerized Maintenance Management System) and **CRM** (Customer Relationship Management)
platform for a company that sells, rents, and services trucks and warehouse equipment.

The system provides a centralized environment where clients, service managers, service coordinators,
and administrators can manage equipment, customer data, service requests, communication, and documentation
within a single application.

This project was developed as part of a 2026 bachelor’s thesis and focuses on the complete design and
implementation of the backend, frontend, database model, deployment, and overall system architecture.

---

## 👥 User Roles & Capabilities

### 🔧 Service Manager

- Has access to all client companies, their equipment and service requests (not limited by region)
- Manages client companies and their contact persons
- Has access to the full history of service requests
- Communicates with clients through the integrated chat

### 📦 Service Coordinator

- Is assigned to one or more regions and works with the companies, locations and equipment within them
- Manages trucks and attachments, including technical parameters, documents, and lifecycle information
- Hands over equipment to clients
- Processes and manages service requests
- Communicates with clients through the integrated chat
- Has access to the full history of service operations

### 👤 Client Contact Person

- Views equipment assigned to their company
- Creates service requests for assigned equipment
- Communicates with the service department in real time
- Monitors equipment records and related service actions

### 🛡️ Administrator

- Has the highest level of access within the system
- Has the permissions of both service managers and service coordinators
- Creates and manages employees
- Creates client companies and their contact persons
- Manages regions and locations
- Manages system-wide configuration and reference data (equipment types, manufacturers, service request
  types and statuses)

---

## 🚀 Features

### 🧩 Core Functionality

- **Equipment management** — stores technical parameters, documents, and operational history
- **Client company management** — manages companies, contacts, and locations
- **Service request processing** — supports creating, assigning, tracking, and resolving service requests
- **Document management** — enables uploading and viewing manuals, certificates, service reports, and related files
- **Role-based access control** — restricts system functionality according to user roles and assigned regions
- **Change history** — audit log of changes made to the main domain entities

### 💬 Communication & Notifications

- **Real-time chat** between clients and the service department, bound to service requests
- **Internal status updates** for service request processing
- **Email notifications** for account creation (credentials or registration link), password recovery and new
  service requests

### 🎨 Frontend & UX

- Custom-built **React + TypeScript** frontend
- Unified and visually consistent user interface
- Light and dark themes
- Desktop-oriented interface for efficient use by service staff and customers
- Multilingual interface — English, Czech and Ukrainian

---

## 🧱 Tech Stack

| Layer                       | Technology                                                                                            |
|-----------------------------|-------------------------------------------------------------------------------------------------------|
| **Backend**                 | Java 25, Spring Boot 4.2, Spring Data JPA, Spring Security, Spring Cloud OpenFeign, MapStruct, Lombok |
| **Frontend**                | React 19, TypeScript, Vite, Ant Design, TanStack React Query, React Router, i18next                   |
| **Database**                | PostgreSQL, Flyway                                                                                    |
| **File Storage**            | Amazon S3 (LocalStack locally)                                                                        |
| **Messaging**               | RabbitMQ, AMQP, Amazon SQS (LocalStack locally)                                                       |
| **Real-time Communication** | WebSocket, STOMP, SockJS                                                                              |
| **E-mail Templates**        | Thymeleaf                                                                                             |
| **Containerization**        | Docker, Docker Compose, Nginx                                                                         |
| **Build Tools / CI**        | Maven, npm, GitLab CI/CD                                                                              |
| **API Documentation**       | Swagger, OpenAPI (springdoc)                                                                          |
| **Authentication**          | JWT access tokens + rotating refresh tokens (HttpOnly cookie), Argon2 password hashing                |
| **Testing**                 | JUnit 5, Mockito, AssertJ, Testcontainers                                                             |

---

## 🗂️ Project Structure

| Module                 | Description                                                                         |
|------------------------|-------------------------------------------------------------------------------------|
| `root-service`         | Main domain service (port 8080, `/root`): companies, locations, equipment, requests |
| `security-service`     | Authentication (port 8090, `/security`): credentials, JWT, registration, recovery   |
| `chats-service`        | Chats bound to service requests (port 8081, `/chats`), WebSocket/STOMP              |
| `notification-service` | E-mail notifications (port 8082, `/notification`)                                   |
| `common-*`             | Shared libraries: security, exceptions/utils, AMQP, WebSocket, documents (S3), SQS  |
| `frontend`             | React single-page application                                                       |

The services share one PostgreSQL database, each in its own schema (`public`, `security`, `chats`), and communicate
via REST (OpenFeign, internal endpoints protected by an API key) and RabbitMQ.

---

## ⚙️ Setup and Run

The whole application runs on one computer with Docker. No AWS account is needed: Amazon S3 and SQS are emulated by
[LocalStack](https://github.com/localstack/localstack), and emails are caught by [Mailpit](https://mailpit.axllent.org).

### Prerequisites

- Docker with Docker Compose, with at least 6 GB of memory available to it
- Free ports `3000`, `4566`, `5432`, `5672`, `15672`, `1025` and `8025`

### Start

```bash
git clone https://github.com/maxim-gaiduchek/service-tool-bachelors-work.git
cd service-tool-bachelors-work
docker compose up -d --build --wait
```

The first start builds all images and downloads the dependencies, so it takes several minutes.

| What                | Address                  | Sign-in           |
|---------------------|--------------------------|-------------------|
| Application         | <http://localhost:3000>  | `123` / `123`     |
| Emails (Mailpit)    | <http://localhost:8025>  | —                 |
| RabbitMQ management | <http://localhost:15672> | `guest` / `guest` |

`123` / `123` is the default administrator created by a database migration.

### Stop

```bash
docker compose down -v
```

`-v` also deletes the database. LocalStack does not keep uploaded files after a restart, so without
`-v` the database would still refer to files that no longer exist.

> The credentials and keys in `docker-compose.yml` and in the `*-local.yml` files are public and only for local use.
> Before running the application on a server, replace all of them and change the default administrator's password.

### How files work without AWS

The services use the regular AWS SDK. When `AWS_ENDPOINT_OVERRIDE` is set, the SDK talks to LocalStack instead of AWS;
when it is empty, it talks to AWS.

1. `docker/localstack/init-aws.sh` creates the bucket, the queue and the S3 → SQS notifications.
2. The browser uploads and downloads files through presigned links `http://localhost:3000/storage/...`, which Nginx
   (`docker/nginx/default.conf`) passes to LocalStack.
3. LocalStack reports each upload to the queue, and `chats-service` marks the message as processed.

### Use real AWS

Clear `AWS_ENDPOINT_OVERRIDE` and `AWS_S3_ENDPOINT` and set `AWS_REGION`, `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`,
`AWS_S3_BUCKET` and `AWS_SQS_S3_QUEUE_URL`. The bucket needs:

- CORS that allows `GET` and `PUT` from the application's address and exposes the `ETag` header
- notifications to the SQS queue for `s3:ObjectCreated:Put` and `s3:ObjectCreated:CompleteMultipartUpload`

---

## 💻 Local Development

Prerequisites: Java 25, Maven 3.9+ and Node.js 22+.

1. Start only the infrastructure:

   ```bash
   docker compose up -d --wait postgres rabbitmq mailpit localstack
   ```

2. Run the backend services from the IDE with the `local` Spring profile. No environment variables are needed.
3. Copy `frontend/.env.example` to `frontend/.env.local`.
4. Start the frontend on <http://localhost:3000>:

   ```bash
   cd frontend && npm ci && npm run dev
   ```

With the `local` profile every request is made as the administrator with all roles. To check roles and access rules, run
the whole stack in Docker.

Swagger UI: `http://localhost:8080/root/swagger-ui.html`, and the same for `8090/security` and `8081/chats`.

### Tests

Integration tests (`*IT`) start PostgreSQL and LocalStack through Testcontainers, so Docker must be running.

```bash
mvn verify "-Dtest=*Test,*Tests,*IT" "-Dsurefire.failIfNoSpecifiedTests=false"
```

```bash
cd frontend && npm run typecheck
```

---

## 🚢 CI/CD and Deployment

`.gitlab-ci.yml` and `ci/` hold a GitLab CI/CD pipeline. It works in GitLab only: GitHub does not run it. The pipeline
tests and builds only the modules affected by a change, deploys `main` to production and `dev` to development, and can
roll one service back.

`deploy/` holds the server side: `docker-compose.yml`, the Nginx configuration and the script that CI calls over SSH.
All domains, buckets and registry paths there are examples.

1. Copy `docker-compose.yml` and `nginx/` from `deploy/` to the server, e.g. to `/opt/service-tool`, and
   `server-deploy.sh` as `deploy.sh`.
2. Copy each `deploy/env/*.env.example` to `env/*.env` and `deploy/.deploy.env.example` to `.deploy.env` on the server,
   and fill in the values.
3. Replace `service-tool.example.com` and `your-bucket-name` in `nginx/conf.d/service-tool.conf`.
4. Add the CI variables `SSH_HOST`, `SSH_USER`, `SSH_PRIVATE_KEY` and `SSH_KNOWN_HOSTS` (the last two of type File) to the
   GitLab project.

## 📖 Future Plans

- Advanced reporting and export module
- Extended CMMS functionality for preventive maintenance, inspections, work orders, and scheduled tasks
- Extended CRM functionality with communication history, activity tracking, and analytics
- Equipment performance dashboard with KPIs and service statistics
- More fine-grained RBAC model
- Bulk import of equipment and customer data

# 🧑‍💻 Author

**Maksym Gaiduchek**

Bachelor’s Thesis Project — 2026  
Faculty of Information Technology, Czech Technical University in Prague
