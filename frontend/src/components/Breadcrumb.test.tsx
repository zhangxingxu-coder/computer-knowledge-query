/**
 * 计算机知识查询软件 — 面包屑导航测试
 * 覆盖自定义 items、path 映射、默认路径解析
 * mock antd Breadcrumb 与 react-router-dom Link
 */

import React from 'react'
import { render, screen } from '@testing-library/react'
import Breadcrumb from './Breadcrumb'

jest.mock('antd', () => {
  const React = jest.requireActual('react')
  const Breadcrumb = (props: { children: React.ReactNode }) =>
    React.createElement('div', null, props.children)
  Breadcrumb.Item = (props: { children: React.ReactNode }) =>
    React.createElement('span', null, props.children)
  return { Breadcrumb }
})

jest.mock('react-router-dom', () => {
  const React = jest.requireActual('react')
  return {
    Link: (props: { children: React.ReactNode }) => React.createElement('a', null, props.children),
  }
})

describe('Breadcrumb', () => {
  test('自定义 items 渲染全部项', () => {
    render(<Breadcrumb items={[{ title: '首页', path: '/' }, { title: '领域知识' }]} />)
    expect(screen.getByText('首页')).toBeInTheDocument()
    expect(screen.getByText('领域知识')).toBeInTheDocument()
  })

  test('path 映射为面包屑项（领域→主题→子主题）', () => {
    render(
      <Breadcrumb
        path={[
          { 领域: '操作系统', 主题: '', 子主题: '' },
          { 领域: '', 主题: '进程', 子主题: '' },
          { 领域: '', 主题: '', 子主题: '同步' },
        ]}
      />,
    )
    expect(screen.getByText('操作系统')).toBeInTheDocument()
    expect(screen.getByText('进程')).toBeInTheDocument()
    expect(screen.getByText('同步')).toBeInTheDocument()
  })

  test('无 items 无 path 时使用默认路径（首页）', () => {
    render(<Breadcrumb />)
    expect(screen.getByText('首页')).toBeInTheDocument()
  })

  test('items 优先于 path', () => {
    render(
      <Breadcrumb
        items={[{ title: '自定义' }]}
        path={[{ 领域: '操作系统', 主题: '', 子主题: '' }]}
      />,
    )
    expect(screen.getByText('自定义')).toBeInTheDocument()
    expect(screen.queryByText('操作系统')).toBeNull()
  })
})