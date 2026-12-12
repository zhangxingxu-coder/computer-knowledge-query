/**
 * 计算机知识查询软件 — 前端路由配置
 *
 * 严格遵循 design.md 第 3.1 节 与 tasks.md T-023：
 * - React Router 6
 * - 路由懒加载（T-032 性能：React.lazy + Suspense）
 * - 13 个页面组件路由
 */

import React, { lazy, Suspense } from 'react'
import type { RouteObject } from 'react-router-dom'
import { useRoutes } from 'react-router-dom'
import Layout from '@/components/Layout'
import Skeleton from '@/components/Skeleton'

/** 页面组件懒加载（NFR-01.2 页面首屏 ≤3s，路由按需加载） */
const HomePage = lazy(() => import('@/pages/HomePage'))
const DomainListPage = lazy(() => import('@/pages/DomainListPage'))
const DomainTreePage = lazy(() => import('@/pages/DomainTreePage'))
const KnowledgePointDetailPage = lazy(() => import('@/pages/KnowledgePointDetailPage'))
const MajorListPage = lazy(() => import('@/pages/MajorListPage'))
const CourseChapterPage = lazy(() => import('@/pages/CourseChapterPage'))
const BookListPage = lazy(() => import('@/pages/BookListPage'))
const BookReaderPage = lazy(() => import('@/pages/BookReaderPage'))
const SearchResultPage = lazy(() => import('@/pages/SearchResultPage'))
const AdvancedSearchPage = lazy(() => import('@/pages/AdvancedSearchPage'))
const LoginPage = lazy(() => import('@/pages/LoginPage'))
const ContentAdminPage = lazy(() => import('@/pages/ContentAdminPage'))
const UserManagerPage = lazy(() => import('@/pages/UserManagerPage'))

/** 路由懒加载包裹器（带骨架屏） */
function withSuspense(node: React.ReactNode): React.ReactNode {
  return <Suspense fallback={<Skeleton type="page" />}>{node}</Suspense>
}

/** 路由表（design.md 第 3.1 节 13 个页面） */
const routes: RouteObject[] = [
  {
    path: '/',
    element: <Layout />,
    children: [
      { index: true, element: withSuspense(<HomePage />) },
      { path: 'domains', element: withSuspense(<DomainListPage />) },
      { path: 'domains/:domainId', element: withSuspense(<DomainTreePage />) },
      {
        path: 'knowledge-points/:knowledgePointId',
        element: withSuspense(<KnowledgePointDetailPage />),
      },
      { path: 'majors', element: withSuspense(<MajorListPage />) },
      { path: 'courses/:courseId', element: withSuspense(<CourseChapterPage />) },
      { path: 'books', element: withSuspense(<BookListPage />) },
      { path: 'books/:bookId', element: withSuspense(<BookReaderPage />) },
      {
        path: 'books/:bookId/chapters/:chapterId',
        element: withSuspense(<BookReaderPage />),
      },
      { path: 'search', element: withSuspense(<SearchResultPage />) },
      { path: 'search/advanced', element: withSuspense(<AdvancedSearchPage />) },
      { path: 'login', element: withSuspense(<LoginPage />) },
      { path: 'admin/content', element: withSuspense(<ContentAdminPage />) },
      { path: 'admin/users', element: withSuspense(<UserManagerPage />) },
    ],
  },
]

/** 路由组件入口 */
export default function Router(): React.ReactElement {
  return useRoutes(routes)
}