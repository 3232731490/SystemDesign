<template>
  <div class="task-detail-view">
    <div class="container">
      <div v-if="loading" class="loading">Loading task details...</div>
      
      <div v-else-if="task" class="task-detail">
        <h2>Task #{{ task.id }}</h2>
        
        <div class="task-info">
          <div class="info-item">
            <span class="label">Model:</span>
            <span class="value">{{ task.modelName }}</span>
          </div>
          <div class="info-item">
            <span class="label">Status:</span>
            <span :class="['status-badge', task.status.toLowerCase()]">
              {{ task.status }}
            </span>
          </div>
          <div class="info-item">
            <span class="label">Created:</span>
            <span class="value">{{ formatDate(task.createdAt) }}</span>
          </div>
          <div v-if="task.completedAt" class="info-item">
            <span class="label">Completed:</span>
            <span class="value">{{ formatDate(task.completedAt) }}</span>
          </div>
        </div>
        
        <div v-if="task.status === 'COMPLETED'" class="task-metrics">
          <h3>Performance Metrics</h3>
          <div class="metrics-grid">
            <div class="metric-card">
              <div class="metric-label">Inference Time</div>
              <div class="metric-value">{{ task.inferenceTimeMs }} ms</div>
            </div>
            <div class="metric-card">
              <div class="metric-label">FPS</div>
              <div class="metric-value">{{ task.fps?.toFixed(2) }}</div>
            </div>
            <div class="metric-card">
              <div class="metric-label">Detections</div>
              <div class="metric-value">{{ task.detectionCount || 0 }}</div>
            </div>
          </div>
        </div>
        
        <div v-if="task.errorMessage" class="error-section">
          <h3>Error</h3>
          <div class="error-message">{{ task.errorMessage }}</div>
        </div>
        
        <div v-if="task.resultImagePath" class="result-section">
          <h3>Result Image</h3>
          <img 
            :src="`http://localhost:8080${task.resultImagePath}`" 
            alt="Result"
            class="result-image"
          />
        </div>
      </div>
      
      <div v-else class="error-state">
        Task not found
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import api from '../services/api'
import { useAuthStore } from '../stores/auth'

export default {
  name: 'TaskDetailView',
  setup() {
    const route = useRoute()
    const authStore = useAuthStore()
    
    const task = ref(null)
    const loading = ref(true)
    
    const loadTask = async () => {
      try {
        loading.value = true
        const response = await api.get(`/tasks/${route.params.id}`, {
          headers: { 'X-Session-Id': authStore.sessionId }
        })
        task.value = response.data
      } catch (error) {
        console.error('Failed to load task:', error)
      } finally {
        loading.value = false
      }
    }
    
    const formatDate = (dateString) => {
      if (!dateString) return '-'
      const date = new Date(dateString)
      return date.toLocaleString()
    }
    
    onMounted(() => {
      loadTask()
    })
    
    return {
      task,
      loading,
      formatDate
    }
  }
}
</script>

<style scoped>
.task-detail-view {
  padding: 2rem;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
}

.loading, .error-state {
  text-align: center;
  padding: 3rem;
  color: #777;
}

.task-detail {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.task-info {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
  margin-bottom: 2rem;
  padding: 1rem;
  background: #f8f9fa;
  border-radius: 4px;
}

.info-item {
  display: flex;
  flex-direction: column;
}

.label {
  font-size: 0.9rem;
  color: #777;
  margin-bottom: 0.25rem;
}

.value {
  font-weight: 500;
  color: #2c3e50;
}

.status-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.85rem;
  font-weight: 500;
}

.status-badge.completed {
  background-color: #d4edda;
  color: #155724;
}

.status-badge.failed {
  background-color: #f8d7da;
  color: #721c24;
}

.task-metrics {
  margin: 2rem 0;
}

.metrics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
  margin-top: 1rem;
}

.metric-card {
  padding: 1.5rem;
  background: #f8f9fa;
  border-radius: 4px;
  text-align: center;
}

.metric-label {
  font-size: 0.9rem;
  color: #777;
  margin-bottom: 0.5rem;
}

.metric-value {
  font-size: 2rem;
  font-weight: 600;
  color: #2c3e50;
}

.error-section {
  margin: 2rem 0;
  padding: 1rem;
  background: #fee;
  border-radius: 4px;
}

.error-message {
  color: #e74c3c;
}

.result-section {
  margin: 2rem 0;
}

.result-image {
  max-width: 100%;
  border: 1px solid #ddd;
  border-radius: 4px;
}
</style>
