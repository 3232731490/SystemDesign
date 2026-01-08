# Multispectral Visual Perception System

A prototype multispectral object detection system designed for academic research, implementing detection models for infrared and visible image pairs.

## System Overview

This system provides a complete pipeline for multispectral object detection, including:
- User management and authentication
- Model selection (WtCAFNet, LLE-MT, Baseline)
- Image upload and processing
- Detection visualization
- Task history and result export

## Project Structure

```
SystemDesign/
├── backend/                 # Spring Boot backend service
│   ├── src/main/java/
│   │   └── com/multispectral/
│   │       ├── controller/  # REST controllers
│   │       ├── service/     # Business logic
│   │       ├── repository/ # Data access
│   │       ├── entity/     # JPA entities
│   │       ├── dto/        # Data transfer objects
│   │       └── config/     # Configuration
│   └── pom.xml
├── inference-service/       # Python FastAPI inference service
│   ├── app/
│   │   ├── models/         # Model implementations
│   │   ├── api/            # API endpoints
│   │   └── utils/          # Utilities
│   └── requirements.txt
├── frontend/                # Vue.js frontend
│   ├── src/
│   │   ├── components/     # Vue components
│   │   ├── views/          # Page views
│   │   ├── services/       # API clients
│   │   └── router/         # Vue Router
│   └── package.json
├── ARCHITECTURE.md          # System architecture documentation
└── README.md               # This file

```

## Prerequisites

- **Backend**: Java 17+, Maven 3.8+
- **Inference Service**: Python 3.9+, pip
- **Frontend**: Node.js 16+, npm

## Quick Start

### 1. Backend Setup

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend runs on: `http://localhost:8080`

### 2. Inference Service Setup

```bash
cd inference-service
pip install -r requirements.txt
python -m uvicorn app.main:app --host 0.0.0.0 --port 8000
```

Inference service runs on: `http://localhost:8000`

### 3. Frontend Setup

```bash
cd frontend
npm install
npm run dev
```

Frontend runs on: `http://localhost:5173` (or similar)

## Default Credentials

- **Admin**: username: `admin`, password: `admin123`
- **User**: username: `user`, password: `user123`

## API Documentation

### Backend API
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- API Base: `http://localhost:8080/api`

### Inference Service API
- OpenAPI Docs: `http://localhost:8000/docs`
- Health Check: `http://localhost:8000/health`

## Model Integration

To add a new detection model:

1. Create model class in `inference-service/app/models/` implementing `BaseModel`
2. Register in `inference-service/app/main.py`
3. Update model selection in frontend

## Data Storage

- **Images**: `backend/data/uploads/` (IR/VIS pairs)
- **Results**: `backend/data/results/` (annotated images and JSON)
- **Database**: H2 in-memory (development) or MySQL (production)

## Development Notes

- Backend uses H2 in-memory database for development
- Model weights should be placed in `inference-service/models/`
- All services must be running for full functionality

## Thesis Integration

This system is designed to be described in a thesis chapter on "Design and Implementation of a Multispectral Visual Perception System". Key aspects:

- Clear architectural separation
- Modular design for extensibility
- Comprehensive logging and metrics
- Standard software engineering practices

## License

Academic use only.
