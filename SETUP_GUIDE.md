# Setup Guide

Complete setup instructions for the Multispectral Detection System.

## Prerequisites

### Backend
- Java 17 or higher
- Maven 3.8 or higher
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

### Inference Service
- Python 3.9 or higher
- pip (Python package manager)
- Virtual environment (recommended)

### Frontend
- Node.js 16 or higher
- npm or yarn

## Step-by-Step Setup

### 1. Backend Setup

```bash
cd backend

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

**Verify Backend**:
- Health: `http://localhost:8080/actuator/health` (if actuator is added)
- H2 Console: `http://localhost:8080/h2-console`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

**Default Users** (created automatically):
- Admin: `admin` / `admin123`
- User: `user` / `user123`

### 2. Inference Service Setup

```bash
cd inference-service

# Create virtual environment (recommended)
python -m venv venv

# Activate virtual environment
# On Windows:
venv\Scripts\activate
# On Linux/Mac:
source venv/bin/activate

# Install dependencies
pip install -r requirements.txt

# Run the service
python -m uvicorn app.main:app --host 0.0.0.0 --port 8000
```

The inference service will start on `http://localhost:8000`

**Verify Inference Service**:
- Health: `http://localhost:8000/health`
- API Docs: `http://localhost:8000/docs`

### 3. Frontend Setup

```bash
cd frontend

# Install dependencies
npm install

# Start development server
npm run dev
```

The frontend will start on `http://localhost:5173` (or similar)

**Access the Application**:
- Open browser to `http://localhost:5173`
- Login with default credentials

## Configuration

### Backend Configuration

Edit `backend/src/main/resources/application.yml`:

```yaml
app:
  inference:
    service:
      url: http://localhost:8000  # Change if inference service runs elsewhere
      timeout: 30000
  storage:
    upload-dir: ./data/uploads    # Change storage location if needed
    result-dir: ./data/results
```

### Inference Service Configuration

Models are registered in `inference-service/app/main.py`:

```python
MODELS = {
    "WtCAFNet": WtCAFNetModel(),
    "LLE-MT": LLEMTModel(),
    "Baseline": BaselineModel()
}
```

To add real model weights, modify model classes to load from files.

## Running All Services

### Option 1: Separate Terminals

Open three terminal windows:
1. Terminal 1: Backend (`cd backend && mvn spring-boot:run`)
2. Terminal 2: Inference Service (`cd inference-service && python -m uvicorn app.main:app --host 0.0.0.0 --port 8000`)
3. Terminal 3: Frontend (`cd frontend && npm run dev`)

### Option 2: Docker (Future Enhancement)

Create `docker-compose.yml` to run all services together.

## Troubleshooting

### Backend Issues

**Port 8080 already in use**:
- Change port in `application.yml`: `server.port: 8081`

**Database connection errors**:
- Check H2 database configuration
- Clear `./data` directory if needed

**Maven build fails**:
- Ensure Java 17+ is installed: `java -version`
- Update Maven: `mvn -version`

### Inference Service Issues

**Python version mismatch**:
- Check Python version: `python --version`
- Should be 3.9 or higher

**Import errors**:
- Ensure virtual environment is activated
- Reinstall dependencies: `pip install -r requirements.txt --force-reinstall`

**Port 8000 already in use**:
- Change port: `uvicorn app.main:app --host 0.0.0.0 --port 8001`
- Update backend config to match

### Frontend Issues

**npm install fails**:
- Clear cache: `npm cache clean --force`
- Delete `node_modules` and `package-lock.json`, then reinstall

**Port conflicts**:
- Vite will automatically use next available port
- Or specify: `npm run dev -- --port 3000`

**API connection errors**:
- Ensure backend is running
- Check CORS configuration in backend
- Verify API base URL in `frontend/src/services/api.js`

## Development Workflow

1. **Start Backend**: `cd backend && mvn spring-boot:run`
2. **Start Inference Service**: `cd inference-service && python -m uvicorn app.main:app`
3. **Start Frontend**: `cd frontend && npm run dev`
4. **Access**: `http://localhost:5173`
5. **Login**: Use `admin` / `admin123`
6. **Test Detection**: Upload IR and VIS images, select model, run detection

## Production Deployment

### Backend
- Use production database (MySQL/PostgreSQL)
- Configure proper security (JWT tokens, HTTPS)
- Set up proper logging
- Use application server (Tomcat) or container (Docker)

### Inference Service
- Use production WSGI server (Gunicorn + Uvicorn workers)
- Configure model caching
- Set up monitoring
- Use container orchestration (Kubernetes) for scaling

### Frontend
- Build for production: `npm run build`
- Serve static files via Nginx or CDN
- Configure API proxy
- Enable HTTPS

## Additional Notes

- All services must be running for full functionality
- Data directories are created automatically on first run
- H2 database is in-memory (data lost on restart) - use MySQL for persistence
- Model implementations are stubs - replace with actual model loading code
