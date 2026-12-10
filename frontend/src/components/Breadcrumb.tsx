/**
 * 计算机知识查询软件 — 面包屑导航组件
 *
 * 严格遵循 design.md 第 4.1 节 FR-01.4：
 * - 基于当前路由路径解析领域→主题→子主题→知识点
 * - 支持自定义面包屑项覆盖
 */

import React, { useMemo } from 'react'
import { Breadcrumb as AntBreadcrumb } from 'antd'
import { Link } from 'react-router-dom'
import type { BreadcrumbPath } from '@/types'

interface BreadcrumbItem {
  /** 显示名称 */
  title: string
  /** 跳转路径（可空，空则不跳转） */
  path?: string
}

interface BreadcrumbProps {
  /** 自定义面包屑项（优先于路由解析） */
  items?: BreadcrumbItem[]
  /** 知识点详情面包屑路径（design.md 6.3 BreadcrumbPath[]） */
  path?: BreadcrumbPath[]
}

/** 路由路径 -> 默认面包屑项映射 */
function defaultItemsFromPath(pathname: string): BreadcrumbItem[] {
  const items: BreadcrumbItem[] = [{ title: '首页', path: '/' }]
  if (pathname === '/' || pathname === '') return items

  const segments = pathname.split('/').filter(Boolean)
  // 已知路由映射
  const routeLabels: Record<string, string> = {
    domains: '领域知识',
    majors: '课程浏览',
    books: '著作阅读',
    search: '搜索',
    login: '登录',
    admin: '管理',
  }

  for (let i = 0; i < segments.length; i++) {
    const seg = segments[i]
    if (seg === undefined) continue
    // 参数段（如 :domainId）不展示为独立项，但保留上级
    if (i % 2 === 0 && routeLabels[seg]) {
      items.push({ title: routeLabels[seg], path: `/${segments.slice(0, i + 1).join('/')}` })
    }
  }
  return items
}

/**
 * 面包屑导航组件
 * 基于当前路由路径或自定义项渲染（FR-01.4）
 */
export default function Breadcrumb({ items, path }: BreadcrumbProps): React.ReactElement {
  const resolvedItems = useMemo<BreadcrumbItem[]>(() => {
    if (items && items.length > 0) return items
    if (path && path.length > 0) {
      // 知识点详情面包屑路径：领域→主题→子主题→知识点
      return path.map((p) => ({ title: p.领域 || p.主题 || p.子主题 || '' }))
    }
    return defaultItemsFromPath(window.location.pathname)
  }, [items, path])

  return (
    <AntBreadcrumb style={{ margin: '16px 0' }}>
      {resolvedItems.map((item, index) => {
        const isLast = index === resolvedItems.length - 1
        return (
          <AntBreadcrumb.Item key={`${item.title}-${index}`}>
            {item.path && !isLast ? (
              <Link to={item.path}>{item.title}</Link>
            ) : (
              <span style={{ color: isLast ? 'rgba(0,0,0,0.88)' : undefined }}>
                {item.title}
              </span>
            )}
          </AntBreadcrumb.Item>
        )
      })}
    </AntBreadcrumb>
  )
}