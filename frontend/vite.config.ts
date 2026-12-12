import { defineConfig, Plugin } from 'vite'
import react from '@vitejs/plugin-react'

function moveModuleScriptToBody(): Plugin {
  return {
    name: 'move-module-script-to-body',
    transformIndexHtml: {
      enforce: 'post',
      transform(html: string) {
        const cssLinks = html.match(/<link\s+rel="stylesheet"[^>]*>/g) || []
        cssLinks.forEach(link => {
          html = html.replace(link, '')
        })
        if (cssLinks.length > 0) {
          const cssBlock = cssLinks.join('\n    ')
          html = html.replace('</body>', `    ${cssBlock}\n  </body>`)
        }
        const match = html.match(/<script\s+type="module"[^>]*><\/script>/)
        if (match) {
          const scriptTag = match[0]
          const srcMatch = scriptTag.match(/src="([^"]*)"/)
          const src = srcMatch ? srcMatch[1] : ''
          html = html.replace(scriptTag, '')
          const dynamicScript = `<script>var s=document.createElement('script');s.type='module';s.src='${src}';document.body.appendChild(s);</script>`
          html = html.replace('</body>', `    ${dynamicScript}\n  </body>`)
        }
        return html
      },
    },
  }
}

// 计算机知识查询软件 — Vite 构建配置
// 严格遵循 design.md 第 2/8 章：React 18 + TypeScript 5 严格模式 + 响应式 + 兼容性
// PWA 采用手动 manifest + sw.js（放 public/），不依赖 vite-plugin-pwa 插件
export default defineConfig({
  base: './',
  plugins: [react(), moveModuleScriptToBody()],
  resolve: {
    alias: {
      '@': '/src',
    },
  },
  server: {
    port: 5173,
    host: true,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  build: {
    outDir: 'dist',
    target: 'es2018',
    minify: 'esbuild',
    sourcemap: false,
    chunkSizeWarningLimit: 1500,
  },
})