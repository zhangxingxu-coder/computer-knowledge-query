/**
 * 计算机知识查询软件 — 高级检索页
 *
 * 严格遵循 design.md 第 6.2.4 节 与 FR-04.4：
 * - 按领域/课程/著作/类型组合条件检索
 * - 调用 GET /api/v1/search/advanced
 */

import React, { useEffect, useState } from 'react'

import { Card, Typography, Form, Input, Select, Button, Space, Tag, Pagination, message } from 'antd'
import type { FormProps } from 'antd'
import { SearchOutlined } from '@ant-design/icons'
import Skeleton from '@/components/Skeleton'
import EmptyState from '@/components/EmptyState'
import Breadcrumb from '@/components/Breadcrumb'
import HighlightText from '@/components/HighlightText'
import { advancedSearch } from '@/api/searchApi'
import { fetchDomains } from '@/api/domainApi'
import type { SearchResultItem, SearchContentType, DomainDTO } from '@/types'

const { Title, Text } = Typography
const { Option } = Select

/** 高级检索表单 */
interface AdvancedSearchForm {
  q?: string
  domainId?: string
  courseId?: string
  bookId?: string
  type?: SearchContentType
}

/** 内容类型标签映射 */
const TYPE_LABELS: Record<SearchContentType, string> = {
  knowledge_point: '知识点',
  course: '课程',
  book_chapter: '著作章节',
}
const TYPE_COLORS: Record<SearchContentType, string> = {
  knowledge_point: 'blue',
  course: 'green',
  book_chapter: 'purple',
}

/** 高级检索页（FR-04.4） */
export default function AdvancedSearchPage(): React.ReactElement {
  const navigate = useNavigate()
  const [form] = Form.useForm<AdvancedSearchForm>()

  const [domains, setDomains] = useState<DomainDTO[]>([])
  const [results, setResults] = useState<SearchResultItem[]>([])
  const [total, setTotal] = useState(0)
  const [loading, setLoading] = useState(false)
  const [searched, setSearched] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [keyword, setKeyword] = useState('')
  const [page, setPage] = useState(1)
  const pageSize = 10

  // 加载领域选项
  useEffect(() => {
    fetchDomains()
      .then((resp) => setDomains(resp.list))
      .catch(() => {
        /* 忽略 */
      })
  }, [])

  /** 执行高级检索 */
  const doSearch = (values: AdvancedSearchForm, p: number = 1): void => {
    setLoading(true)
    setError(null)
    setSearched(true)
    setKeyword(values.q ?? '')
    advancedSearch({
      q: values.q,
      domainId: values.domainId,
      courseId: values.courseId,
      bookId: values.bookId,
      type: values.type,
      page: p,
      pageSize,
    })
      .then((resp) => {
        setResults(resp.list)
        setTotal(resp.total)
        setLoading(false)
      })
      .catch((err: Error) => {
        setError(err.message)
        setLoading(false)
        message.error(`检索失败：${err.message}`)
      })
  }

  const onFinish: FormProps<AdvancedSearchForm>['onFinish'] = (values) => {
    setPage(1)
    doSearch(values, 1)
  }

  const onReset = (): void => {
    form.resetFields()
    setResults([])
    setTotal(0)
    setSearched(false)
  }

  const breadcrumbItems = [
    { title: '首页', path: '/' },
    { title: '搜索', path: '/search' },
    { title: '高级检索' },
  ]

  return (
    <div>
      <Breadcrumb items={breadcrumbItems} />

      <Title level={2} style={{ fontSize: 20 }}>
        高级检索（FR-04.4 组合条件检索）
      </Title>

      <Card>
        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Form.Item name="q" label="关键词">
            <Input placeholder="输入关键词（可选）" allowClear />
          </Form.Item>

          <Form.Item name="domainId" label="领域筛选">
            <Select placeholder="全部领域" allowClear>
              {domains.map((d) => (
                <Option key={d.领域标识} value={d.领域标识}>
                  {d.领域名称}
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item name="courseId" label="课程筛选">
            <Input placeholder="输入课程标识（可选）" allowClear />
          </Form.Item>

          <Form.Item name="bookId" label="著作筛选">
            <Input placeholder="输入著作标识（可选）" allowClear />
          </Form.Item>

          <Form.Item name="type" label="内容类型筛选">
            <Select placeholder="全部类型" allowClear>
              <Option value="knowledge_point">知识点</Option>
              <Option value="course">课程</Option>
              <Option value="book_chapter">著作章节</Option>
            </Select>
          </Form.Item>

          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit" icon={<SearchOutlined />}>
                检索
              </Button>
              <Button htmlType="button" onClick={onReset}>
                重置
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Card>

      {/* 检索结果 */}
      <div style={{ marginTop: 24 }}>
        {loading && <Skeleton type="page" />}

        {error && (
          <EmptyState
            description={`检索失败：${error}`}
            actionText="重试"
            onAction={() => {
              const values = form.getFieldsValue()
              doSearch(values, page)
            }}
          />
        )}

        {!loading && !error && !searched && (
          <EmptyState description="填写组合条件后点击检索（FR-04.4）" />
        )}

        {!loading && !error && searched && results.length === 0 && (
          <EmptyState
            description={
              <div>
                <Title level={5} style={{ color: '#faad14' }}>
                  未找到相关内容（FR-04.6）
                </Title>
                <Text type="secondary" style={{ fontSize: 13 }}>
                  当前组合条件未匹配到任何内容，请调整条件后重试
                </Text>
              </div>
            }
            actionText="重置条件"
            onAction={onReset}
          />
        )}

        {!loading && !error && searched && results.length > 0 && (
          <div>
            <div style={{ marginBottom: 16 }}>
              <Text type="secondary">找到 {total} 条结果（FR-04.4 组合条件检索）</Text>
            </div>

            {results.map((item) => (
              <Card key={item.标识} hoverable style={{ marginBottom: 12 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <Title level={5} style={{ margin: 0 }}>
                    <HighlightText text={item.标题} keywords={keyword} />
                  </Title>
                  <Tag color={TYPE_COLORS[item.内容类型]}>{TYPE_LABELS[item.内容类型]}</Tag>
                </div>
                <div style={{ marginTop: 8, color: 'rgba(0,0,0,0.65)', fontSize: 13 }}>
                  <HighlightText text={item.摘要} keywords={keyword} />
                </div>
                {item.高亮片段 && (
                  <div style={{ marginTop: 8, padding: 8, background: '#fffbe6', borderRadius: 4, fontSize: 12 }}>
                    <HighlightText text={item.高亮片段} keywords={keyword} />
                  </div>
                )}
                <div style={{ marginTop: 8, display: 'flex', justifyContent: 'space-between', fontSize: 12, color: 'rgba(0,0,0,0.45)' }}>
                  <span>领域标识：{item.领域标识}</span>
                  <span>相关度：{item.相关度评分.toFixed(3)}</span>
                </div>
              </Card>
            ))}

            {total > pageSize && (
              <div style={{ marginTop: 16, textAlign: 'right' }}>
                <Pagination
                  current={page}
                  pageSize={pageSize}
                  total={total}
                  onChange={(p) => {
                    setPage(p)
                    const values = form.getFieldsValue()
                    doSearch(values, p)
                  }}
                />
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  )
}