/**
 * 计算机知识查询软件 — 高亮文本渲染器测试
 * 覆盖关键词高亮、多关键词、HTML 转义防 XSS、空文本
 */

import React from 'react'
import { render } from '@testing-library/react'
import HighlightText from './HighlightText'

describe('HighlightText', () => {
  test('无关键词时返回转义文本', () => {
    const { container } = render(<HighlightText text="进程死锁" />)
    expect(container.innerHTML).toBe('<span>进程死锁</span>')
  })

  test('单个关键词用 mark 包裹', () => {
    const { container } = render(<HighlightText text="进程死锁" keywords="死锁" />)
    expect(container.innerHTML).toContain('<mark>死锁</mark>')
  })

  test('多个关键词（数组）均高亮', () => {
    const { container } = render(
      <HighlightText text="进程死锁调度" keywords={['死锁', '进程']} />,
    )
    expect(container.innerHTML).toContain('<mark>死锁</mark>')
    expect(container.innerHTML).toContain('<mark>进程</mark>')
  })

  test('关键词以 | 分隔', () => {
    const { container } = render(
      <HighlightText text="进程死锁调度" keywords="死锁|进程" />,
    )
    expect(container.innerHTML).toContain('<mark>死锁</mark>')
    expect(container.innerHTML).toContain('<mark>进程</mark>')
  })

  test('默认转义 HTML 防 XSS', () => {
    const { container } = render(<HighlightText text="<script>alert(1)</script>" />)
    expect(container.innerHTML).toContain('&lt;script&gt;')
    expect(container.innerHTML).not.toContain('<script>')
  })

  test('escapeHtml=false 时不转义', () => {
    const { container } = render(
      <HighlightText text="<b>加粗</b>" keywords="" escapeHtml={false} />,
    )
    expect(container.innerHTML).toContain('<b>加粗</b>')
  })

  test('空文本返回空 span', () => {
    const { container } = render(<HighlightText text="" />)
    expect(container.innerHTML).toBe('<span></span>')
  })

  test('空白关键词不高亮', () => {
    const { container } = render(<HighlightText text="进程死锁" keywords="   " />)
    expect(container.innerHTML).toBe('<span>进程死锁</span>')
  })
})