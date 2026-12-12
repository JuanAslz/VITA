import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// NutriRed corre en su propio puerto (5190). El proxy reenvía /soap al servicio SOAP de VITA (8081).
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5190,
    strictPort: true,
    proxy: {
      '/soap': {
        target: 'http://localhost:8081',
        changeOrigin: true,
      },
    },
  },
})
