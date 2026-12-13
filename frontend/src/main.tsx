import React, { useLayoutEffect } from 'react'
import ReactDOM from 'react-dom/client'
import { HashRouter } from 'react-router-dom'
import { ConfigProvider } from 'antd'
import { StyleProvider, createCache, extractStyle } from '@ant-design/cssinjs'
import zhCN from 'antd/lib/locale/zh_CN'
import App from './App'
import './styles/global.css'

const cache = createCache()

function StyleExtractor() {
  useLayoutEffect(() => {
    const css = extractStyle(cache)
    if (css && typeof document !== 'undefined') {
      const style = document.createElement('style')
      style.setAttribute('data-antd-extract', 'true')
      style.innerHTML = css
      document.body.appendChild(style)
    }
  }, [cache])
  return null
}

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <StyleProvider cache={cache} container={document.body}>
      <StyleExtractor />
      <ConfigProvider locale={zhCN}>
        <HashRouter>
          <App />
        </HashRouter>
      </ConfigProvider>
    </StyleProvider>
  </React.StrictMode>,
)