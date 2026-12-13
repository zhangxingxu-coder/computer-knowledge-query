import React from 'react'
import ReactDOM from 'react-dom/client'
import { HashRouter } from 'react-router-dom'
import { ConfigProvider } from 'antd'
import { StyleProvider, createCache, extractStyle } from '@ant-design/cssinjs'
import zhCN from 'antd/lib/locale/zh_CN'
import App from './App'
import './styles/global.css'

const cache = createCache()

setTimeout(() => {
  try {
    const css = extractStyle(cache)
    if (css && typeof document !== 'undefined') {
      const style = document.createElement('style')
      style.setAttribute('data-antd-extract', 'true')
      style.innerHTML = css
      document.body.appendChild(style)
    }
    const marker = document.createElement('div')
    marker.id = 'extract-marker'
    marker.style.cssText = 'position:fixed;top:0;left:0;z-index:99999;background:red;color:white;font-size:12px;padding:4px;'
    marker.textContent = 'EXTRACT_RAN_LEN=' + (css ? css.length : 0)
    document.body.appendChild(marker)
  } catch (e) {
    const marker = document.createElement('div')
    marker.id = 'extract-marker'
    marker.style.cssText = 'position:fixed;top:0;left:0;z-index:99999;background:red;color:white;font-size:12px;padding:4px;'
    marker.textContent = 'EXTRACT_ERROR=' + (e && e.message ? e.message : String(e))
    document.body.appendChild(marker)
  }
}, 0)

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <StyleProvider cache={cache} container={document.body}>
      <ConfigProvider locale={zhCN}>
        <HashRouter>
          <App />
        </HashRouter>
      </ConfigProvider>
    </StyleProvider>
  </React.StrictMode>,
)