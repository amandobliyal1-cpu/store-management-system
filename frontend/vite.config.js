import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// If VITE_API_BASE_URL is empty, the app calls relative /api/... URLs and this
// dev proxy forwards them to Spring Boot. That sidesteps the missing
// @CrossOrigin on some backend controllers (see README).
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: { '/api': { target: 'http://localhost:8080', changeOrigin: true } },
  },
})
