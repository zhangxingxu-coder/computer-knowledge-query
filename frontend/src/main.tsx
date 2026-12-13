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
  const domStyles = document.querySelectorAll('style[data-css-hash]')
  let domCss = ''
  domStyles.forEach(s => { domCss += s.textContent || s.innerHTML })
  const extracted = extractStyle(cache)
  const marker = document.createElement('div')
  marker.id = 'extract-marker'
  marker.style.cssText = 'position:fixed;top:0;left:0;z-index:99999;background:red;color:white;font-size:12px;padding:4px;'
  marker.textContent = 'DOM_N=' + domStyles.length + ' DOM_LEN=' + domCss.length + ' EXT_LEN=' + extracted.length
  document.body.appendChild(marker)
  if (domCss) {
    const style = document.createElement('style')
    style.setAttribute('data-antd-dom', 'true')
    style.innerHTML = domCss
    document.body.appendChild(style)
  }
  if (extracted) {
    const style = document.createElement('style')
    style.setAttribute('data-antd-ext', 'true')
    style.innerHTML = extracted
    document.body.appendChild(style)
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