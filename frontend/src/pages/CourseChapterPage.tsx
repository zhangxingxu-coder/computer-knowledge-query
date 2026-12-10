/**
 * 计算机知识查询软件 — 课程章节页
 *
 * 严格遵循 design.md 第 6.2.2 节 与 FR-02.2/FR-02.3/FR-02.4/FR-02.5：
 * - 每专业 ≥6 门课程展示（FR-02.2）
 * - 课程章节树结构及各章节内容展示（FR-02.3）
 * - 课程内检索入口（FR-02.4）
 * - 知识点领域映射标识展示（FR-02.5）
 * - 调用 GET /api/v1/majors/{majorId}/courses
 * - 调用 GET /api/v1/courses/{courseId}
 * - 调用 GET /api/v1/courses/{courseId}/search
 */

import React, { useEffect, useState, useCallback } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import { Card, Typography, Tree, Input, Button, Tabs, Tooltip, message, Space, Tag } from 'antd'
import type { DataNode } from 'antd/es/tree'
import { BookOutlined, SearchOutlined, ArrowLeftOutlined } from '@ant-design/icons'
import Skeleton from '@/components/Skeleton'
import EmptyState from '@/components/EmptyState'
import Breadcrumb from '@/components/Breadcrumb'
import HighlightText from '@/components/HighlightText'
import { fetchCourseChapters, searchInCourse } from '@/api/courseApi'
import { sanitizeHtml } from '@/utils/sanitize'
import type { CourseChapterNode, CourseSearchResultDTO } from '@/types'

const { Title, Text, Paragraph } = Typography
const { Search } = Input

const { TabPane } = Tabs

/** 将 CourseChapterNode 递归转换为 DataNode */
function toDataNodes(nodes: CourseChapterNode[]): DataNode[] {
  return nodes.map((node) => ({
    key: node.章节标识,
    title: node.章节标题,
    children: node.子章节 && node.子章节.length > 0 ? toDataNodes(node.子章节) : undefined,
  }))
}

/** 课程章节页（FR-02.3） */
export default function CourseChapterPage(): React.ReactElement {
  const { courseId = '' } = useParams<{ courseId: string }>()
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  // 路由可能携带 majorId 用于返回
  const majorId = searchParams.get('majorId') ?? ''

  const [chapters, setChapters] = useState<CourseChapterNode[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [notFound, setNotFound] = useState(false)

  // 课程内检索（FR-02.4）
  const [searchKeyword, setSearchKeyword] = useState('')
  const [searchResults, setSearchResults] = useState<CourseSearchResultDTO[]>([])
  const [searchLoading, setSearchLoading] = useState(false)

  const loadData = useCallback(() => {
    setLoading(true)
    setError(null)
    setNotFound(false)
    fetchCourseChapters(courseId)
      .then((data) => {
        setChapters(data)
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
  }, [courseId])

  useEffect(() => {
    loadData()
  }, [loadData])

  /** 课程内检索（FR-02.4） */
  const handleSearch = (): void => {
    const trimmed = searchKeyword.trim()
    if (!trimmed) return
    setSearchLoading(true)
    searchInCourse(courseId, trimmed, 1, 20)
      .then((resp) => {
        setSearchResults(resp.list)
        setSearchLoading(false)
        if (resp.list.length === 0) {
          message.info('未检索到匹配内容')
        }
      })
      .catch((err: Error) => {
        setSearchLoading(false)
        message.error(`检索失败：${err.message}`)
      })
  }

  /** 递归渲染章节内容 */
  const renderChapterContent = (nodes: CourseChapterNode[], depth = 0): React.ReactNode => {
    return nodes.map((node) => (
      <div key={node.章节标识} style={{ marginLeft: depth * 24, marginBottom: 16 }}>
        <Title level={4} style={{ fontSize: 15 + depth, margin: '8px 0' }}>
          {node.章节标题}
        </Title>
        {node.章节内容 && (
          <div
            style={{
              padding: 12,
              background: '#fafafa',
              borderRadius: 4,
              lineHeight: 1.8,
              color: 'rgba(0,0,0,0.88)',
            }}
            dangerouslySetInnerHTML={{ __html: sanitizeHtml(node.章节内容) }}
          />
        )}
        {/* 知识点领域映射标识（FR-02.5） */}
        {node.知识点 && node.知识点.length > 0 && (
          <div style={{ marginTop: 8 }}>
            <Text type="secondary" style={{ fontSize: 12 }}>
              关联知识点（领域映射）：
            </Text>
            <Space wrap size={4}>
              {node.知识点.map((kp) => (
                <Tooltip key={kp.知识点标识} title={`领域：${kp.所属领域名称}`}>
                  <Link to={`/knowledge-points/${kp.知识点标识}`}>
                    <Tag color="gold" style={{ fontSize: 12 }}>
                      {kp.知识点标题}
                    </Tag>
                  </Link>
                </Tooltip>
              ))}
            </Space>
          </div>
        )}
        {node.子章节 && node.子章节.length > 0 && (
          <div>{renderChapterContent(node.子章节, depth + 1)}</div>
        )}
      </div>
    ))
  }

  const breadcrumbItems = [
    { title: '首页', path: '/' },
    { title: '课程浏览', path: '/majors' },
    { title: '课程章节' },
  ]

  return (
    <div>
      <Breadcrumb items={breadcrumbItems} />

      {loading && <Skeleton type="page" />}

      {notFound && (
        <EmptyState
          description="课程不存在（FR-02.6）"
          actionText="返回专业列表"
          onAction={() => navigate('/majors')}
        />
      )}

      {error && (
        <EmptyState
          description={`加载失败：${error}`}
          actionText="重试"
          onAction={loadData}
        />
      )}

      {!loading && !error && !notFound && chapters.length > 0 && (
        <Card>
          <Tabs defaultActiveKey="content">
            <TabPane tab="章节内容" key="content">
              {/* 课程内检索入口（FR-02.4） */}
              <div style={{ marginBottom: 24, display: 'flex', gap: 8, alignItems: 'center' }}>
                <Search
                  placeholder="课程内检索章节与知识点"
                  value={searchKeyword}
                  onChange={(e) => setSearchKeyword(e.target.value)}
                  onKeyDown={(e) => e.key === 'Enter' && handleSearch()}
                  style={{ width: 320 }}
                  allowClear
                />
                <Button
                  type="primary"
                  icon={<SearchOutlined />}
                  loading={searchLoading}
                  onClick={handleSearch}
                >
                  检索
                </Button>
              </div>

              {/* 检索结果 */}
              {searchResults.length > 0 && (
                <div style={{ marginBottom: 24, padding: 16, background: '#fffbe6', borderRadius: 6 }}>
                  <Title level={5} style={{ fontSize: 14, margin: '0 0 12px' }}>
                    课程内检索结果（FR-02.4）— {searchResults.length} 条
                  </Title>
                  {searchResults.map((r, i) => (
                    <div key={i} style={{ marginBottom: 12, padding: '8px 0', borderBottom: '1px solid #f0f0f0' }}>
                      <Text strong>{r.标题}</Text>
                      <div style={{ marginTop: 4 }}>
                        <HighlightText text={r.高亮片段} keywords={searchKeyword} />
                      </div>
                      <Text type="secondary" style={{ fontSize: 12 }}>
                        相关度：{r.相关度评分.toFixed(3)}
                      </Text>
                    </div>
                  ))}
                </div>
              )}

              {/* 章节树结构及各章节内容（FR-02.3） */}
              <Title level={3} style={{ fontSize: 18, marginBottom: 16 }}>
                课程章节结构
              </Title>
              {renderChapterContent(chapters)}
            </TabPane>
            <TabPane tab="目录树" key="toc">
              <Tree treeData={toDataNodes(chapters)} defaultExpandAll />
            </TabPane>
          </Tabs>

          <div style={{ marginTop: 24 }}>
            <Link to="/majors">
              <Button icon={<ArrowLeftOutlined />}>返回专业列表</Button>
            </Link>
          </div>
        </Card>
      )}
    </div>
  )
}