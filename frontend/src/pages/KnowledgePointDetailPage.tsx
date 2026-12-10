/**
 * 计算机知识查询软件 — 知识点详情页
 *
 * 严格遵循 design.md 第 6.2.1 节 与 FR-01.3/FR-01.4/FR-01.5：
 * - 定义、核心概念、原理与示例展示
 * - 面包屑导航（领域→主题→子主题→知识点）
 * - 关联知识点推荐 ≥3 条
 * - 调用 GET /api/v1/knowledge-points/{knowledgePointId}
 */

import React, { useEffect, useState } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import { Card, Typography, Tag, Button, Tooltip, message } from 'antd'
import { ArrowLeftOutlined, LinkOutlined } from '@ant-design/icons'
import Skeleton from '@/components/Skeleton'
import EmptyState from '@/components/EmptyState'
import Breadcrumb from '@/components/Breadcrumb'
import { fetchKnowledgePointDetail } from '@/api/domainApi'
import { sanitizeHtml } from '@/utils/sanitize'
import type { KnowledgePointDetailDTO } from '@/types'

const { Title, Text, Paragraph } = Typography

/** 知识点详情页（FR-01.3/FR-01.4/FR-01.5） */
export default function KnowledgePointDetailPage(): React.ReactElement {
  const { knowledgePointId = '' } = useParams<{ knowledgePointId: string }>()
  const navigate = useNavigate()
  const [detail, setDetail] = useState<KnowledgePointDetailDTO | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [notFound, setNotFound] = useState(false)

  useEffect(() => {
    setLoading(true)
    setError(null)
    setNotFound(false)
    fetchKnowledgePointDetail(knowledgePointId)
      .then((data) => {
        setDetail(data)
        setLoading(false)
      })
      .catch((err: Error) => {
        if (err.message.includes('404') || err.message.includes('不存在')) {
          setNotFound(true)
        } else {
          setError(err.message)
        }
        setLoading(false)
      })
  }, [knowledgePointId])

  /** 面包屑（FR-01.4 领域→主题→子主题→知识点） */
  const breadcrumbItems = detail
    ? [
        { title: '首页', path: '/' },
        { title: '领域知识', path: '/domains' },
        ...detail.面包屑路径.map((p) => ({
          title: p.领域 || p.主题 || p.子主题 || '',
        })),
        { title: detail.知识点标题 },
      ]
    : [{ title: '首页', path: '/' }, { title: '加载中...' }]

  return (
    <div>
      <Breadcrumb items={breadcrumbItems} />

      {loading && <Skeleton type="page" />}

      {notFound && (
        <EmptyState
          description="知识点不存在"
          actionText="返回领域列表"
          onAction={() => navigate('/domains')}
        />
      )}

      {error && (
        <EmptyState
          description={`加载失败：${error}`}
          actionText="重试"
          onAction={() => navigate(0)}
        />
      )}

      {!loading && !error && !notFound && detail && (
        <Card>
          {/* 知识点标题 */}
          <Title level={2} style={{ fontSize: 22, marginBottom: 16 }}>
            {detail.知识点标题}
          </Title>

          {/* 领域映射标识（FR-02.5 课程与领域映射） */}
          <div style={{ marginBottom: 16 }}>
            <Tooltip title="所属领域">
              <Tag color="#1677ff">{detail.所属领域名称}</Tag>
            </Tooltip>
            {detail.所属课程标识 && (
              <Tooltip title="所属课程">
                <Tag color="#722ed1">关联课程</Tag>
              </Tooltip>
            )}
          </div>

          {/* 核心概念标签 */}
          {detail.核心概念标签.length > 0 && (
            <div style={{ marginBottom: 24 }}>
              <Text type="secondary" style={{ fontSize: 13 }}>
                核心概念：
              </Text>
              {detail.核心概念标签.map((tag) => (
                <Tag key={tag} color="gold">
                  {tag}
                </Tag>
              ))}
            </div>
          )}

          {/* 知识内容正文（FR-01.3 定义、核心概念、关键原理与示例） */}
          <div style={{ lineHeight: 1.8, color: 'rgba(0,0,0,0.88)' }}>
            <Paragraph>
              <Text strong>知识内容正文：</Text>
            </Paragraph>
            <div
              className="knowledge-point-content"
              dangerouslySetInnerHTML={{ __html: sanitizeHtml(detail.知识内容正文) }}
            />
          </div>

          {/* 关联知识点推荐（FR-01.5 ≥3 条跨领域知识点） */}
          {detail.关联知识点列表.length > 0 && (
            <div style={{ marginTop: 32, padding: 16, background: '#fafafa', borderRadius: 6 }}>
              <Title level={4} style={{ fontSize: 16, display: 'flex', alignItems: 'center', gap: 8 }}>
                <LinkOutlined />
                关联知识点推荐（FR-01.5 ≥3 条）
              </Title>
              <Text type="secondary" style={{ fontSize: 12, display: 'block', marginBottom: 12 }}>
                当前 {detail.关联知识点列表.length} 条关联知识点
              </Text>
              {detail.关联知识点列表.map((kp) => (
                <div key={kp.知识点标识} style={{ marginBottom: 8 }}>
                  <Link to={`/knowledge-points/${kp.知识点标识}`}>
                    <Button type="link" style={{ padding: 0 }}>
                      {kp.知识点标题}
                    </Button>
                  </Link>
                  <Text type="secondary" style={{ fontSize: 12, marginLeft: 8 }}>
                    （{kp.所属领域名称}）
                  </Text>
                </div>
              ))}
              {detail.关联知识点列表.length < 3 && (
                <Text type="secondary" style={{ fontSize: 12, color: '#faad14' }}>
                  注：关联推荐不足 3 条时按同领域知识点补充至 ≥3 条（后端逻辑）
                </Text>
              )}
            </div>
          )}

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