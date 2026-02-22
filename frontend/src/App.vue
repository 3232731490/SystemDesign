<template>
  <div id="app">
    <nav class="navbar">
      <div class="nav-container">
        <h1 class="nav-title">Multispectral Detection System</h1>
        <div class="nav-links" v-if="isAuthenticated">
          <router-link to="/" class="nav-link">Detection</router-link>
          <router-link to="/history" class="nav-link">History</router-link>
          <router-link to="/ai" class="nav-link">AI 助手</router-link>
          <router-link to="/profile" class="nav-link">Profile</router-link>
        </div>
        <div class="nav-actions" v-if="isAuthenticated">
          <span class="user-info">{{ currentUser?.username }} ({{ currentUser?.role }})</span>
          <button @click="logout" class="btn btn-secondary">Logout</button>
        </div>
        <div class="nav-actions" v-else>
          <router-link to="/login" class="btn btn-primary">Login</router-link>
          <router-link to="/register" class="btn btn-secondary">Register</router-link>
        </div>
      </div>
    </nav>
    <router-view />
  </div>
</template>

<script>
import { computed } from 'vue'
import { useAuthStore } from './stores/auth'
import { useRouter } from 'vue-router'

export default {
  name: 'App',
  setup() {
    const authStore = useAuthStore()
    const router = useRouter()
    
    const isAuthenticated = computed(() => authStore.isAuthenticated)
    const currentUser = computed(() => authStore.user)
    
    const logout = async () => {
      await authStore.logout()
      router.push('/login')
    }
    
    return {
      isAuthenticated,
      currentUser,
      logout
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
  background: linear-gradient(135deg, #0a0e27 0%, #1a1f3a 25%, #0f1419 50%, #1a1f3a 75%, #0a0e27 100%);
  background-size: 400% 400%;
  animation: gradientShift 15s ease infinite;
  min-height: 100vh;
}

@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

#app {
  min-height: 100vh;
}

.navbar {
  background: rgba(15, 20, 25, 0.9);
  backdrop-filter: blur(10px);
  color: white;
  padding: 1rem 0;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.5);
  border-bottom: 1px solid rgba(0, 150, 255, 0.3);
  position: relative;
  z-index: 100;
}

.navbar::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(90deg, 
    rgba(0, 150, 255, 0.1) 0%, 
    transparent 50%, 
    rgba(138, 43, 226, 0.1) 100%);
  pointer-events: none;
}

.nav-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.nav-title {
  font-size: 1.5rem;
  font-weight: 600;
  text-shadow: 0 0 10px rgba(0, 150, 255, 0.5);
  letter-spacing: 1px;
  position: relative;
  z-index: 1;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  position: relative;
  z-index: 1;
}

.nav-link {
  color: #e5e7eb;
  text-decoration: none;
  font-size: 0.95rem;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  transition: all 0.3s;
  position: relative;
}

.nav-link:hover {
  background: rgba(0, 150, 255, 0.2);
  color: #60a5fa;
}

.nav-link.router-link-active {
  background: rgba(0, 150, 255, 0.3);
  color: #60a5fa;
  box-shadow: 0 0 10px rgba(0, 150, 255, 0.3);
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 1rem;
  position: relative;
  z-index: 1;
}

.user-info {
  font-size: 0.9rem;
  opacity: 0.9;
}

.btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: background-color 0.2s;
}

.btn-secondary {
  background-color: rgba(108, 117, 125, 0.8);
  color: white;
  border: 1px solid rgba(108, 117, 125, 0.5);
}

.btn-secondary:hover {
  background-color: rgba(90, 98, 104, 0.9);
}

.btn-primary {
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  color: white;
  border: none;
}

.btn-primary:hover {
  background: linear-gradient(135deg, #2563eb, #1d4ed8);
}
</style>
