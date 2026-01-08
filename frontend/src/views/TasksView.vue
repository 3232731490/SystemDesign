<template>
  <div class="tasks-view">
    <div class="container">
      <h2>Detection Task History</h2>
      
      <div v-if="loading" class="loading">Loading tasks...</div>
      
      <div v-else-if="tasks.length === 0" class="empty-state">
        No tasks found. Run a detection to see results here.
      </div>
      
      <div v-else class="tasks-list">
        <table class="tasks-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Model</th>
              <th>Status</th>
              <th>Detections</th>
              <th>Time (ms)</th>
              <th>FPS</th>
              <th>Created</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="task in tasks" :key="task.id">
              <td>{{ task.id }}</td>
              <td>{{ task.modelName }}</td>
              <td>
                <span :class="['status-badge', task.status.toLowerCase()]">
                  {{ task.status }}
                </span>
              </td>
              <td>{{ task.detectionCount || 0 }}</td>
              <td>{{ task.inferenceTimeMs || '-' }}</td>
              <td>{{ task.fps ? task.fps.toFixed(2) : '-' }}</td>
              <td>{{ formatDate(task.createdAt) }}</td>
              <td>
                <button 
                  @click="viewTask(task.id)" 
                  class="btn btn-sm btn-primary"
                >
                  View
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../services/api'
import { useAuthStore } from '../stores/auth'

export default {
  name: 'TasksView',
  setup() {
    const router = useRouter()
    const authStore = useAuthStore()
    
    const tasks = ref([])
    const loading = ref(true)
    
    const loadTasks = async () => {
      try {
        loading.value = true
        const response = await api.get('/tasks', {
          headers: { 'X-Session-Id': authStore.sessionId }
        })
        tasks.value = response.data
      } catch (error) {
        console.error('Failed to load tasks:', error)
      } finally {
        loading.value = false
      }
    }
    
    const viewTask = (taskId) => {
      router.push(`/tasks/${taskId}`)
    }
    
    const formatDate = (dateString) => {
      if (!dateString) return '-'
      const date = new Date(dateString)
      return date.toLocaleString()
    }
    
    onMounted(() => {
      loadTasks()
    })
    
    return {
      tasks,
      loading,
      viewTask,
      formatDate
    }
  }
}
</script>

<style scoped>
.tasks-view {
  padding: 2rem;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
}

h2 {
  color: #2c3e50;
  margin-bottom: 2rem;
}

.loading, .empty-state {
  text-align: center;
  padding: 3rem;
  color: #777;
}

.tasks-list {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.tasks-table {
  width: 100%;
  border-collapse: collapse;
}

.tasks-table th,
.tasks-table td {
  padding: 0.75rem;
  text-align: left;
  border-bottom: 1px solid #ddd;
}

.tasks-table th {
  background-color: #f8f9fa;
  font-weight: 600;
  color: #555;
}

.status-badge {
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

.status-badge.processing {
  background-color: #fff3cd;
  color: #856404;
}

.status-badge.pending {
  background-color: #d1ecf1;
  color: #0c5460;
}

.btn-sm {
  padding: 0.25rem 0.75rem;
  font-size: 0.85rem;
}
</style>
