/**
 * 计算机知识查询软件 — 首页
 *
 * 严格遵循 design.md 第 3.1 节 与 NFR-06.1：
 * - 首页到知识点 ≤4 步（首页→领域→主题→知识点 共 3 步）
 * - 搜索直达知识点 1 步
 * - 空状态引导（NFR-06.3）
 */

import React, { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Card, Row, Col, Button, Typography, Space, Tooltip, Tag } from 'antd'
import type { CardProps } from 'antd'
import {
  DatabaseOutlined,
  BookOutlined,
  SearchOutlined,
  ArrowRightOutlined,
} from '@ant-design/icons'
import Skeleton from '@/components/Skeleton'
import EmptyState from '@/components/EmptyState'
import SearchBox from '@/components/SearchBox'
import { fetchDomains } from '@/api/domainApi'
import type { DomainDTO } from '@/types'

const { Title, Paragraph, Text } = Typography


/** 领域卡片 */
function DomainCard({ domain }: { domain: DomainDTO }): React.ReactElement {
  const cardProps: CardProps = {
    hoverable: true,
    style: { borderRadius: 8, height: '100%' },
    children: (
      <Link to={`/domains/${domain.领域标识}`}>
        <Space direction="vertical" size={8} style={{ width: '100%' }}>
          <DatabaseOutlined style={{ fontSize: 28, color: '#1677ff' }} />
          <Title level={5} style={{ margin: 0 }}>
            {domain.领域名称}
          </Title>
          <Text type="secondary" style={{ fontSize: 12, display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical', overflow: 'hidden' }}>
            {domain.领域描述}
          </Text>
          <ArrowRightOutlined style={{ color: '#1677ff', alignSelf: 'flex-end' }} />
        </Space>
      </Link>
    ),
  }
  return <Card {...cardProps} />
}

/** 首页 */
export default function HomePage(): React.ReactElement {
  const navigate = useNavigate()
  const [domains, setDomains] = useState<DomainDTO[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    fetchDomains()
      .then((resp) => {
        setDomains(resp.list)
        setLoading(false)
      })
      .catch((err: Error) => {
        setError(err.message)
        setLoading(false)
      })
  }, [])

  return (
    <div style={{ maxWidth: 1200, margin: '0 auto' }}>
      {/* 顶部搜索区（NFR-06.1 搜索直达 1 步） */}
      <div
        style={{
          textAlign: 'center',
          padding: '48px 24px',
          background: '#fff',
          borderRadius: 12,
          marginBottom: 32,
        }}
      >
        <Title level={1} style={{ fontSize: 28 }}>
          计算机知识查询软件
        </Title>
        <Paragraph type="secondary" style={{ fontSize: 16 }}>
          覆盖操作系统、计算机网络、数据结构、算法、数据库、编译原理、人工智能、软件工程 8 大领域
        </Paragraph>
        <div style={{ maxWidth: 640, margin: '24px auto 0' }}>
          <SearchBox autoFocus />
        </div>
        <Space size="large" style={{ marginTop: 24 }}>
          <Link to="/domains">
            <Button icon={<DatabaseOutlined />}>浏览领域知识</Button>
          </Link>
          <Link to="/majors">
            <Button icon={<BookOutlined />}>浏览课程</Button>
          </Link>
          <Link to="/books">
            <Button icon={<BookOutlined />}>阅读著作</Button>
          </Link>
        </Space>
      </div>

      {/* 领域卡片列表（FR-01.1 ≥8 个领域） */}
      <Title level={2} style={{ fontSize: 20 }}>
        知识领域
        <Text type="secondary" style={{ fontSize: 13, marginLeft: 12, fontWeight: 400 }}>
          共 {domains.length} 个领域
        </Text>
      </Title>

      {loading && <Skeleton type="page" />}

      {error && <EmptyState description={`加载失败：${error}`} actionText="重试" onAction={() => navigate(0)} />}

      {!loading && !error && domains.length === 0 && (
        <EmptyState
          description="暂无领域数据"
          actionText="返回首页"
          onAction={() => navigate('/')}
        />
      )}

      {!loading && !error && domains.length > 0 && (
        <Row gutter={[16, 16]}>
          {domains.map((domain) => (
            <Col xs={24} sm={12} md={8} lg={6} key={domain.领域标识}>
              <DomainCard domain={domain} />
            </Col>
          ))}
        </Row>
      )}

      {/* 快速入口 */}
      <div style={{ marginTop: 48, padding: 24, background: '#fff', borderRadius: 12 }}>
        <Title level={3} style={{ fontSize: 16 }}>
          快速查询路径（NFR-06.1 ≤4 步）
        </Title>
        <Paragraph type="secondary">
          首页 → 领域（1）→ 主题（2）→ 知识点（3），共 3 步；搜索直达知识点 1 步
        </Paragraph>
        <Space wrap>
          <Tooltip title="首页 → 领域 → 主题 → 知识点">
            <Tag color="#1677ff">路径 1：领域浏览（3 步）</Tag>
          </Tooltip>
          <Tooltip title="首页搜索框 → 直接进入知识点">
            <Tag color="#52c41a">路径 2：搜索直达（1 步）</Tag>
          </Tooltip>
          <Tooltip title="首页 → 专业 → 课程 → 章节">
            <Tag color="#722ed1">路径 3：课程浏览（3 步）</Tag>
          </Tooltip>
        </Space>
      </div>
    </div>
  )
}