import { defineConfig, Plugin } from 'vite'
import react from '@vitejs/plugin-react'
import path from 'path'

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

function antdStyleExtractor(): Plugin {
  return {
    name: 'antd-style-extractor',
    transformIndexHtml: {
      enforce: 'post',
      async transform(html: string) {
        try {
          const { createCache, extractStyle, StyleProvider } = await import('@ant-design/cssinjs')
          const React = await import('react')
          const { renderToString } = await import('react-dom/server')
          const { ConfigProvider } = await import('antd')

          const cache = createCache()

          const localStorageMock = {
            getItem: () => null,
            setItem: () => {},
            removeItem: () => {},
            clear: () => {},
            key: () => null,
            length: 0,
          }
          const origLocalStorage = globalThis.localStorage
          Object.defineProperty(globalThis, 'localStorage', {
            value: localStorageMock,
            configurable: true,
          })

          let css = ''
          try {
            const App = await import('./src/App')
            const { MemoryRouter } = await import('react-router-dom')
            const appElement = React.createElement(
              StyleProvider,
              { cache },
              React.createElement(
                ConfigProvider,
                { locale: {} },
                React.createElement(
                  MemoryRouter,
                  null,
                  React.createElement(App.default)
                )
              )
            )
            renderToString(appElement)
            css = extractStyle(cache)
          } finally {
            Object.defineProperty(globalThis, 'localStorage', {
              value: origLocalStorage,
              configurable: true,
            })
          }

          if (css) {
            const styleTag = `<style data-antd-ssr="true">${css}</style>`
            html = html.replace('</head>', `${styleTag}\n  </head>`)
          }
        } catch (e) {
          console.error('[antd-style-extractor] failed:', e)
        }
        return html
      },
    },
  }
}

export default defineConfig({
  base: './',
  plugins: [react(), moveModuleScriptToBody(), antdStyleExtractor()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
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