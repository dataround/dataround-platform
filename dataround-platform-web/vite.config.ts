import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

const baseUrl = '/dataplatform';

export default defineConfig({
  base: baseUrl,
  build: {
    outDir: '../dataround-platform-svc/src/main/resources/static',
  },
  server: {
    proxy: {
      '/dataplatform/api': {  
        target: 'http://localhost:5670',  
        changeOrigin: true,  
        rewrite: (path) => path.replace(/^\/dataplatform\/api/, "/dataplatform/api/"),
        configure: (proxy, options) => {
          proxy.on('proxyReq', (proxyReq, req, res, options) => {
            proxyReq.setHeader('X-Forwarded-Port', '5173');
          });
        }
      }
     },
  },
  css: {
    preprocessorOptions: {
      less: {
        modifyVars: {

        },
        javascriptEnabled: true,
      },
    },
  },
  plugins: [react()],
})
