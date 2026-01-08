import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '../services/api'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(null)
  const sessionId = ref(null)
  
  const isAuthenticated = computed(() => !!user.value && !!sessionId.value)
  
  async function login(username, password) {
    try {
      console.log('Attempting login for user:', username)
      const response = await api.post('/auth/login', { username, password })
      console.log('Login successful:', response.data)
      
      user.value = {
        userId: response.data.userId,
        username: response.data.username,
        role: response.data.role
      }
      sessionId.value = response.data.sessionId
      api.defaults.headers.common['X-Session-Id'] = sessionId.value
      
      return { success: true }
    } catch (error) {
      console.error('Login error:', error)
      console.error('Error response:', error.response)
      
      let errorMessage = 'Login failed'
      if (error.response) {
        // 服务器返回了响应
        if (error.response.status === 401) {
          errorMessage = 'Invalid username or password'
        } else if (error.response.status === 0 || error.code === 'ERR_NETWORK') {
          errorMessage = 'Cannot connect to server. Please ensure the backend is running on http://localhost:8080'
        } else {
          errorMessage = error.response.data || `Server error (${error.response.status})`
        }
      } else if (error.request) {
        // 请求已发送但没有收到响应
        errorMessage = 'No response from server. Please check if the backend is running.'
      } else {
        // 请求设置时出错
        errorMessage = error.message || 'Login failed'
      }
      
      return { success: false, error: errorMessage }
    }
  }
  
  async function logout() {
    try {
      await api.post('/auth/logout', {}, {
        headers: { 'X-Session-Id': sessionId.value }
      })
    } catch (error) {
      console.error('Logout error:', error)
    } finally {
      user.value = null
      sessionId.value = null
      delete api.defaults.headers.common['X-Session-Id']
    }
  }
  
  async function checkAuth() {
    if (!sessionId.value) return false
    
    try {
      const response = await api.get('/auth/me', {
        headers: { 'X-Session-Id': sessionId.value }
      })
      user.value = {
        userId: response.data.userId,
        username: response.data.username,
        role: response.data.role
      }
      return true
    } catch (error) {
      user.value = null
      sessionId.value = null
      return false
    }
  }
  
  function updateUserInfo(username) {
    if (user.value) {
      // Create a new object to ensure reactivity is triggered
      const updatedUser = {
        userId: user.value.userId,
        username: username,
        role: user.value.role
      }
      user.value = updatedUser
      console.log('Auth store user updated:', user.value)
    } else {
      console.warn('Cannot update user info: user is null')
    }
  }
  
  return {
    user,
    sessionId,
    isAuthenticated,
    login,
    logout,
    checkAuth,
    updateUserInfo
  }
})
