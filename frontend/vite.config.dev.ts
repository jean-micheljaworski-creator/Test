import { defineConfig, Plugin } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';
import { resolve } from 'path';
import { readFileSync } from 'fs';

// Plugin to serve index.dev.html in development mode
function devHtmlPlugin(): Plugin {
  return {
    name: 'dev-html-plugin',
    configureServer(server) {
      return () => {
        server.middlewares.use(async (req, res, next) => {
          // Intercept requests to root or index.html and serve index.dev.html
          if (req.url === '/' || req.url === '/index.html') {
            try {
              // Read the HTML file
              const htmlPath = resolve(__dirname, 'index.dev.html');
              const htmlContent = readFileSync(htmlPath, 'utf-8');
              // Transform it through Vite's HTML transformation pipeline
              const transformedHtml = await server.transformIndexHtml('/', htmlContent);
              res.statusCode = 200;
              res.setHeader('Content-Type', 'text/html');
              res.end(transformedHtml);
              return;
            } catch (error) {
              console.error('Error serving index.dev.html:', error);
            }
          }
          next();
        });
      };
    },
  };
}

// Development configuration for component sandbox
// This config uses real values instead of placeholders
export default defineConfig({
  plugins: [react(), tailwindcss(), devHtmlPlugin()],
  server: {
    port: 5175,
  },
  resolve: {
    preserveSymlinks: true,
    alias: [
      { find: '@', replacement: '/src' },
      // Redirect all possible config imports to config.dev in sandbox mode
      // This allows any file to import config without having a config.ts file
      { find: /^\.\.\/constants\/config$/, replacement: resolve(__dirname, 'src/constants/config.dev.ts') },
      { find: /^\.\/constants\/config$/, replacement: resolve(__dirname, 'src/constants/config.dev.ts') },
      { find: '/src/constants/config', replacement: resolve(__dirname, 'src/constants/config.dev.ts') },
      // Nested components import config from deeper relative paths (e.g. '../../../constants/config')
      { find: /^(\.\.\/)+constants\/config$/, replacement: resolve(__dirname, 'src/constants/config.dev.ts') },
      // Redirect useAuth imports to useAuth.dev for sandbox mode (mock implementation)
      { find: /^\.\.\/hooks\/useAuth$/, replacement: resolve(__dirname, 'src/hooks/useAuth.dev.ts') },
      { find: /^\.\/hooks\/useAuth$/, replacement: resolve(__dirname, 'src/hooks/useAuth.dev.ts') },
      { find: '/src/hooks/useAuth', replacement: resolve(__dirname, 'src/hooks/useAuth.dev.ts') },
    ],
  },
  build: {
    rollupOptions: {
      input: resolve(__dirname, 'index.dev.html'),
    },
  },
});
