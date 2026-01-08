# System Architecture: Multispectral Visual Perception System

## 1. Overall System Architecture

### 1.1 High-Level Overview

The multispectral object detection system follows a three-tier microservices architecture:

```
┌─────────────────┐
│   Frontend      │  Vue.js Web Application
│   (Vue.js)      │
└────────┬────────┘
         │ HTTP/REST
         │
┌────────▼────────┐
│   Backend       │  Spring Boot REST API
│   (Java)        │  - User Management
│                 │  - Task Management
│                 │  - Result Storage
└────────┬────────┘
         │ HTTP/REST
         │
┌────────▼────────┐
│   Inference     │  Python FastAPI Service
│   Service       │  - Model Loading
│   (Python)      │  - Inference Execution
│                 │  - Performance Metrics
└─────────────────┘
```

### 1.2 Component Responsibilities

#### Frontend (Vue.js)
- User interface for image upload and model selection
- Visualization of detection results (bounding boxes, labels, scores)
- Display of inference metrics (FPS, latency)
- User authentication UI
- Task history and result management

#### Backend (Spring Boot)
- **Controller Layer**: REST API endpoints for frontend communication
- **Service Layer**: Business logic for user management, task orchestration, result processing
- **Repository Layer**: Data persistence (users, tasks, logs)
- **Integration Layer**: HTTP client for inference service communication
- **Security**: Authentication and authorization (session-based)

#### Inference Service (Python FastAPI)
- Model loading and management (WtCAFNet, LLE-MT, Baseline)
- Multispectral image preprocessing
- Inference execution with performance tracking
- Result formatting (bounding boxes, classes, confidence scores)

### 1.3 Data Flow

#### Detection Request Flow:
1. User uploads IR and VIS image pair via frontend
2. Frontend sends POST request to `/api/detection/tasks` with image data and model selection
3. Backend validates user session and request
4. Backend stores images in filesystem
5. Backend sends inference request to Python service
6. Python service loads selected model, preprocesses images, runs inference
7. Python service returns detections + metrics (latency, FPS)
8. Backend stores results and task record
9. Backend returns response to frontend
10. Frontend visualizes results with bounding boxes and metrics

### 1.4 Technology Stack

- **Backend**: Java 17+, Spring Boot 3.x, Spring Data JPA, H2 Database (or MySQL)
- **Inference**: Python 3.9+, FastAPI, PyTorch/ONNX Runtime
- **Frontend**: Vue.js 3, Axios, Canvas API for visualization
- **Communication**: HTTP/REST, JSON
- **Storage**: Filesystem (images/results), Database (users/tasks/logs)

## 2. Design Principles

### 2.1 Modularity
- Clear separation of concerns across layers
- Model abstraction in inference service allows easy addition of new models
- Plugin-like architecture for detection models

### 2.2 Extensibility
- Model interface in Python service enables new model integration
- RESTful API design supports future feature additions
- Database schema designed for extensibility

### 2.3 Maintainability
- Standard layered architecture in backend
- Comprehensive logging at each layer
- Error handling and validation at API boundaries

## 3. Security Considerations

- Session-based authentication
- Role-based access control (admin/user)
- Input validation for file uploads
- Path sanitization for file operations

## 4. Performance Considerations

- Asynchronous inference service calls (optional future enhancement)
- Efficient image storage and retrieval
- Model caching in inference service
- Result caching for repeated queries (optional)

## 5. Deployment Architecture

### Development:
- All services run locally
- H2 in-memory database for backend
- File storage in `./data` directory

### Production (Future):
- Containerized services (Docker)
- Separate database server
- Load balancer for inference service
- CDN for static assets
