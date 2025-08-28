# ProductiveFlow API Documentation

## Base URL
```
http://localhost:8080/api
```

## Authentication

All protected endpoints require a JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

## Authentication Endpoints

### Register User
```http
POST /auth/register
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "securePassword123",
  "firstName": "John",
  "lastName": "Doe"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "64a1b2c3d4e5f6789abc123",
    "username": "johndoe",
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "roles": ["USER"]
  }
}
```

### Login User
```http
POST /auth/login
Content-Type: application/json

{
  "username": "johndoe",
  "password": "securePassword123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "64a1b2c3d4e5f6789abc123",
    "username": "johndoe",
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "roles": ["USER"]
  }
}
```

### Get Current User
```http
GET /auth/me
Authorization: Bearer <jwt-token>
```

**Response:**
```json
{
  "id": "64a1b2c3d4e5f6789abc123",
  "username": "johndoe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "roles": ["USER"],
  "createdAt": "2024-01-15T10:30:00Z",
  "updatedAt": "2024-01-15T10:30:00Z"
}
```

## Task Endpoints (Coming Soon)

### Get All Tasks
```http
GET /tasks
Authorization: Bearer <jwt-token>
```

### Create Task
```http
POST /tasks
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "title": "Complete project setup",
  "description": "Set up the ProductiveFlow application",
  "priority": "HIGH",
  "dueDate": "2024-02-01T00:00:00Z"
}
```

### Update Task
```http
PUT /tasks/{id}
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "title": "Complete project setup - Updated",
  "description": "Set up the ProductiveFlow application with all features",
  "priority": "MEDIUM",
  "status": "IN_PROGRESS",
  "dueDate": "2024-02-01T00:00:00Z"
}
```

### Delete Task
```http
DELETE /tasks/{id}
Authorization: Bearer <jwt-token>
```

## Error Responses

### 400 Bad Request
```json
{
  "error": "Bad Request",
  "message": "Invalid input data",
  "timestamp": "2024-01-15T10:30:00Z",
  "path": "/api/auth/register"
}
```

### 401 Unauthorized
```json
{
  "error": "Unauthorized",
  "message": "Invalid credentials",
  "timestamp": "2024-01-15T10:30:00Z",
  "path": "/api/auth/login"
}
```

### 403 Forbidden
```json
{
  "error": "Forbidden",
  "message": "Access denied",
  "timestamp": "2024-01-15T10:30:00Z",
  "path": "/api/admin/users"
}
```

### 404 Not Found
```json
{
  "error": "Not Found",
  "message": "Resource not found",
  "timestamp": "2024-01-15T10:30:00Z",
  "path": "/api/tasks/invalid-id"
}
```

## Status Codes

- `200 OK` - Successful GET, PUT requests
- `201 Created` - Successful POST requests
- `204 No Content` - Successful DELETE requests
- `400 Bad Request` - Invalid request data
- `401 Unauthorized` - Authentication required
- `403 Forbidden` - Access denied
- `404 Not Found` - Resource not found
- `409 Conflict` - Resource already exists
- `500 Internal Server Error` - Server error
