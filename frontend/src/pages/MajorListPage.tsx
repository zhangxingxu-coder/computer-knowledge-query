/**
 * 计算机知识查询软件 — 专业列表页
 *
 * 严格遵循 design.md 第 6.2.2 节 与 FR-02.1：
 * - 展示 ≥5 个专业可点击进入课程列表
 * - 调用 GET /api/v1/majors
 */

import React, { useEffect, useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { Card, Row, Col, Typography, Button } from 'antd'
import type { CardProps } from 'antd'
import { BookOutlined, ArrowRightOutlined } from '@ant-design/icons'
import Skeleton from '@/components/Skeleton'
import EmptyState from '@/components/EmptyState'
import Breadcrumb from '@/components/Breadcrumb'
import { fetchMajors } from '@/api/courseApi'
import type { MajorDTO } from '@/types'

const { Title, Text } = Typography

/** 专业卡片 */
function MajorCard({ major }: { major: MajorDTO }): React.ReactElement {
  const cardProps: CardProps = {
    hoverable: true,
    style: { borderRadius: 8, height: '100%' },
    children: (
      <Link to={`/majors/${major.专业标识}/courses`}>
        <BookOutlined style={{ fontSize: 28, color: '#722ed1' }} />
        <Title level={5} style={{ margin: '8px 0' }}>
          {major.专业名称}
        </Title>
        <Text type="secondary" style={{ fontSize: 12 }}>
          {major.专业描述}
        </Text>
        <div style={{ marginTop: 12, textAlign: 'right' }}>
          <ArrowRightOutlined style={{ color: '#722ed1' }} />
        </div>
      </Link>
    ),
  }
  return <Card {...cardProps} />
}

/** 专业列表页（FR-02.1 ≥5 个专业） */
export default function MajorListPage(): React.ReactElement {
  const navigate = useNavigate()
  const [majors, setMajors] = useState<MajorDTO[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    fetchMajors()
      .then((resp) => {
        setMajors(resp.list)
        setLoading(false)
      })
      .catch((err: Error) => {
        setError(err.message)
        setLoading(false)
      })
  }, [])

  return (
    <div>
      <Breadcrumb
        items={[
          { title: '首页', path: '/' },
          { title: '课程浏览' },
        ]}
      />

      <Title level={2} style={{ fontSize: 20 }}>
        专业列表
        <Text type="secondary" style={{ fontSize: 13, marginLeft: 12, fontWeight: 400 }}>
          共 {majors.length} 个专业（FR-02.1 ≥5 个）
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

      {!loading && !error && majors.length === 0 && (
        <EmptyState
          description="暂无专业数据"
          actionText="返回首页"
          onAction={() => navigate('/')}
        />
      )}

      {!loading && !error && majors.length > 0 && (
        <Row gutter={[16, 16]}>
          {majors.map((major) => (
            <Col xs={24} sm={12} md={8} lg={6} key={major.专业标识}>
              <MajorCard major={major} />
            </Col>
          ))}
        </Row>
      )}
    </div>
  )
}