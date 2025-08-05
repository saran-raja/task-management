# Java Spring Boot Task Management API Project Plan

This document outlines the detailed tasks required to implement the Task Management REST API using Java Spring Boot, based on the provided requirements.

---

## 1. Project Initialization
- [x] Set up a new Spring Boot project (Maven/Gradle)
- [x] Configure Java version (21)
- [x] Use Spring Boot 3.3.x (latest minor)
- [x] Use Spring Security 6.x (compatible with Spring Boot 3.3.x)
- [x] Set up unified project structure: shared folders for config, entity, repository, service, service/impl, payload, request, response, dto, mapper, utility, exception (no domain-specific folders)
- [x] Use Lombok for all POJOs, DTOs, request/response, and service classes where applicable

**Note:**
All features share the same flat package structure. Do not create separate folders for each domain/module. Marker, interface, and exception classes do not use Lombok.
- [x] Initialize Git repository and .gitignore
- [x] Configure application properties (dev, prod)
- [x] Set up database (PostgreSQL)
- [x] Configure Flyway/Liquibase for DB migrations

## 2. Authentication & Authorization
### 2.1 Authentication
- [x] Implement user registration (email/username, password, validation)
- [x] Email verification flow (send/verify token)
- [x] Password strength validation
- [x] Implement JWT-based login
- [x] Refresh token mechanism
- [x] Account lockout after failed attempts
 

### 2.2 Authorization
- [x] Implement Role-Based Access Control (RBAC)
- [x] Define user roles and permissions (Admin, Project Manager, Team Member, Guest)
- [ ] Resource-level permissions (own vs team tasks)

## 3. User Management
- [x] CRUD endpoints for user profile
- [x] Change password flow
- [ ] Reset password flow
- [x] Admin: delete user
- [x] User fields: UUID, email, username, names, avatar, role, timestamps, status, last login

## 4. Task Management
### 4.1 Task CRUD
- [x] Endpoints: create, list (filter, paginate, sort), get, update, delete, patch status
- [x] Task fields: UUID, title, description (markdown), status, priority, due date, estimated/actual hours, created by, assigned to, project, tags, attachments, timestamps
- [x] Sub-tasks support
- [x] Task dependencies
- [ ] Recurring tasks
- [ ] Task templates
- [ ] Bulk operations

## 5. Project Management
- [x] CRUD endpoints for projects
- [x] Project fields: UUID, name, description, status, dates, owner, team, timestamps
- [x] Add/remove project members

## 6. Team & Collaboration
- [x] CRUD endpoints for teams
- [x] Add/remove team members
- [x] Task comments: add, list, edit, delete
- [x] Notifications: get, mark as read, preferences

## 7. Search & Filtering
- [x] Global search endpoint
- [x] Advanced task search
- [x] Filter by status, priority, assignee, date, project, team, tags
- [x] Full-text search

## 8. Reports & Analytics
- [x] Productivity metrics
- [x] Project summary
- [x] Overdue tasks
- [x] Team workload

## 9. Technical Requirements
- [x] Java 21
- [x] Spring Boot 3.3.x
- [x] Spring Security 6.x
- [x] RESTful API design
- [x] JSON request/response
- [x] HTTP status codes
- [ ] API versioning
- [x] CORS configuration
- [ ] HTTPS only
- [ ] Rate limiting
- [x] Input validation/sanitization
- [x] SQL injection/XSS protection
- [ ] API key management (external integrations)
- [x] Pagination for list endpoints
- [ ] Response caching
- [x] DB indexing
- [ ] Async processing for heavy ops
- [x] Dockerfile for app containerization
- [x] docker-compose.yml for local development (app + DB)
- [x] Local development and deployment with Docker Compose

## 10. Documentation
- [x] OpenAPI/Swagger spec
- [x] API documentation portal
- [x] Code examples
- [x] Postman collection

## 11. Error Handling
- [x] Standard error response format
- [x] Global exception handler

---

**Milestones:**
1. Project setup & DB schema
2. Auth & user management
3. Task/project/team CRUD
4. Advanced features (search, analytics, notifications)
5. Docs & deployment

**Notes:**
- Prioritize security and code quality
- Write unit/integration tests for all modules
- Use CI/CD for build and deployment
