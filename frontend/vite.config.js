import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// Proxy browser API calls to the Spring backend during local development.
const backendTarget = process.env.VITE_DEV_API_TARGET || 'http://localhost:8085'

export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/api': {
        target: backendTarget,
        changeOrigin: true
      }
    }
  }
})
