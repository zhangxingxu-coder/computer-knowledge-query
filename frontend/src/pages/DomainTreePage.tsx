/**
 * 计算机知识查询软件 — 领域知识树页
 *
 * 严格遵循 design.md 第 6.2.1 节 与 FR-01.2：
 * - 层级结构展示领域→主题→子主题→知识点
 * - 可展开折叠
 * - 调用 GET /api/v1/domains/{domainId}/topics
 * - 调用 GET /api/v1/domains/{domainId} 领域详情
 */

import React, { useEffect, useState, useCallback } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import { Card, Typography, Tree, Button } from 'antd'
import type { DataNode } from 'antd/es/tree'
import { DatabaseOutlined, ArrowLeftOutlined } from '@ant-design/icons'
import Skeleton from '@/components/Skeleton'
import EmptyState from '@/components/EmptyState'
import Breadcrumb from '@/components/Breadcrumb'
import { fetchDomainDetail, fetchDomainTopics } from '@/api/domainApi'
import type { DomainDTO, KnowledgeTopicNode } from '@/types'

const { Title, Text } = Typography

/** 将 KnowledgeTopicNode 递归转换为 Ant Design DataNode */
function toDataNodes(nodes: KnowledgeTopicNode[]): DataNode[] {
  return nodes.map((node) => ({
    key: node.主题标识,
    title: node.主题名称,
    children: [
      ...toDataNodes(node.子主题),
      // 知识点作为叶子节点
      ...node.知识点.map((kp) => ({
        key: `kp-${kp.知识点标识}`,
        title: kp.知识点标题,
        isLeaf: true,
      })),
    ],
  }))
}

/** 领域知识树页（FR-01.2） */
export default function DomainTreePage(): React.ReactElement {
  const { domainId = '' } = useParams<{ domainId: string }>()
  const navigate = useNavigate()
  const [domain, setDomain] = useState<DomainDTO | null>(null)
  const [treeData, setTreeData] = useState<DataNode[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [notFound, setNotFound] = useState(false)

  const loadData = useCallback(() => {
    setLoading(true)
    setError(null)
    setNotFound(false)
    Promise.all([fetchDomainDetail(domainId), fetchDomainTopics(domainId)])
      .then(([detail, topics]) => {
        setDomain(detail)
        setTreeData(toDataNodes(topics))
        setLoading(false)
      })
      .catch((err: Error) => {
        // 404 处理（FR-01.6 领域不存在）
        if (err.message.includes('404') || err.message.includes('不存在')) {
          setNotFound(true)
        } else {
          setError(err.message)
        }
        setLoading(false)
      })
  }, [domainId])

  useEffect(() => {
    loadData()
  }, [loadData])

  /** 树节点选择 */
  const handleSelect = (keys: string[]): void => {
    if (keys.length === 0) return
    const key = keys[0]
    if (key === undefined) return
    if (key.startsWith('kp-')) {
      const kpId = key.slice(3)
      navigate(`/knowledge-points/${kpId}`)
    }
  }

  // 面包屑
  const breadcrumbItems = domain
    ? [
        { title: '首页', path: '/' },
        { title: '领域知识', path: '/domains' },
        { title: domain.领域名称 },
      ]
    : [
        { title: '首页', path: '/' },
        { title: '领域知识', path: '/domains' },
        { title: '加载中...' },
      ]

  return (
    <div>
      <Breadcrumb items={breadcrumbItems} />

      {loading && <Skeleton type="page" />}

      {notFound && (
        <EmptyState
          description="领域不存在（FR-01.6）"
          actionText="返回领域列表"
          onAction={() => navigate('/domains')}
        />
      )}

      {error && (
        <EmptyState
          description={`加载失败：${error}`}
          actionText="重试"
          onAction={loadData}
        />
      )}

      {!loading && !error && !notFound && domain && (
        <Card>
          <Title level={3} style={{ fontSize: 20, display: 'flex', alignItems: 'center', gap: 8 }}>
            <DatabaseOutlined style={{ color: '#1677ff' }} />
            {domain.领域名称}
          </Title>
          <Text type="secondary">{domain.领域描述}</Text>

          <div style={{ marginTop: 24 }}>
            <Title level={4} style={{ fontSize: 16 }}>
              知识主题树（FR-01.2 层级结构）
            </Title>
            {treeData.length > 0 ? (
              <Tree
                treeData={treeData}
                onSelect={handleSelect}
                defaultExpandAll
                style={{ background: '#fafafa', padding: 16, borderRadius: 6 }}
              />
            ) : (
              <EmptyState
                description="该领域暂无知识主题"
                actionText="返回领域列表"
                onAction={() => navigate('/domains')}
              />
            )}
          </div>

          <div style={{ marginTop: 24 }}>
            <Link to="/domains">
              <Button icon={<ArrowLeftOutlined />}>返回领域列表</Button>
            </Link>
          </div>
        </Card>
      )}
    </div>
  )
}