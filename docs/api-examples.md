# Task Management API Usage Examples

## Auth: Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "user1",
  "password": "pass"
}
```

## List Tasks
```http
GET /api/tasks?page=0&size=10
Authorization: Bearer <JWT>
```

## Create Task
```http
POST /api/tasks
Authorization: Bearer <JWT>
Content-Type: application/json

{
  "title": "Sample Task",
  "description": "Details..."
}
```

## Global Search
```http
GET /api/tasks/search?q=meeting
Authorization: Bearer <JWT>
```

## Project Summary Report
```http
GET /api/reports/project-summary/{projectId}
Authorization: Bearer <JWT>
```
