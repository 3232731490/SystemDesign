# API Documentation

## Backend API (Spring Boot)

Base URL: `http://localhost:8080/api`

### Authentication

#### Login
```
POST /api/auth/login
Content-Type: application/json

Request:
{
  "username": "admin",
  "password": "admin123"
}

Response:
{
  "userId": 1,
  "username": "admin",
  "role": "ADMIN",
  "sessionId": "uuid-string"
}
```

#### Logout
```
POST /api/auth/logout
Headers:
  X-Session-Id: <session-id>

Response: "Logged out successfully"
```

#### Get Current User
```
GET /api/auth/me
Headers:
  X-Session-Id: <session-id>

Response:
{
  "userId": 1,
  "username": "admin",
  "role": "ADMIN",
  "sessionId": "uuid-string"
}
```

### Detection

#### Create Detection Task
```
POST /api/detection/tasks
Content-Type: multipart/form-data
Headers:
  X-Session-Id: <session-id>

Form Data:
  irImage: <file>
  visImage: <file>
  modelName: "WtCAFNet" | "LLE-MT" | "Baseline"

Response:
{
  "taskId": 1,
  "status": "COMPLETED",
  "detections": [
    {
      "className": "person",
      "confidence": 0.95,
      "bbox": {
        "x": 100.0,
        "y": 150.0,
        "width": 80.0,
        "height": 200.0
      }
    }
  ],
  "metrics": {
    "inferenceTimeMs": 150,
    "fps": 6.67
  },
  "resultImageUrl": "/data/results/1/result.jpg",
  "resultJsonUrl": "/data/results/1/results.json"
}
```

### Tasks

#### Get All Tasks
```
GET /api/tasks?limit=50
Headers:
  X-Session-Id: <session-id>

Response:
[
  {
    "id": 1,
    "modelName": "WtCAFNet",
    "status": "COMPLETED",
    "inferenceTimeMs": 150,
    "fps": 6.67,
    "detectionCount": 3,
    "createdAt": "2024-01-01T10:00:00",
    "completedAt": "2024-01-01T10:00:01"
  }
]
```

#### Get Task by ID
```
GET /api/tasks/{taskId}
Headers:
  X-Session-Id: <session-id>

Response: TaskSummary object
```

### System

#### Get System Logs
```
GET /api/system/logs?level=ERROR&type=INFERENCE_ERROR&limit=100
Headers:
  X-Session-Id: <session-id>
  (Admin only)

Response:
[
  {
    "id": 1,
    "level": "ERROR",
    "type": "INFERENCE_ERROR",
    "userId": 1,
    "taskId": 5,
    "message": "Model inference failed",
    "createdAt": "2024-01-01T10:00:00"
  }
]
```

#### Get Available Models
```
GET /api/system/models
Headers:
  X-Session-Id: <session-id>

Response:
["WtCAFNet", "LLE-MT", "Baseline"]
```

## Inference Service API (Python FastAPI)

Base URL: `http://localhost:8000`

### Health Check
```
GET /health

Response:
{
  "status": "healthy",
  "service": "multispectral-inference",
  "available_models": ["WtCAFNet", "LLE-MT", "Baseline"]
}
```

### Get Models
```
GET /api/models

Response:
{
  "models": ["WtCAFNet", "LLE-MT", "Baseline"],
  "count": 3
}
```

### Detection
```
POST /api/inference/detect
Content-Type: application/json

Request:
{
  "ir_image": "base64_encoded_ir_image",
  "vis_image": "base64_encoded_vis_image",
  "model_name": "WtCAFNet"
}

Response:
{
  "status": "success",
  "detections": [
    {
      "className": "person",
      "confidence": 0.95,
      "bbox": {
        "x": 100.0,
        "y": 150.0,
        "width": 80.0,
        "height": 200.0
      }
    }
  ],
  "metrics": {
    "inference_time_ms": 150,
    "fps": 6.67
  },
  "result_image": "base64_encoded_annotated_image"
}
```

## Error Responses

All endpoints may return standard error responses:

```json
{
  "error": "Error message",
  "status": 400
}
```

Common HTTP status codes:
- `200`: Success
- `400`: Bad Request
- `401`: Unauthorized
- `403`: Forbidden
- `404`: Not Found
- `500`: Internal Server Error
