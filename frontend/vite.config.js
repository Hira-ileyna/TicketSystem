import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// EN: Vite build configuration / TR: Vite build yapılandırması
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
  },
})
