/**
 * 计算机知识查询软件 — 全局布局组件
 *
 * 严格遵循 design.md 第 3.1 节 与 tasks.md T-023：
 * - 页头、页脚、导航
 * - 全局搜索框入口
 * - 响应式布局（1366-1920 宽度，NFR-04.2）
 */

import React, { Suspense, useState } from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom'
import { Layout as AntLayout, Menu, Input, Tooltip, Avatar, Dropdown, Space } from 'antd'
import type { MenuProps } from 'antd'
import {
  HomeOutlined,
  BookOutlined,
  DatabaseOutlined,
  SearchOutlined,
  LoginOutlined,
  LogoutOutlined,
  UserOutlined,
  SettingOutlined,
} from '@ant-design/icons'
import Skeleton from './Skeleton'
import SearchBox from './SearchBox'
import { useSessionStore } from '@/store/sessionStore'
import type { UserRole } from '@/types'

const { Header, Content, Footer } = AntLayout
const { Search } = Input

/** 导航菜单项 */
const navItems: MenuProps['items'] = [
  {
    key: 'home',
    label: <Link to="/">首页</Link>,
    icon: <HomeOutlined />,
  },
  {
    key: 'domains',
    label: <Link to="/domains">领域知识</Link>,
    icon: <DatabaseOutlined />,
  },
  {
    key: 'majors',
    label: <Link to="/majors">课程浏览</Link>,
    icon: <BookOutlined />,
  },
  {
    key: 'books',
    label: <Link to="/books">著作阅读</Link>,
    icon: <BookOutlined />,
  },
  {
    key: 'search',
    label: <Link to="/search">搜索</Link>,
    icon: <SearchOutlined />,
  },
]

/** 角色对应的管理入口 */
function adminMenuForRole(role: UserRole | null): MenuProps['items'] {
  const items: MenuProps['items'] = []
  if (role === '内容管理员' || role === '系统管理员') {
    items.push({
      key: 'admin-content',
      label: <Link to="/admin/content">内容管理</Link>,
      icon: <SettingOutlined />,
    })
  }
  if (role === '系统管理员') {
    items.push({
      key: 'admin-users',
      label: <Link to="/admin/users">用户管理</Link>,
      icon: <UserOutlined />,
    })
  }
  return items
}

/** 全局布局组件 */
export default function Layout({ children }: { children?: React.ReactNode }): React.ReactElement {
  const navigate = useNavigate()
  const location = useLocation()
  const { session, logout } = useSessionStore()
  const [searchValue, setSearchValue] = useState('')

  /** 搜索提交 */
  const handleSearch = (value: string): void => {
    const trimmed = value.trim()
    if (!trimmed) return
    navigate(`/search?q=${encodeURIComponent(trimmed)}`)
  }

  /** 用户下拉菜单 */
  const userMenu: MenuProps = {
    items: [
      ...adminMenuForRole(session.角色),
      {
        key: 'logout',
        label: (
          <span
            onClick={() => {
              logout()
              navigate('/')
            }}
          >
            退出登录
          </span>
        ),
        icon: <LogoutOutlined />,
      },
    ],
  }

  /** 当前选中菜单项 */
  const selectedKeys = (() => {
    const path = location.pathname
    if (path === '/' || path === '') return ['home']
    if (path.startsWith('/domains')) return ['domains']
    if (path.startsWith('/majors') || path.startsWith('/courses')) return ['majors']
    if (path.startsWith('/books')) return ['books']
    if (path.startsWith('/search')) return ['search']
    if (path.startsWith('/admin')) return []
    return []
  })()

  return (
    <AntLayout style={{ minHeight: '100vh' }}>
      {/* 页头 */}
      <Header
        style={{
          position: 'sticky',
          top: 0,
          zIndex: 100,
          display: 'flex',
          alignItems: 'center',
          background: '#fff',
          padding: '0 24px',
          height: 'var(--header-height)',
          boxShadow: '0 2px 8px rgba(0,0,0,0.06)',
        }}
      >
        {/* Logo */}
        <Link to="/" style={{ display: 'flex', alignItems: 'center', marginRight: 32 }}>
          <DatabaseOutlined style={{ fontSize: 22, color: '#1677ff' }} />
          <span
            style={{
              fontSize: 18,
              fontWeight: 700,
              marginLeft: 8,
              color: 'rgba(0,0,0,0.88)',
            }}
          >
            计算机知识查询
          </span>
        </Link>

        {/* 主导航 */}
        <Menu
          mode="horizontal"
          selectedKeys={selectedKeys}
          items={navItems}
          style={{ flex: 1, border: 'none' }}
        />

        {/* 全局搜索框（NFR-06.1 查询路径 ≤4 步，搜索直达 1 步） */}
        <Search
          placeholder="搜索知识点/课程/著作章节"
          value={searchValue}
          onChange={(e) => setSearchValue(e.target.value)}
          onSearch={handleSearch}
          enterButton={<SearchOutlined />}
          style={{ width: 260, marginRight: 16 }}
          allowClear
        />

        {/* 用户入口 */}
        {session.token ? (
          <Dropdown menu={userMenu} trigger={['click']}>
            <Space style={{ cursor: 'pointer' }}>
              <Avatar size={32} icon={<UserOutlined />} />
              <span style={{ fontSize: 14 }}>{session.账号 ?? session.用户标识}</span>
            </Space>
          </Dropdown>
        ) : (
          <Tooltip title="登录后可阅读正文与管理内容（FR-05.3）">
            <Link to="/login" style={{ display: 'flex', alignItems: 'center', color: '#1677ff' }}>
              <LoginOutlined />
              <span style={{ marginLeft: 6, fontSize: 14 }}>登录</span>
            </Link>
          </Tooltip>
        )}
      </Header>

      {/* 内容区 */}
      <Content style={{ padding: 24, flex: 1 }}>
        <Suspense fallback={<Skeleton type="page" />}>{children}</Suspense>
      </Content>

      {/* 页脚 */}
      <Footer
        style={{
          textAlign: 'center',
          height: 'var(--footer-height)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          background: '#fff',
          borderTop: '1px solid #f0f0f0',
          fontSize: 12,
          color: 'rgba(0,0,0,0.45)',
        }}
      >
        计算机知识查询软件 · 覆盖操作系统/计算机网络/数据结构/算法/数据库/编译原理/人工智能/软件工程 8 大领域
      </Footer>
    </AntLayout>
  )
}