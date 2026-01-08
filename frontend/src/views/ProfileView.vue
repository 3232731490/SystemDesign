<template>
  <div class="profile-container">
    <div class="profile-card">
      <h2>User Profile</h2>
      
      <div v-if="loading" class="loading">Loading profile...</div>
      <div v-else-if="error" class="error-message">{{ error }}</div>
      
      <form v-else @submit.prevent="handleUpdate" class="profile-form">
        <div class="form-group">
          <label>Username</label>
          <input 
            v-model="form.username" 
            type="text" 
            required 
            placeholder="Enter username"
            minlength="3"
            maxlength="50"
          />
        </div>
        
        <div class="form-group">
          <label>Phone</label>
          <input 
            v-model="form.phone" 
            type="tel" 
            placeholder="Enter phone number"
          />
        </div>
        
        <div class="form-group">
          <label>Gender</label>
          <select v-model="form.gender">
            <option value="">Select gender</option>
            <option value="MALE">Male</option>
            <option value="FEMALE">Female</option>
            <option value="OTHER">Other</option>
          </select>
        </div>
        
        <div v-if="updateError" class="error-message">{{ updateError }}</div>
        <div v-if="updateSuccess" class="success-message">{{ updateSuccess }}</div>
        
        <button type="submit" class="btn btn-primary" :disabled="updating">
          {{ updating ? 'Updating...' : 'Update Profile' }}
        </button>
      </form>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import api from '../services/api'
import { useAuthStore } from '../stores/auth'

export default {
  name: 'ProfileView',
  setup() {
    const authStore = useAuthStore()
    const form = ref({
      username: '',
      phone: '',
      gender: ''
    })
    const loading = ref(true)
    const error = ref('')
    const updating = ref(false)
    const updateError = ref('')
    const updateSuccess = ref('')
    
    const loadProfile = async () => {
      loading.value = true
      error.value = ''
      try {
        const response = await api.get('/auth/profile')
        form.value = {
          username: response.data.username || '',
          phone: response.data.phone || '',
          gender: response.data.gender || ''
        }
      } catch (err) {
        if (err.response) {
          error.value = err.response.data || 'Failed to load profile'
        } else {
          error.value = 'Network error. Please try again.'
        }
      } finally {
        loading.value = false
      }
    }
    
    const handleUpdate = async () => {
      updating.value = true
      updateError.value = ''
      updateSuccess.value = ''
      
      try {
        const response = await api.put('/auth/profile', form.value)
        // Refresh user info in auth store by calling checkAuth
        await authStore.checkAuth()
        updateSuccess.value = 'Profile updated successfully!'
        setTimeout(() => {
          updateSuccess.value = ''
        }, 3000)
      } catch (err) {
        if (err.response) {
          updateError.value = err.response.data || 'Failed to update profile'
        } else {
          updateError.value = 'Network error. Please try again.'
        }
      } finally {
        updating.value = false
      }
    }
    
    onMounted(() => {
      loadProfile()
    })
    
    return {
      form,
      loading,
      error,
      updating,
      updateError,
      updateSuccess,
      handleUpdate
    }
  }
}
</script>

<style scoped>
.profile-container {
  max-width: 800px;
  margin: 2rem auto;
  padding: 0 2rem;
}

.profile-card {
  background: rgba(17, 24, 39, 0.8);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(0, 150, 255, 0.3);
  border-radius: 12px;
  padding: 2.5rem;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
}

.profile-card h2 {
  color: #e5e7eb;
  margin-bottom: 2rem;
  text-align: center;
  font-size: 1.75rem;
  text-shadow: 0 0 10px rgba(0, 150, 255, 0.5);
}

.profile-form {
  max-width: 500px;
  margin: 0 auto;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  color: #d1d5db;
  margin-bottom: 0.5rem;
  font-weight: 500;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 0.75rem;
  background: rgba(31, 41, 55, 0.8);
  border: 1px solid rgba(75, 85, 99, 0.5);
  border-radius: 6px;
  color: #e5e7eb;
  font-size: 1rem;
  transition: border-color 0.3s, box-shadow 0.3s;
}

.form-group input:focus,
.form-group select:focus {
  outline: none;
  border-color: rgba(0, 150, 255, 0.6);
  box-shadow: 0 0 0 3px rgba(0, 150, 255, 0.1);
}

.btn {
  width: 100%;
  padding: 0.875rem;
  font-size: 1.1rem;
  font-weight: 600;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-primary {
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  color: white;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
}

.btn-primary:hover:not(:disabled) {
  background: linear-gradient(135deg, #2563eb, #1d4ed8);
  box-shadow: 0 6px 16px rgba(59, 130, 246, 0.5);
  transform: translateY(-2px);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.loading {
  text-align: center;
  color: #9ca3af;
  padding: 2rem;
}

.error-message {
  color: #ef4444;
  background: rgba(239, 68, 68, 0.1);
  border: 1px solid rgba(239, 68, 68, 0.3);
  padding: 0.75rem;
  border-radius: 6px;
  margin-bottom: 1rem;
  text-align: center;
}

.success-message {
  color: #10b981;
  background: rgba(16, 185, 129, 0.1);
  border: 1px solid rgba(16, 185, 129, 0.3);
  padding: 0.75rem;
  border-radius: 6px;
  margin-bottom: 1rem;
  text-align: center;
}
</style>
