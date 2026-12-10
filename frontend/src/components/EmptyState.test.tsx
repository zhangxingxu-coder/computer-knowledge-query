/**
 * 计算机知识查询软件 — 空状态引导组件测试
 * 覆盖默认描述、自定义描述、操作按钮回调、extra 内容
 * mock antd Empty 与 Button
 */

import React from 'react'
import { render, screen, fireEvent } from '@testing-library/react'
import EmptyState from './EmptyState'

jest.mock('antd', () => {
  const React = jest.requireActual('react')
  return {
    Empty: (props: { description: React.ReactNode }) =>
      React.createElement('div', null, props.description),
    Button: (props: { onClick?: () => void; children: React.ReactNode }) =>
      React.createElement('button', { onClick: props.onClick }, props.children),
  }
})

describe('EmptyState', () => {
  test('默认描述为暂无数据', () => {
    render(<EmptyState />)
    expect(screen.getByText('暂无数据')).toBeInTheDocument()
  })

  test('自定义描述文案', () => {
    render(<EmptyState description="暂无知识点" />)
    expect(screen.getByText('暂无知识点')).toBeInTheDocument()
  })

  test('操作按钮点击触发回调', () => {
    const onAction = jest.fn()
    render(<EmptyState actionText="返回首页" onAction={onAction} />)
    fireEvent.click(screen.getByText('返回首页'))
    expect(onAction).toHaveBeenCalled()
  })

  test('无 actionText 时不渲染按钮', () => {
    render(<EmptyState description="空" />)
    expect(screen.queryByRole('button')).toBeNull()
  })

  test('extra 内容渲染', () => {
    render(<EmptyState extra={<span>额外内容</span>} />)
    expect(screen.getByText('额外内容')).toBeInTheDocument()
  })

  test('仅有 actionText 无 onAction 时不渲染按钮', () => {
    render(<EmptyState actionText="操作" />)
    expect(screen.queryByRole('button')).toBeNull()
  })
})