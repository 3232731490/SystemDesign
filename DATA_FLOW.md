# Data Flow Documentation

## Detection Request Flow

This document describes the complete data flow for a detection request through the system.

### 1. User Initiates Detection

**Frontend (DetectionView.vue)**
- User selects model (WtCAFNet, LLE-MT, or Baseline)
- User uploads IR image file
- User uploads VIS image file
- User clicks "Run Detection"

**Data**: 
- `selectedModel`: String
- `irImage`: File object
- `visImage`: File object

### 2. Frontend Sends Request

**Frontend → Backend API**
```
POST /api/detection/tasks
Content-Type: multipart/form-data
Headers:
  X-Session-Id: <session-id>

Form Data:
  irImage: <file>
  visImage: <file>
  modelName: "WtCAFNet"
```

**Component**: `frontend/src/services/api.js` → `frontend/src/views/DetectionView.vue`

### 3. Backend Receives Request

**Backend Controller (DetectionController.java)**
- Validates session ID
- Checks user authentication
- Validates model name
- Validates file uploads

**Component**: `backend/src/main/java/com/multispectral/controller/DetectionController.java`

### 4. Backend Creates Task

**Backend Service (DetectionService.java)**
- Creates `DetectionTask` entity
- Saves IR image to filesystem: `./data/uploads/{taskId}/ir_{filename}`
- Saves VIS image to filesystem: `./data/uploads/{taskId}/vis_{filename}`
- Sets task status to `PENDING`
- Persists task to database

**Data**:
- Task ID generated
- File paths stored in task entity
- Task status: `PENDING`

**Component**: `backend/src/main/java/com/multispectral/service/DetectionService.java`

### 5. Backend Calls Inference Service

**Backend → Inference Service**
```
POST http://localhost:8000/api/inference/detect
Content-Type: application/json

{
  "ir_image": "base64_encoded_ir_image",
  "vis_image": "base64_encoded_vis_image",
  "model_name": "WtCAFNet"
}
```

**Process**:
1. Read IR image file from disk
2. Read VIS image file from disk
3. Encode both images to base64
4. Create JSON request
5. Send HTTP POST to inference service

**Component**: `backend/src/main/java/com/multispectral/service/client/InferenceServiceClient.java`

### 6. Inference Service Processes Request

**Inference Service (app/main.py)**
- Receives request
- Validates model name
- Retrieves model from registry: `MODELS["WtCAFNet"]`
- Decodes base64 images to PIL Image objects

**Component**: `inference-service/app/main.py`

### 7. Model Inference

**Model Implementation (e.g., WtCAFNetModel)**
- Preprocesses images:
  - Resize to model input size (e.g., 640x480)
  - Normalize pixel values
  - Convert to numpy arrays
- Runs inference (mock in prototype, real model in production)
- Generates detections:
  - Bounding boxes (x, y, width, height)
  - Class labels
  - Confidence scores
- Draws bounding boxes on VIS image
- Measures inference time

**Data**:
- Detections: List of detection objects
- Annotated image: PIL Image with bounding boxes
- Inference time: milliseconds

**Component**: `inference-service/app/models/wtcafnet.py`

### 8. Inference Service Returns Results

**Inference Service → Backend**
```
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

**Component**: `inference-service/app/main.py`

### 9. Backend Processes Results

**Backend Service (DetectionService.java)**
- Converts response to `DetectionResponse` DTO
- Updates task status to `PROCESSING`
- Saves annotated result image: `./data/results/{taskId}/result.jpg`
- Saves JSON results: `./data/results/{taskId}/results.json`
- Updates task entity:
  - Status: `COMPLETED`
  - Inference time: 150 ms
  - FPS: 6.67
  - Detection count: 3
  - Result paths
- Logs completion event

**Component**: `backend/src/main/java/com/multispectral/service/DetectionService.java`

### 10. Backend Returns Response

**Backend → Frontend**
```
Response:
{
  "taskId": 1,
  "status": "COMPLETED",
  "detections": [...],
  "metrics": {
    "inferenceTimeMs": 150,
    "fps": 6.67
  },
  "resultImageUrl": "/data/results/1/result.jpg",
  "resultJsonUrl": "/data/results/1/results.json"
}
```

**Component**: `backend/src/main/java/com/multispectral/controller/DetectionController.java`

### 11. Frontend Displays Results

**Frontend (DetectionView.vue)**
- Updates UI with results
- Displays metrics:
  - Inference time: 150 ms
  - FPS: 6.67
  - Detection count: 3
- Loads and displays annotated image
- Renders detection table:
  - Class names
  - Confidence scores
  - Bounding box coordinates

**Component**: `frontend/src/views/DetectionView.vue`

## Error Flow

If an error occurs at any step:

1. **Inference Service Error**:
   - Inference service returns `status: "error"` with error message
   - Backend updates task status to `FAILED`
   - Backend logs error to SystemLog
   - Frontend displays error message

2. **Backend Error**:
   - Backend catches exception
   - Returns HTTP error response
   - Frontend displays error to user

3. **Network Error**:
   - Frontend catches network exception
   - Displays connection error message
   - User can retry

## Performance Metrics Flow

1. **Inference Service** measures:
   - Start time before inference
   - End time after inference
   - Calculates: `inference_time_ms = (end - start) * 1000`
   - Calculates: `fps = 1000 / inference_time_ms`

2. **Metrics propagate**:
   - Inference Service → Backend → Database → Frontend
   - Stored in DetectionTask entity
   - Displayed in UI
   - Available in task history

## File Storage Flow

1. **Upload**: `./data/uploads/{taskId}/`
   - `ir_{filename}`
   - `vis_{filename}`

2. **Results**: `./data/results/{taskId}/`
   - `result.jpg` (annotated image)
   - `results.json` (detection data)

3. **Access**: Via HTTP
   - `/data/results/{taskId}/result.jpg`
   - Served by Spring Boot static resource handler

## Database Flow

1. **Task Creation**:
   - Insert into `detection_tasks` table
   - Status: `PENDING`

2. **Task Update**:
   - Update status to `PROCESSING`
   - Update status to `COMPLETED` or `FAILED`
   - Store metrics and result paths

3. **Logging**:
   - Insert into `system_logs` table
   - Log type: `TASK_CREATED`, `TASK_COMPLETED`, `INFERENCE_ERROR`

## Summary

Complete flow time: ~200-500ms (depending on model)
- Network overhead: ~10-50ms
- Image encoding/decoding: ~20-50ms
- Model inference: ~100-400ms (varies by model)
- File I/O: ~10-20ms
- Database operations: ~5-10ms
