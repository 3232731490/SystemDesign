<template>
  <div class="detection-view">
    <div class="container">
      <h2>Multispectral Object Detection</h2>
      
      <div class="detection-form">
        <div class="form-section mode-toggle">
          <h3>0. Mode</h3>
          <div class="mode-options">
            <label>
              <input type="radio" value="single" v-model="mode" />
              Single Image
            </label>
            <label>
              <input type="radio" value="batch" v-model="mode" />
              Folder (Batch Preview)
            </label>
          </div>
        </div>

        <div class="form-section">
          <h3>1. Select Model</h3>
          <select v-model="selectedModel" class="model-select">
            <option value="">-- Select Model --</option>
            <option value="WtCAFNet">WtCAFNet</option>
            <option value="LLE-MT">LLE-MT</option>
            <option value="Baseline">Baseline</option>
          </select>
        </div>
        
        <div v-if="mode === 'single'" class="form-section">
          <h3>2. Upload Images</h3>
          <div class="upload-group">
            <div class="upload-item">
              <label>IR Image</label>
              <input 
                type="file" 
                @change="handleIrImageChange" 
                accept="image/*"
                ref="irInput"
              />
              <div v-if="irImagePreview" class="image-preview">
                <img :src="irImagePreview" alt="IR Preview" />
              </div>
            </div>
            <div class="upload-item">
              <label>VIS Image</label>
              <input 
                type="file" 
                @change="handleVisImageChange" 
                accept="image/*"
                ref="visInput"
              />
              <div v-if="visImagePreview" class="image-preview">
                <img :src="visImagePreview" alt="VIS Preview" />
              </div>
            </div>
          </div>
        </div>

        <div v-else class="form-section">
          <h3>2. Select Images</h3>
          <p class="hint">
            Select multiple RGB and TIR images. You can choose specific images instead of entire folders.
            <br><strong>Limits:</strong> Maximum 100 images per batch, 50MB per file, 500MB total.
          </p>
          <div class="upload-group">
            <div class="upload-item">
              <label>RGB Images (Multiple Selection)</label>
              <input
                type="file"
                multiple
                accept="image/*"
                @change="handleRgbFilesChange"
                ref="rgbFilesInput"
              />
              <div v-if="rgbFiles.length" class="file-info">
                <p class="hint success">
                  {{ rgbFiles.length }} RGB image(s) selected
                  <span v-if="rgbTotalSize > 0">({{ formatFileSize(rgbTotalSize) }})</span>
                </p>
                <p v-if="rgbFiles.length > 100" class="hint error">
                  ⚠️ Too many files! Maximum 100 images allowed.
                </p>
                <p v-if="rgbTotalSize > 500 * 1024 * 1024" class="hint error">
                  ⚠️ Total size exceeds 500MB limit!
                </p>
              </div>
            </div>
            <div class="upload-item">
              <label>TIR Images (Multiple Selection)</label>
              <input
                type="file"
                multiple
                accept="image/*"
                @change="handleTirFilesChange"
                ref="tirFilesInput"
              />
              <div v-if="tirFiles.length" class="file-info">
                <p class="hint success">
                  {{ tirFiles.length }} TIR image(s) selected
                  <span v-if="tirTotalSize > 0">({{ formatFileSize(tirTotalSize) }})</span>
                </p>
                <p v-if="tirFiles.length > 100" class="hint error">
                  ⚠️ Too many files! Maximum 100 images allowed.
                </p>
                <p v-if="tirTotalSize > 500 * 1024 * 1024" class="hint error">
                  ⚠️ Total size exceeds 500MB limit!
                </p>
              </div>
            </div>
          </div>
          <div v-if="rgbFiles.length > 0 && tirFiles.length > 0" class="batch-summary">
            <p class="hint">
              <strong>Batch Summary:</strong> 
              {{ rgbFiles.length }} RGB + {{ tirFiles.length }} TIR = {{ totalImages }} image pairs
              <span v-if="totalSize > 0">(Total: {{ formatFileSize(totalSize) }})</span>
            </p>
            <p v-if="rgbFiles.length !== tirFiles.length" class="hint error">
              ⚠️ Warning: RGB and TIR image counts don't match! Please ensure each RGB image has a corresponding TIR image.
            </p>
          </div>
        </div>
        
        <div class="actions-row">
          <button 
            @click="runDetection" 
            class="btn btn-primary btn-large"
            :disabled="!canRun || processing"
          >
            <span v-if="processing">
              <span class="spinner"></span>
              {{ statusLabel }}
            </span>
            <span v-else>
              Run Detection
            </span>
          </button>

          <div class="status-indicator" :class="statusClass">
            <span class="status-dot"></span>
            <span class="status-text">{{ statusLabel }}</span>
          </div>
        </div>
      </div>
      
      <div v-if="result" class="result-section" :class="{ 'fade-in': showResult }">
        <h3>Detection Results</h3>

        <div class="result-header">
          <div class="model-badge">
            <span class="label">Model</span>
            <span class="value">{{ result.modelName || selectedModel }}</span>
          </div>
        </div>
        
        <div class="metrics">
          <div class="metric">
            <span class="metric-label">Inference Time:</span>
            <span class="metric-value">{{ result.metrics?.inferenceTimeMs }} ms</span>
          </div>
          <div class="metric">
            <span class="metric-label">FPS:</span>
            <span class="metric-value">{{ result.metrics?.fps }}</span>
          </div>
          <div class="metric">
            <span class="metric-label">Images Processed:</span>
            <span class="metric-value">
              {{ mode === 'single' ? (result.detections?.length || 0) : (batchResultImages?.length || 0) }}
            </span>
          </div>
        </div>
        
        <div v-if="resultImage" class="result-image-container">
          <h4 v-if="!isLLEModel || !rgbImage">Annotated Result</h4>
          <div v-if="isLLEModel && rgbImage" class="dual-image-display">
            <div class="image-pair">
              <div class="image-item">
                <h5>Enhanced Image</h5>
                <img :src="rgbImage" alt="Enhanced Image" class="result-image" />
              </div>
              <div class="image-item">
                <h5>Detection Result</h5>
                <img :src="resultImage" alt="Detection Result" class="result-image" />
              </div>
            </div>
          </div>
          <img v-else :src="resultImage" alt="Detection Result" class="result-image" />
        </div>

        <div
          v-if="mode === 'batch' && batchResultImages && batchResultImages.length > 0"
          class="batch-nav"
        >
          <button
            class="btn btn-secondary btn-sm"
            @click="prevImage"
            :disabled="batchIndex === 0"
          >
            ‹ Prev
          </button>
          <span class="batch-counter">
            {{ batchIndex + 1 }} / {{ batchResultImages.length }}
          </span>
          <button
            class="btn btn-secondary btn-sm"
            @click="nextImage"
            :disabled="batchIndex === batchResultImages.length - 1"
          >
            Next ›
          </button>
        </div>
        
        <div
          v-if="showResult && currentDetections && currentDetections.length > 0"
          class="detections-list"
        >
          <h4>Detected Objects</h4>
          <table class="detections-table">
            <thead>
              <tr>
                <th>Class</th>
                <th>Confidence</th>
                <th>Bounding Box</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(det, idx) in currentDetections" :key="idx">
                <td>{{ det.className }}</td>
                <td>{{ (det.confidence * 100).toFixed(2) }}%</td>
                <td>
                  ({{ det.bbox.x.toFixed(0) }}, {{ det.bbox.y.toFixed(0) }}) 
                  {{ det.bbox.width.toFixed(0) }}×{{ det.bbox.height.toFixed(0) }}
                </td>
              </tr>
            </tbody>
            <tfoot v-if="classStatistics && Object.keys(classStatistics).length > 0">
              <tr class="statistics-row">
                <td colspan="3" class="statistics-cell">
                  <strong>Statistics:</strong>
                  <span v-for="(count, className) in classStatistics" :key="className" class="stat-item">
                    {{ className }}: {{ count }}
                  </span>
                </td>
              </tr>
            </tfoot>
          </table>
        </div>
        
        <div v-if="result.error" class="error-message">
          Error: {{ result.error }}
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, watch } from 'vue'
import api from '../services/api'
import { useAuthStore } from '../stores/auth'

export default {
  name: 'DetectionView',
  setup() {
    const authStore = useAuthStore()
    
    const mode = ref('single') // 'single' | 'batch'
    const selectedModel = ref('')
    const irImage = ref(null)
    const visImage = ref(null)
    const irImagePreview = ref(null)
    const visImagePreview = ref(null)
    const processing = ref(false)
    const status = ref('Idle') // Idle | Loading | Running | Completed | Error
    const result = ref(null)
    const resultImage = ref(null)
    const rgbImage = ref(null) // For LLE-MT model: RGB (normal light) image URL
    const showResult = ref(false)

    const rgbFiles = ref([])
    const tirFiles = ref([])
    const rgbTotalSize = ref(0)
    const tirTotalSize = ref(0)
    const batchResultImages = ref([]) // { filename, url, classCounts, detections, rgbImageUrl }[] from backend
    const batchIndex = ref(0)
    const currentClassCounts = ref({})
    const currentDetections = ref([])
    const rgbFilesInput = ref(null)
    const tirFilesInput = ref(null)
    
    // Constants for file limits
    const MAX_FILES = 100
    const MAX_FILE_SIZE = 50 * 1024 * 1024 // 50MB
    const MAX_TOTAL_SIZE = 500 * 1024 * 1024 // 500MB
    
    // Check if current model is LLE-MT
    const isLLEModel = computed(() => {
      return selectedModel.value === 'LLE-MT'
    })
    
    // 切换模式时，清空之前的推理结果和显示
    watch(mode, () => {
      result.value = null
      resultImage.value = null
      rgbImage.value = null
      currentClassCounts.value = {}
      currentDetections.value = []
      batchResultImages.value = []
      batchIndex.value = 0
      showResult.value = false
      status.value = 'Idle'
      // 清空批量模式的文件选择
      rgbFiles.value = []
      tirFiles.value = []
      rgbTotalSize.value = 0
      tirTotalSize.value = 0
      // 清空文件输入框
      if (rgbFilesInput.value) rgbFilesInput.value.value = ''
      if (tirFilesInput.value) tirFilesInput.value.value = ''
    })
    
    const canDetect = computed(() => {
      return selectedModel.value && irImage.value && visImage.value
    })

    const canRun = computed(() => {
      if (!selectedModel.value) return false
      if (mode.value === 'single') {
        return !!(irImage.value && visImage.value)
      }
      // Batch mode: check file counts, sizes, and matching
      if (rgbFiles.value.length === 0 || tirFiles.value.length === 0) {
        return false
      }
      if (rgbFiles.value.length !== tirFiles.value.length) {
        return false
      }
      if (rgbFiles.value.length > MAX_FILES || tirFiles.value.length > MAX_FILES) {
        return false
      }
      if (rgbTotalSize.value > MAX_TOTAL_SIZE || tirTotalSize.value > MAX_TOTAL_SIZE) {
        return false
      }
      return true
    })
    
    const totalImages = computed(() => {
      return Math.min(rgbFiles.value.length, tirFiles.value.length)
    })
    
    const totalSize = computed(() => {
      return rgbTotalSize.value + tirTotalSize.value
    })
    
    const formatFileSize = (bytes) => {
      if (bytes === 0) return '0 B'
      const k = 1024
      const sizes = ['B', 'KB', 'MB', 'GB']
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return Math.round((bytes / Math.pow(k, i)) * 100) / 100 + ' ' + sizes[i]
    }
    
    const statusLabel = computed(() => {
      switch (status.value) {
        case 'Loading':
          return 'Loading model...'
        case 'Running':
          return 'Running detection...'
        case 'Completed':
          return 'Completed'
        case 'Error':
          return 'Error'
        default:
          return 'Idle'
      }
    })

    const statusClass = computed(() => {
      return {
        'status-idle': status.value === 'Idle',
        'status-loading': status.value === 'Loading',
        'status-running': status.value === 'Running',
        'status-completed': status.value === 'Completed',
        'status-error': status.value === 'Error'
      }
    })

    // 统计每个类别的检测目标总数
    const classStatistics = computed(() => {
      if (!currentDetections.value || currentDetections.value.length === 0) {
        return {}
      }
      const stats = {}
      currentDetections.value.forEach(det => {
        const className = det.className || 'unknown'
        stats[className] = (stats[className] || 0) + 1
      })
      return stats
    })
    
    const handleIrImageChange = (event) => {
      const file = event.target.files[0]
      if (file) {
        irImage.value = file
        const reader = new FileReader()
        reader.onload = (e) => {
          irImagePreview.value = e.target.result
        }
        reader.readAsDataURL(file)
      }
    }
    
    const handleVisImageChange = (event) => {
      const file = event.target.files[0]
      if (file) {
        visImage.value = file
        const reader = new FileReader()
        reader.onload = (e) => {
          visImagePreview.value = e.target.result
        }
        reader.readAsDataURL(file)
      }
    }

    const handleRgbFilesChange = (event) => {
      const files = Array.from(event.target.files || []).filter((f) =>
        f.type && f.type.startsWith('image/')
      )
      files.sort((a, b) => a.name.localeCompare(b.name))
      rgbFiles.value = files
      rgbTotalSize.value = files.reduce((sum, file) => sum + file.size, 0)
    }

    const handleTirFilesChange = (event) => {
      const files = Array.from(event.target.files || []).filter((f) =>
        f.type && f.type.startsWith('image/')
      )
      files.sort((a, b) => a.name.localeCompare(b.name))
      tirFiles.value = files
      tirTotalSize.value = files.reduce((sum, file) => sum + file.size, 0)
    }

    const prevImage = () => {
      if (batchIndex.value > 0) {
        batchIndex.value -= 1
        updateCurrentResultImage()
      }
    }

    const nextImage = () => {
      if (batchIndex.value < batchResultImages.value.length - 1) {
        batchIndex.value += 1
        updateCurrentResultImage()
      }
    }

    const updateCurrentResultImage = () => {
      if (batchResultImages.value.length > 0 && batchIndex.value >= 0 && 
          batchIndex.value < batchResultImages.value.length) {
        const current = batchResultImages.value[batchIndex.value]
        resultImage.value = `http://localhost:8080${current.url}`
        currentClassCounts.value = current.classCounts || {}
        currentDetections.value = current.detections || []
        // For LLE-MT model: set RGB image URL
        if (isLLEModel.value && current.rgbImageUrl) {
          rgbImage.value = `http://localhost:8080${current.rgbImageUrl}`
        } else {
          rgbImage.value = null
        }
      }
    }
    
    const runDetection = async () => {
      if (!canRun.value) return
      
      processing.value = true
      status.value = 'Loading'
      result.value = null
      resultImage.value = null
      rgbImage.value = null
      currentClassCounts.value = {}
      currentDetections.value = []
      showResult.value = false
      
      try {
        // 模拟模型加载延时 200–500ms
        const loadingDelay = Math.floor(Math.random() * 300) + 200
        await new Promise((resolve) => setTimeout(resolve, loadingDelay))
        status.value = 'Running'

        let response
        let inferenceTimeMs = 0
        const apiStartTime = Date.now()

        if (mode.value === 'single') {
          const formData = new FormData()
          formData.append('irImage', irImage.value)
          formData.append('visImage', visImage.value)
          formData.append('modelName', selectedModel.value)
          
          response = await api.post('/detection/tasks', formData, {
            headers: {
              'Content-Type': 'multipart/form-data',
              'X-Session-Id': authStore.sessionId
            }
          })
          
          // Use inference time from response (simulated by backend)
          inferenceTimeMs = response.data.metrics?.inferenceTimeMs || 50
          
          result.value = response.data
          
          if (response.data.resultImageUrl) {
            resultImage.value = `http://localhost:8080${response.data.resultImageUrl}`
          } else if (response.data.result_image) {
            resultImage.value = `data:image/jpeg;base64,${response.data.result_image}`
          }
          
          // For LLE-MT model: set RGB image URL
          if (isLLEModel.value && response.data.rgbImageUrl) {
            rgbImage.value = `http://localhost:8080${response.data.rgbImageUrl}`
          } else {
            rgbImage.value = null
          }

          // 单张：detections和类别统计
          const detections = response.data.detections || []
          currentDetections.value = detections
          currentClassCounts.value = response.data.classCounts || {}
        } else {
          // 批量模式：调用后端批量检测接口
          const formData = new FormData()
          rgbFiles.value.forEach(file => {
            formData.append('rgbImages', file)
          })
          tirFiles.value.forEach(file => {
            formData.append('tirImages', file)
          })
          formData.append('modelName', selectedModel.value)
          
          response = await api.post('/detection/batch', formData, {
            headers: {
              'Content-Type': 'multipart/form-data',
              'X-Session-Id': authStore.sessionId
            }
          })
          
          // Use inference time from response (simulated by backend)
          inferenceTimeMs = response.data.metrics?.inferenceTimeMs || 100
          
          result.value = {
            modelName: response.data.modelName,
            metrics: response.data.metrics,
            detections: []
          }
          
          batchResultImages.value = response.data.resultImages || []
          batchIndex.value = 0
          if (batchResultImages.value.length > 0) {
            updateCurrentResultImage()
          }
        }

        // 根据实际推理时间显示加载动画
        // 计算API调用已经花费的时间
        const apiElapsedTime = Date.now() - apiStartTime
        
        // 如果API调用时间小于模拟的推理时间，则等待剩余时间以显示真实的推理过程
        // 如果API调用时间已经超过推理时间，则只等待一个短暂的后处理时间
        if (apiElapsedTime < inferenceTimeMs) {
          const remainingTime = inferenceTimeMs - apiElapsedTime
          // 继续显示"Running"状态，等待剩余时间
          await new Promise((resolve) => setTimeout(resolve, remainingTime))
        } else {
          // API调用时间已经超过推理时间，只等待短暂的后处理时间
          await new Promise((resolve) => setTimeout(resolve, 200))
        }
        
        status.value = 'Completed'
        showResult.value = true
        
      } catch (error) {
        status.value = 'Error'
        result.value = {
          error: error.response?.data || 'Detection failed',
          detections: [],
          metrics: { inferenceTimeMs: 0, fps: 0 }
        }
      } finally {
        processing.value = false
      }
    }
    
    return {
      mode,
      selectedModel,
      irImage,
      visImage,
      irImagePreview,
      visImagePreview,
      processing,
      result,
      resultImage,
      rgbImage,
      isLLEModel,
      rgbFiles,
      tirFiles,
      batchResultImages,
      batchIndex,
      currentClassCounts,
      currentDetections,
      classStatistics,
      status,
      statusLabel,
      statusClass,
      showResult,
      canDetect,
      canRun,
      handleIrImageChange,
      handleVisImageChange,
      handleRgbFilesChange,
      handleTirFilesChange,
      prevImage,
      nextImage,
      runDetection,
      formatFileSize,
      totalImages,
      totalSize,
      rgbTotalSize,
      tirTotalSize
    }
  }
}
</script>

<style scoped>
.detection-view {
  padding: 2rem;
  position: relative;
  min-height: 100vh;
  background: linear-gradient(135deg, #0a0e27 0%, #1a1f3a 25%, #0f1419 50%, #1a1f3a 75%, #0a0e27 100%);
  background-size: 400% 400%;
  animation: gradientShift 15s ease infinite;
}

@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

.detection-view::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: 
    radial-gradient(circle at 20% 50%, rgba(0, 150, 255, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(138, 43, 226, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 40% 20%, rgba(0, 255, 150, 0.05) 0%, transparent 50%);
  pointer-events: none;
  z-index: 0;
}

.detection-view::after {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: 
    repeating-linear-gradient(0deg, transparent, transparent 2px, rgba(0, 150, 255, 0.03) 2px, rgba(0, 150, 255, 0.03) 4px),
    repeating-linear-gradient(90deg, transparent, transparent 2px, rgba(138, 43, 226, 0.03) 2px, rgba(138, 43, 226, 0.03) 4px);
  pointer-events: none;
  z-index: 0;
}

.detection-view > * {
  position: relative;
  z-index: 1;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  background: rgba(15, 20, 25, 0.7);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 2rem;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
}

h2 {
  color: #e5e7eb;
  margin-bottom: 2rem;
  text-shadow: 0 0 10px rgba(0, 150, 255, 0.5);
  font-weight: 700;
  letter-spacing: 1px;
}

.detection-form {
  background: #1f2933;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  margin-bottom: 2rem;
}

.form-section {
  margin-bottom: 2rem;
}

.form-section h3 {
  color: #e5e7eb;
  margin-bottom: 1rem;
  font-size: 1.1rem;
}

.model-select {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #4b5563;
  border-radius: 4px;
  font-size: 1rem;
}

.upload-group {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 2rem;
}

.upload-item {
  display: flex;
  flex-direction: column;
}

.upload-item label {
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #e5e7eb;
}

.upload-item input[type="file"] {
  margin-bottom: 1rem;
}

.image-preview {
  margin-top: 1rem;
}

.image-preview img {
  max-width: 100%;
  max-height: 200px;
  border: 1px solid #4b5563;
  border-radius: 4px;
}

.btn-large {
  width: 100%;
  padding: 1rem;
  font-size: 1.1rem;
  margin-top: 1rem;
}

.result-section {
  background: rgba(17, 24, 39, 0.8);
  backdrop-filter: blur(10px);
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.result-section h3 {
  color: #e5e7eb;
  font-size: 1.5rem;
  font-weight: 700;
  margin-bottom: 1.5rem;
  text-shadow: 0 0 10px rgba(0, 150, 255, 0.5);
  letter-spacing: 0.5px;
}

.metrics {
  display: flex;
  gap: 2rem;
  margin-bottom: 2rem;
  padding: 1rem;
  background: #1f2933;
  border-radius: 4px;
}

.metric {
  display: flex;
  flex-direction: column;
}

.metric-label {
  font-size: 0.9rem;
  color: #777;
  margin-bottom: 0.25rem;
}

.metric-value {
  font-size: 1.5rem;
  font-weight: 600;
  color: #f9fafb;
}

.result-image-container {
  margin: 2rem 0;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-direction: column;
}

.dual-image-display {
  margin: 2rem 0;
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
}

.image-pair {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 2rem;
  margin-top: 1rem;
  width: 100%;
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
}

.image-item {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.image-item h5 {
  color: #e5e7eb;
  font-size: 1rem;
  font-weight: 600;
  margin: 0;
  text-align: center;
  padding: 0.5rem;
  background: rgba(0, 150, 255, 0.1);
  border: 1px solid rgba(0, 150, 255, 0.3);
  border-radius: 4px 4px 0 0;
}

.result-image {
  max-width: 100%;
  border: 1px solid #4b5563;
  border-radius: 4px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  display: block;
  margin: 0 auto;
}

.result-image:hover {
  transform: scale(1.02);
  box-shadow: 0 6px 20px rgba(0, 150, 255, 0.4);
}

@media (max-width: 768px) {
  .image-pair {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }
}

.class-counts {
  margin-top: 1.5rem;
  padding: 1rem;
  background: #1f2933;
  border-radius: 4px;
  color: #e5e7eb;
}

.class-counts h4 {
  margin-bottom: 0.5rem;
}

.class-counts ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.class-counts li {
  font-size: 0.9rem;
  line-height: 1.4;
}

.detections-list {
  margin-top: 2rem;
}

.detections-list h4 {
  color: #e5e7eb;
  margin-bottom: 1rem;
  font-size: 1.1rem;
}

.no-detections {
  color: #9ca3af;
  padding: 1rem;
  text-align: center;
  background: #1f2933;
  border-radius: 4px;
}

.detections-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 1rem;
  background: #1f2933;
}

.detections-table th,
.detections-table td {
  padding: 0.75rem;
  text-align: left;
  border-bottom: 1px solid #374151;
  color: #e5e7eb;
}

.detections-table tbody tr {
  background-color: #111827;
}

.detections-table tbody tr:hover {
  background-color: #1f2933;
}

.detections-table th {
  background-color: #111827;
  font-weight: 600;
  color: #e5e7eb;
}

.detections-table tfoot {
  border-top: 2px solid #374151;
}

.statistics-row {
  background-color: #1f2933;
}

.statistics-cell {
  padding: 1rem 0.75rem;
  color: #e5e7eb;
  font-size: 0.95rem;
}

.statistics-cell strong {
  margin-right: 1rem;
  color: #f9fafb;
}

.stat-item {
  margin-right: 1.5rem;
  color: #d1d5db;
}

.stat-item:last-child {
  margin-right: 0;
}

.error-message {
  color: #e74c3c;
  padding: 1rem;
  background: #7f1d1d;
  border-radius: 4px;
  margin-top: 1rem;
}

.actions-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
}

.status-indicator {
  display: inline-flex;
  align-items: center;
  padding: 0.5rem 0.75rem;
  border-radius: 999px;
  font-size: 0.85rem;
  background: #111827;
  color: #e5e7eb;
  border: 1px solid #374151;
  min-width: 160px;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 999px;
  margin-right: 0.5rem;
}

.status-idle .status-dot {
  background: #6b7280;
}

.status-loading .status-dot {
  background: #fbbf24;
  animation: pulse 1.2s infinite;
}

.status-running .status-dot {
  background: #3b82f6;
  animation: pulse 1.2s infinite;
}

.status-completed .status-dot {
  background: #10b981;
}

.status-error .status-dot {
  background: #ef4444;
}

.spinner {
  display: inline-block;
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #ffffff;
  border-radius: 50%;
  margin-right: 0.5rem;
  animation: spin 0.8s linear infinite;
}

.result-header {
  display: flex;
  justify-content: flex-start;
  margin-bottom: 1rem;
}

.model-badge {
  padding: 0.5rem 0.75rem;
  border-radius: 8px;
  background: #1f2933;
  border: 1px solid #374151;
  color: #e5e7eb;
}

.model-badge .label {
  font-size: 0.75rem;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  color: #9ca3af;
}

.model-badge .value {
  display: block;
  font-size: 1rem;
  font-weight: 600;
  margin-top: 0.25rem;
}

.fade-in {
  animation: fadeIn 0.4s ease-out;
}

.mode-toggle {
  border-bottom: 1px solid #374151;
  padding-bottom: 1rem;
}

.mode-options {
  display: flex;
  gap: 1.5rem;
  margin-top: 0.5rem;
}

.mode-options label {
  color: #e5e7eb;
  font-size: 0.95rem;
}

.mode-options input[type="radio"] {
  margin-right: 0.35rem;
}

.hint {
  font-size: 0.85rem;
  color: #9ca3af;
  margin-bottom: 0.75rem;
  line-height: 1.5;
}

.hint.success {
  color: #10b981;
}

.hint.error {
  color: #ef4444;
  font-weight: 500;
}

.file-info {
  margin-top: 0.5rem;
}

.file-info p {
  margin: 0.25rem 0;
}

.batch-summary {
  margin-top: 1rem;
  padding: 1rem;
  background: rgba(0, 150, 255, 0.1);
  border: 1px solid rgba(0, 150, 255, 0.3);
  border-radius: 4px;
}

.batch-summary .hint {
  margin-bottom: 0.5rem;
}

.hint code {
  background: #111827;
  padding: 0.1rem 0.25rem;
  border-radius: 3px;
  color: #e5e7eb;
}

.batch-nav {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  margin-bottom: 1rem;
}

.batch-counter {
  color: #e5e7eb;
  font-size: 0.9rem;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.9;
  }
  50% {
    transform: scale(1.2);
    opacity: 0.6;
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(4px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 768px) {
  .upload-group {
    grid-template-columns: 1fr;
  }
  
  .metrics {
    flex-direction: column;
    gap: 1rem;
  }
}
</style>