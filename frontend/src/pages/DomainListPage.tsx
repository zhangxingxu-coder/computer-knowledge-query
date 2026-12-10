/**
 * 计算机知识查询软件 — 领域列表页
 *
 * 严格遵循 design.md 第 6.2.1 节 与 FR-01.1：
 * - 展示 ≥8 个领域可点击进入
 * - 调用 GET /api/v1/domains
 */

import React, { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Card, Row, Col, Typography, Button, Tooltip, Space } from 'antd'
import type { CardProps } from 'antd'
import { DatabaseOutlined, ArrowRightOutlined } from '@ant-design/icons'
import Skeleton from '@/components/Skeleton'
import EmptyState from '@/components/EmptyState'
import { fetchDomains } from '@/api/domainApi'
import type { DomainDTO } from '@/types'

const { Title, Text } = Typography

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
          <Text type="secondary" style={{ fontSize: 12 }}>
            {domain.领域描述}
          </Text>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <TagStatus status={domain.上架状态} />
            <ArrowRightOutlined style={{ color: '#1677ff' }} />
          </div>
        </Space>
      </Link>
    ),
  }
  return <Card {...cardProps} />
}

/** 上架状态标签 */
function TagStatus({ status }: { status: DomainDTO['上架状态'] }): React.ReactElement {
  if (status === '上架') {
    return <Tooltip title="该领域对普通用户可见"><span style={{ color: '#52c41a', fontSize: 12 }}>● 上架</span></Tooltip>
  }
  return <Tooltip title="该领域对普通用户不可见"><span style={{ color: '#ff4d4f', fontSize: 12 }}>● 下架</span></Tooltip>
}


/** 领域列表页（FR-01.1） */
export default function DomainListPage(): React.ReactElement {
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
    <div>
      <Title level={2} style={{ fontSize: 20 }}>
        知识领域
        <Text type="secondary" style={{ fontSize: 13, marginLeft: 12, fontWeight: 400 }}>
          共 {domains.length} 个领域（FR-01.1 ≥8 个）
        </Text>
      </Title>

      {loading && <Skeleton type="page" />}

      {error && (
        <EmptyState
          description={`加载失败：${error}`}
          actionText="重试"
          onAction={() => navigate(0)}
        />
      )}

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
    </div>
  )
}