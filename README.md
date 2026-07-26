# 🛠️ Service Tool — CMMS + CRM System for Forklift Service Management

## 📘 Overview

**Service Tool** is a web-based information system designed as a combined **CMMS**
(Computerized Maintenance Management System) and **CRM** (Customer Relationship Management)
platform for a company that sells, rents, and services forklifts and warehouse equipment.

The system provides a centralized environment where clients, service managers, service coordinators,
and administrators can manage equipment, customer data, service requests, communication, and documentation
within a single application.

This project was developed as part of a 2026 bachelor’s thesis and focuses on the complete design and
implementation of the backend, frontend, database model, deployment, and overall system architecture.

---

## 👥 User Roles & Capabilities

### 🔧 Service Manager

- Is assigned to specific company locations
- Manages client companies and their contact persons
- Has access to the full history of service requests
- Communicates with clients through the integrated chat

### 📦 Service Coordinator

- Is assigned to specific company locations
- Manages forklifts, including technical parameters, documents, and lifecycle information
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
- Manages system-wide configuration and reference data

---

## 🚀 Features

### 🧩 Core Functionality

- **Equipment management** — stores technical parameters, documents, and operational history
- **Client company management** — manages companies, contacts, and locations
- **Service request processing** — supports creating, assigning, tracking, and resolving service requests
- **Document management** — enables uploading and viewing manuals, certificates, service reports, and related files
- **Role-based access control** — restricts system functionality according to user roles and assigned locations

### 💬 Communication & Notifications

- **Real-time chat** between clients and the service department
- **Internal status updates** for service request processing
- **Email notifications** for account creation, service request updates, and other system events

### 🎨 Frontend & UX

- Custom-built **React + TypeScript** frontend
- Unified and visually consistent user interface
- Design aligned with the company’s corporate identity
- Desktop-oriented interface for efficient use by service staff and customers

---

## 🧱 Tech Stack

| Layer                       | Technology                                          |
|-----------------------------|-----------------------------------------------------|
| **Backend**                 | Java, Spring Boot, Spring Data JPA, Spring Security |
| **Frontend**                | React, TypeScript, Vite                             |
| **Database**                | PostgreSQL, Flyway                                  |
| **File Storage**            | MinIO                                               |
| **Messaging**               | RabbitMQ, AMQP                                      |
| **Real-time Communication** | WebSocket, STOMP, SockJS                            |
| **Containerization**        | Docker, Docker Compose                              |
| **Build Tools**             | Maven                                               |
| **Config Documentation**       | Swagger, OpenAPI                                    |
| **Authentication**          | JWT-based authentication                            |

---

## ⚙️ Setup and Run

### Prerequisites

- Docker and Docker Compose
- Optional: Java 21+ and Node.js 20+ for running services locally without Docker

### 1️⃣ Clone the repository

Clone the repository and open the project root directory.

```bash
git clone https://gitlab.fit.cvut.cz/gaidumax/service-tool-bachelor-project.git
cd service-tool-bachelor-project
```

### 2️⃣ Configure environment variables

Before starting the application, prepare two environment files in the root directory of the project: `.deploy.env` and
`.env`.

The `.deploy.env` file is used by Docker Compose when resolving image names. It contains deployment-level variables,
especially `IMAGE_REGISTRY` and `IMAGE_TAG`, which define which Docker images should be used for the frontend and
backend services.

The `.env` file is passed to individual containers through the `env_file` directive in `docker-compose.yml`. It contains
runtime configuration used by the backend services and infrastructure components, including database credentials,
RabbitMQ credentials, MinIO credentials, JWT configuration, SMTP settings, and other service-specific properties.

If the repository contains example environment files, they can be used as templates. Copy them, rename them to
`.deploy.env` and `.env`, and update the values according to your local or deployment environment.

### 3️⃣ Build and start all services

Start the complete application stack using Docker Compose.

The deployment environment file should be passed explicitly using the `--env-file .deploy.env` option. Docker Compose
uses this file to resolve variables such as `IMAGE_REGISTRY` and `IMAGE_TAG`. The runtime `.env` file is then loaded by
the services defined in `docker-compose.yml`.

```bash
docker compose --env-file .deploy.env up --build
```

This will start:

- Spring Boot backend microservices:
    - Root Service — `http://localhost:8080`
    - Security Service — `http://localhost:8090`
    - Chat Service — `http://localhost:8081`
    - Notification Service — `http://localhost:8082`

- React frontend — `http://localhost:3000`
- PostgreSQL database — `localhost:5432`
- MinIO object storage
- RabbitMQ message broker

### 4️⃣ Access the app

- **Frontend**: `http://localhost:3000`

- **Config documentation**:
    - Root Service: `http://localhost:8080/root/swagger-ui.html`
    - Security Service: `http://localhost:8090/security/swagger-ui.html`
    - Chat Service: `http://localhost:8081/chats/swagger-ui.html`
    - Notification Service: `http://localhost:8082/notification/swagger-ui.html`

## 📖 Future Plans

- Advanced reporting and export module
- Extended CMMS functionality for preventive maintenance, inspections, work orders, and scheduled tasks
- Extended CRM functionality with communication history, activity tracking, and analytics
- Equipment performance dashboard with KPIs and service statistics
- More fine-grained RBAC model
- Bulk import of equipment and customer data
- Mobile-friendly responsive version

# 🧑‍💻 Author

**Maksym Gaiduchek**

Bachelor’s Thesis Project — 2026  
Faculty of Information Technology, Czech Technical University in Prague
