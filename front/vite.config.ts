import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// En développement, /api/* est relayé vers le back Spring Boot (port 8080) sans le préfixe :
// /api/notes -> http://localhost:8080/notes. Le préfixe évite le conflit entre les routes
// du front (/notes/12) et celles du back qui servent aussi des pages Thymeleaf.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (chemin) => chemin.replace(/^\/api/, ''),
      },
    },
  },
});
