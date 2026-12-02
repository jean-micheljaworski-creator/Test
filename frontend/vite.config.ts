import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';
import { config } from './src/constants/config';

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  // Server options to bypass cors during development
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: config.BACKEND_URL,
        changeOrigin: true,
        secure: false,
      },
    },
  },
});