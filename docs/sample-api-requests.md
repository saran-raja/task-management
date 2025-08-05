# Sample API Requests & Responses

## 1. Authentication

### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "john.doe@example.com",
  "password": "securePassword123"
}

# Response (200 OK)
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expiresIn": 3600
}
```

---

## 2. Tasks

### Create Task
```http
POST /api/tasks
Authorization: Bearer <JWT>
Content-Type: application/json

{
  "title": "Implement user authentication",
  "description": "Add JWT authentication to the API",
  "status": "TODO",
  "priority": "HIGH",
  "dueDate": "2025-08-15T18:00:00Z",
  "projectId": "550e8400-e29b-41d4-a716-446655440000",
  "assignedTo": "550e8400-e29b-41d4-a716-446655440001"
}

# Response (201 Created)
{
  "id": "550e8400-e29b-41d4-a716-446655440002",
  "title": "Implement user authentication",
  "description": "Add JWT authentication to the API",
  "status": "TODO",
  "priority": "HIGH",
  "dueDate": "2025-08-15T18:00:00Z",
  "createdAt": "2025-08-05T14:10:22Z",
  "updatedAt": "2025-08-05T14:10:22Z"
}
```

### Get Task
```http
GET /api/tasks/550e8400-e29b-41d4-a716-446655440002
Authorization: Bearer <JWT>

# Response (200 OK)
{
  "id": "550e8400-e29b-41d4-a716-446655440002",
  "title": "Implement user authentication",
  "description": "Add JWT authentication to the API",
  "status": "TODO",
  "priority": "HIGH",
  "dueDate": "2025-08-15T18:00:00Z",
  "createdAt": "2025-08-05T14:10:22Z",
  "updatedAt": "2025-08-05T14:10:22Z"
}
```

### Search Tasks
```http
GET /api/tasks/search?q=authentication&status=TODO&priority=HIGH
Authorization: Bearer <JWT>

# Response (200 OK)
{
  "content": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440002",
      "title": "Implement user authentication",
      "status": "TODO",
      "priority": "HIGH",
      "dueDate": "2025-08-15T18:00:00Z"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1
}
```

---

## 3. Projects

### Create Project
```http
POST /api/projects
Authorization: Bearer <JWT>
Content-Type: application/json

{
  "name": "Task Management System",
  "description": "A system for managing tasks and projects"
}

# Response (201 Created)
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "Task Management System",
  "description": "A system for managing tasks and projects",
  "status": "ACTIVE",
  "createdAt": "2025-08-05T14:10:22Z",
  "updatedAt": "2025-08-05T14:10:22Z"
}
```

### Add Project Member
```http
POST /api/projects/550e8400-e29b-41d4-a716-446655440000/members
Authorization: Bearer <JWT>
Content-Type: application/json

{
  "userId": "550e8400-e29b-41d4-a716-446655440001"
}

# Response (200 OK)
{
  "message": "User added to project"
}
```

---

## 4. Teams

### Create Team
```http
POST /api/teams
Authorization: Bearer <JWT>
Content-Type: application/json

{
  "name": "Backend Team",
  "description": "Team responsible for backend development"
}

# Response (201 Created)
{
  "id": "660e8400-e29b-41d4-a716-446655440000",
  "name": "Backend Team",
  "description": "Team responsible for backend development",
  "members": ["550e8400-e29b-41d4-a716-446655440000"],
  "createdAt": "2025-08-05T14:10:22Z",
  "updatedAt": "2025-08-05T14:10:22Z"
}
```

---

## 5. Comments

### Add Comment
```http
POST /api/tasks/550e8400-e29b-41d4-a716-446655440002/comments
Authorization: Bearer <JWT>
Content-Type: application/json

{
  "content": "Make sure to include refresh token logic"
}

# Response (201 Created)
{
  "id": "770e8400-e29b-41d4-a716-446655440000",
  "taskId": "550e8400-e29b-41d4-a716-446655440002",
  "authorId": "550e8400-e29b-41d4-a716-446655440000",
  "content": "Make sure to include refresh token logic",
  "createdAt": "2025-08-05T15:30:00Z",
  "updatedAt": "2025-08-05T15:30:00Z"
}
```

---

## 6. Reports

### Get Project Summary
```http
GET /api/reports/project-summary/550e8400-e29b-41d4-a716-446655440000
Authorization: Bearer <JWT>

# Response (200 OK)
{
  "total": 15,
  "completed": 10,
  "inProgress": 3,
  "overdue": 2
}
```

### Get Team Workload
```http
GET /api/reports/team-workload/660e8400-e29b-41d4-a716-446655440000
Authorization: Bearer <JWT>

# Response (200 OK)
{
  "workload": {
    "550e8400-e29b-41d4-a716-446655440000": 5,
    "550e8400-e29b-41d4-a716-446655440001": 3
  }
}
```

---

## 7. Error Responses

### 400 Bad Request
```json
{
  "timestamp": "2025-08-05T15:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed: Title must not be empty",
  "path": "/api/tasks"
}
```

### 404 Not Found
```json
{
  "timestamp": "2025-08-05T15:30:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Task not found with id: 550e8400-e29b-41d4-a716-44665544ffff",
  "path": "/api/tasks/550e8400-e29b-41d4-a716-44665544ffff"
}
```

### 403 Forbidden
```json
{
  "timestamp": "2025-08-05T15:30:00Z",
  "status": 403,
  "error": "Forbidden",
  "message": "Access denied",
  "path": "/api/tasks/550e8400-e29b-41d4-a716-446655440002"
}
```

### 401 Unauthorized
```json
{
  "timestamp": "2025-08-05T15:30:00Z",
  "status": 401,
  "error": "Unauthorized",
  "message": "Full authentication is required to access this resource",
  "path": "/api/tasks"
}
```
