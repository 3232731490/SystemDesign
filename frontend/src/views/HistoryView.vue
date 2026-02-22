<template>
  <div class="history-container">
    <h2>Detection History</h2>

    <!-- 智能报告：有历史记录时显示 -->
    <div v-if="!loading && history.length > 0" class="report-toolbar">
      <button
        type="button"
        class="btn-report"
        :disabled="reportLoading"
        @click="generateReport"
      >
        {{ reportLoading ? '生成中...' : '生成智能报告' }}
      </button>
      <span v-if="reportError" class="report-error">{{ reportError }}</span>
    </div>
    <div v-if="reportContent" class="report-panel">
      <h3>智能报告</h3>
      <p class="report-hint">基于当前列表的检测记录，由 AI 分析各模型使用情况、检测效果与性能对比。</p>
      <div class="report-content">{{ reportContent }}</div>
      <button type="button" class="btn-close-report" @click="reportContent = ''">关闭报告</button>
    </div>
    
    <div v-if="loading" class="loading">Loading history...</div>
    <div v-else-if="error" class="error-message">{{ error }}</div>
    <div v-else-if="history.length === 0" class="empty-state">
      No detection history found. Run a detection to see results here.
    </div>
    
    <div v-else class="history-list">
      <div 
        v-for="item in history" 
        :key="item.taskId" 
        class="history-item"
        :class="{ 'fade-in': true }"
      >
        <div class="history-header">
          <div class="history-info">
            <h3>Task #{{ item.taskId }}</h3>
            <div class="history-meta">
              <span class="model-badge">{{ item.modelName }}</span>
              <span class="mode-badge">{{ item.detectionMode || 'single' }}</span>
              <span :class="['status-badge', item.status.toLowerCase()]">
                {{ item.status }}
              </span>
            </div>
          </div>
          <div class="history-actions">
            <div class="history-date">
              {{ formatDate(item.createdAt) }}
            </div>
            <button 
              @click="deleteTask(item.taskId)" 
              class="btn-delete"
              :disabled="deleting === item.taskId"
              :title="'Delete task #' + item.taskId"
            >
              {{ deleting === item.taskId ? 'Deleting...' : 'Delete' }}
            </button>
          </div>
        </div>
        
        <div class="history-metrics">
          <div class="metric">
            <span class="metric-label">Inference Time</span>
            <span class="metric-value">{{ item.inferenceTimeMs }} ms</span>
          </div>
          <div class="metric">
            <span class="metric-label">FPS</span>
            <span class="metric-value">{{ item.fps ? item.fps.toFixed(2) : '-' }}</span>
          </div>
          <div class="metric">
            <span class="metric-label">Detections</span>
            <span class="metric-value">{{ item.detectionCount || 0 }}</span>
          </div>
        </div>
        
        <div v-if="item.detectionMode === 'single' && item.resultImageUrl" class="history-result">
          <div class="result-images">
            <div v-if="item.rgbImageUrl" class="image-pair">
              <div class="image-item">
                <h5>Enhanced Image</h5>
                <img :src="getImageUrl(item.rgbImageUrl)" alt="RGB Image" class="result-image" />
              </div>
              <div class="image-item">
                <h5>Detection Result</h5>
                <img :src="getImageUrl(item.resultImageUrl)" alt="Result" class="result-image" />
              </div>
            </div>
            <div v-else class="image-single">
              <h5>Detection Result</h5>
              <img :src="getImageUrl(item.resultImageUrl)" alt="Result" class="result-image" />
            </div>
          </div>
          
          <div v-if="item.detections && item.detections.length > 0" class="detections-list">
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
                <tr v-for="(det, idx) in item.detections" :key="idx">
                  <td>{{ det.className }}</td>
                  <td>{{ (det.confidence * 100).toFixed(2) }}%</td>
                  <td>
                    [{{ det.bbox.x.toFixed(0) }}, {{ det.bbox.y.toFixed(0) }}, 
                     {{ det.bbox.width.toFixed(0) }}, {{ det.bbox.height.toFixed(0) }}]
                  </td>
                </tr>
              </tbody>
              <tfoot v-if="item.classCounts && Object.keys(item.classCounts).length > 0">
                <tr class="statistics-row">
                  <td colspan="3" class="statistics-cell">
                    <strong>Statistics:</strong>
                    <span v-for="(count, className) in item.classCounts" :key="className" class="stat-item">
                      {{ className }}: {{ count }}
                    </span>
                  </td>
                </tr>
              </tfoot>
            </table>
          </div>
        </div>
        
        <div v-else-if="item.detectionMode === 'batch' && item.batchResults" class="history-result">
          <div class="batch-info">
            <p><strong>Input Folder:</strong> {{ item.inputFolderPath || 'N/A' }}</p>
            <p><strong>Total Images:</strong> {{ item.batchResults.length }}</p>
          </div>
          <div class="batch-results">
            <div 
              v-for="(result, idx) in item.batchResults" 
              :key="idx" 
              class="batch-item"
            >
              <h5>{{ result.filename }}</h5>
              <div class="batch-images">
                <div v-if="result.rgbImageUrl" class="image-pair">
                  <div class="image-item">
                    <h6>Enhanced Image</h6>
                    <img :src="getImageUrl(result.rgbImageUrl)" alt="RGB" class="result-image-small" />
                  </div>
                  <div class="image-item">
                    <h6>Detection Result</h6>
                    <img :src="getImageUrl(result.url)" alt="Result" class="result-image-small" />
                  </div>
                </div>
                <div v-else class="image-single">
                  <img :src="getImageUrl(result.url)" alt="Result" class="result-image-small" />
                </div>
              </div>
              <div v-if="result.classCounts" class="batch-counts">
                <span v-for="(count, className) in result.classCounts" :key="className" class="count-badge">
                  {{ className }}: {{ count }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import api from '../services/api'

export default {
  name: 'HistoryView',
  setup() {
    const history = ref([])
    const loading = ref(true)
    const error = ref('')
    const deleting = ref(null)
    const reportLoading = ref(false)
    const reportContent = ref('')
    const reportError = ref('')
    
    const loadHistory = async () => {
      loading.value = true
      error.value = ''
      try {
        const response = await api.get('/detection/history')
        history.value = response.data || []
      } catch (err) {
        if (err.response) {
          error.value = err.response.data || 'Failed to load history'
        } else {
          error.value = 'Network error. Please try again.'
        }
      } finally {
        loading.value = false
      }
    }
    
    const formatDate = (dateString) => {
      if (!dateString) return 'N/A'
      const date = new Date(dateString)
      return date.toLocaleString()
    }
    
    const getImageUrl = (url) => {
      if (!url) return ''
      if (url.startsWith('http')) return url
      return `http://localhost:8080${url}`
    }
    
    const generateReport = async () => {
      reportError.value = ''
      reportLoading.value = true
      try {
        const taskIds = history.value.map(h => h.taskId)
        const res = await api.post('/ai/detection-report', { taskIds })
        reportContent.value = res.data?.report ?? ''
      } catch (err) {
        const msg = err.response?.data || err.message || '生成失败'
        reportError.value = typeof msg === 'string' ? msg : '请先配置 DeepSeek API Key 后使用智能报告'
      } finally {
        reportLoading.value = false
      }
    }

    const deleteTask = async (taskId) => {
      if (!confirm(`Are you sure you want to delete task #${taskId}?`)) {
        return
      }
      
      deleting.value = taskId
      try {
        await api.delete(`/detection/history/${taskId}`)
        // Remove from local list
        history.value = history.value.filter(item => item.taskId !== taskId)
      } catch (err) {
        if (err.response) {
          error.value = err.response.data || 'Failed to delete task'
        } else {
          error.value = 'Network error. Please try again.'
        }
        setTimeout(() => {
          error.value = ''
        }, 3000)
      } finally {
        deleting.value = null
      }
    }
    
    onMounted(() => {
      loadHistory()
    })
    
    return {
      history,
      loading,
      error,
      deleting,
      reportLoading,
      reportContent,
      reportError,
      formatDate,
      getImageUrl,
      generateReport,
      deleteTask
    }
  }
}
</script>

<style scoped>
.history-container {
  max-width: 1200px;
  margin: 2rem auto;
  padding: 0 2rem;
}

.history-container h2 {
  color: #e5e7eb;
  margin-bottom: 2rem;
  text-align: center;
  font-size: 2rem;
  text-shadow: 0 0 10px rgba(0, 150, 255, 0.5);
}

.report-toolbar {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.btn-report {
  padding: 0.5rem 1rem;
  background: rgba(0, 150, 255, 0.25);
  color: #60a5fa;
  border: 1px solid rgba(0, 150, 255, 0.5);
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.3s;
}

.btn-report:hover:not(:disabled) {
  background: rgba(0, 150, 255, 0.35);
  border-color: rgba(0, 150, 255, 0.7);
}

.btn-report:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.report-error {
  color: #f87171;
  font-size: 0.9rem;
}

.report-panel {
  background: rgba(17, 24, 39, 0.9);
  border: 1px solid rgba(0, 150, 255, 0.35);
  border-radius: 12px;
  padding: 1.5rem;
  margin-bottom: 2rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.report-panel h3 {
  color: #60a5fa;
  margin: 0 0 0.5rem 0;
  font-size: 1.1rem;
}

.report-hint {
  color: #9ca3af;
  font-size: 0.875rem;
  margin: 0 0 1rem 0;
}

.report-content {
  color: #d1d5db;
  white-space: pre-wrap;
  line-height: 1.6;
  padding: 1rem;
  background: rgba(15, 20, 25, 0.6);
  border-radius: 8px;
  margin-bottom: 1rem;
  max-height: 400px;
  overflow-y: auto;
}

.btn-close-report {
  padding: 0.4rem 0.8rem;
  background: transparent;
  color: #9ca3af;
  border: 1px solid rgba(75, 85, 99, 0.6);
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.875rem;
}

.btn-close-report:hover {
  color: #e5e7eb;
  border-color: rgba(75, 85, 99, 0.8);
}

.loading, .empty-state {
  text-align: center;
  color: #9ca3af;
  padding: 3rem;
  background: rgba(17, 24, 39, 0.6);
  border-radius: 8px;
}

.error-message {
  color: #ef4444;
  background: rgba(239, 68, 68, 0.1);
  border: 1px solid rgba(239, 68, 68, 0.3);
  padding: 1rem;
  border-radius: 6px;
  text-align: center;
  margin-bottom: 2rem;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.history-item {
  background: rgba(17, 24, 39, 0.8);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(0, 150, 255, 0.3);
  border-radius: 12px;
  padding: 2rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid rgba(75, 85, 99, 0.5);
}

.history-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 0.75rem;
}

.history-info h3 {
  color: #e5e7eb;
  margin: 0 0 0.5rem 0;
}

.history-meta {
  display: flex;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.model-badge, .mode-badge, .status-badge {
  padding: 0.25rem 0.75rem;
  border-radius: 4px;
  font-size: 0.875rem;
  font-weight: 600;
}

.model-badge {
  background: rgba(59, 130, 246, 0.2);
  color: #60a5fa;
  border: 1px solid rgba(59, 130, 246, 0.3);
}

.mode-badge {
  background: rgba(139, 92, 246, 0.2);
  color: #a78bfa;
  border: 1px solid rgba(139, 92, 246, 0.3);
}

.status-badge {
  text-transform: uppercase;
}

.status-badge.completed {
  background: rgba(16, 185, 129, 0.2);
  color: #10b981;
  border: 1px solid rgba(16, 185, 129, 0.3);
}

.status-badge.failed {
  background: rgba(239, 68, 68, 0.2);
  color: #ef4444;
  border: 1px solid rgba(239, 68, 68, 0.3);
}

.history-date {
  color: #9ca3af;
  font-size: 0.875rem;
}

.btn-delete {
  padding: 0.5rem 1rem;
  background: rgba(239, 68, 68, 0.2);
  color: #ef4444;
  border: 1px solid rgba(239, 68, 68, 0.3);
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.875rem;
  transition: all 0.3s;
}

.btn-delete:hover:not(:disabled) {
  background: rgba(239, 68, 68, 0.3);
  border-color: rgba(239, 68, 68, 0.5);
  transform: translateY(-1px);
}

.btn-delete:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.history-metrics {
  display: flex;
  gap: 2rem;
  margin-bottom: 1.5rem;
  padding: 1rem;
  background: rgba(31, 41, 55, 0.5);
  border-radius: 6px;
}

.metric {
  display: flex;
  flex-direction: column;
}

.metric-label {
  font-size: 0.875rem;
  color: #9ca3af;
  margin-bottom: 0.25rem;
}

.metric-value {
  font-size: 1.25rem;
  font-weight: 600;
  color: #e5e7eb;
}

.history-result {
  margin-top: 1.5rem;
}

.result-images {
  margin-bottom: 1.5rem;
}

.image-pair {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
}

.image-item, .image-single {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.image-item h5, .image-single h5 {
  color: #d1d5db;
  font-size: 1rem;
  margin: 0;
  text-align: center;
}

.result-image {
  max-width: 100%;
  border: 1px solid rgba(75, 85, 99, 0.5);
  border-radius: 6px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
}

.result-image-small {
  max-width: 100%;
  max-height: 200px;
  border: 1px solid rgba(75, 85, 99, 0.5);
  border-radius: 4px;
}

.detections-list {
  margin-top: 1.5rem;
}

.detections-list h4 {
  color: #e5e7eb;
  margin-bottom: 1rem;
}

.detections-table {
  width: 100%;
  border-collapse: collapse;
  background: rgba(31, 41, 55, 0.5);
  border-radius: 6px;
  overflow: hidden;
}

.detections-table th {
  background: rgba(59, 130, 246, 0.2);
  color: #e5e7eb;
  padding: 0.75rem;
  text-align: left;
  font-weight: 600;
}

.detections-table td {
  padding: 0.75rem;
  color: #d1d5db;
  border-top: 1px solid rgba(75, 85, 99, 0.3);
}

.statistics-row {
  background: rgba(139, 92, 246, 0.1);
}

.statistics-cell {
  padding: 1rem;
}

.stat-item {
  margin-left: 1rem;
  color: #a78bfa;
}

.batch-info {
  margin-bottom: 1.5rem;
  padding: 1rem;
  background: rgba(31, 41, 55, 0.5);
  border-radius: 6px;
  color: #d1d5db;
}

.batch-results {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 1.5rem;
}

.batch-item {
  background: rgba(31, 41, 55, 0.5);
  padding: 1rem;
  border-radius: 6px;
  border: 1px solid rgba(75, 85, 99, 0.3);
}

.batch-item h5 {
  color: #e5e7eb;
  margin: 0 0 0.75rem 0;
  font-size: 0.875rem;
}

.batch-images {
  margin-bottom: 0.75rem;
}

.batch-images .image-pair {
  gap: 0.75rem;
}

.batch-images h6 {
  color: #9ca3af;
  font-size: 0.75rem;
  margin: 0 0 0.25rem 0;
}

.batch-counts {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.count-badge {
  padding: 0.25rem 0.5rem;
  background: rgba(59, 130, 246, 0.2);
  color: #60a5fa;
  border-radius: 4px;
  font-size: 0.75rem;
}

.fade-in {
  animation: fadeIn 0.5s ease-in;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
