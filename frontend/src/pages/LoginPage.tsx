/**
 * 计算机知识查询软件 — 登录页
 *
 * 严格遵循 design.md 第 6.2.5 节 与 FR-05.1/FR-05.3/FR-05.4：
 * - 账号密码输入
 * - 错误提示"账号或密码错误"不区分账号/密码错误（FR-05.4）
 * - 登录成功进入系统
 * - 未登录访问阅读正文跳转登录页（FR-05.3）
 * - 调用 POST /api/v1/auth/login
 */

import React, { useState, useEffect } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { Card, Typography, Form, Input, Button, Checkbox, message, Alert, Space } from 'antd'
import type { FormProps } from 'antd'
import { UserOutlined, LockOutlined, LoginOutlined } from '@ant-design/icons'
import { login } from '@/api/authApi'
import { useSessionStore } from '@/store/sessionStore'

const { Title, Text } = Typography

/** 登录表单 */
interface LoginForm {
  账号: string
  密码: string
}

/** 登录页（FR-05.1/FR-05.3/FR-05.4） */
export default function LoginPage(): React.ReactElement {
  const navigate = useNavigate()

  const [searchParams] = useSearchParams()
  const { setSession } = useSessionStore()
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  // 登录后跳转回原页面
  const redirect = searchParams.get('redirect') ?? '/'

  // 如果已登录，直接跳转
  useEffect(() => {
    const token = localStorage.getItem('ckq_token')
    if (token) {
      navigate(redirect, { replace: true })
    }
  }, [navigate, redirect])

  const onFinish: FormProps<LoginForm>['onFinish'] = (values) => {
    setLoading(true)
    setError(null)
    login(values.账号, values.密码)
      .then((resp) => {
        // 持久化会话状态（FR-05.1）
        setSession({
          token: resp.token,
          用户标识: resp.用户标识,
          角色: resp.角色,
          账号: values.账号,
        })
        setLoading(false)
        message.success('登录成功')
        navigate(redirect, { replace: true })
      })
      .catch((err: Error) => {
        // FR-05.4：统一返回"账号或密码错误"，不区分账号/密码错误
        // 后端 401 统一返回此提示
        setError('账号或密码错误')
        setLoading(false)
      })
  }

  return (
    <div
      style={{
        maxWidth: 400,
        margin: '48px auto',
        padding: 24,
      }}
    >
      <Card
        title={
          <div style={{ textAlign: 'center' }}>
            <LoginOutlined style={{ fontSize: 32, color: '#1677ff' }} />
            <Title level={3} style={{ marginTop: 16 }}>
              登录
            </Title>
            <Text type="secondary" style={{ fontSize: 13 }}>
              登录后可阅读正文与管理内容（FR-05.3）
            </Text>
          </div>
        }
      >
        {error && (
          <Alert
            message={error}
            type="error"
            showIcon
            style={{ marginBottom: 16 }}
            description="不区分账号/密码错误（FR-05.4）"
          />
        )}

        <Form<LoginForm>
          layout="vertical"
          onFinish={onFinish}
          initialValues={{ 账号: '', 密码: '' }}
        >
          <Form.Item
            name="账号"
            label="账号"
            rules={[{ required: true, message: '请输入账号' }]}
          >
            <Input prefix={<UserOutlined />} placeholder="输入账号" autoComplete="username" />
          </Form.Item>

          <Form.Item
            name="密码"
            label="密码"
            rules={[{ required: true, message: '请输入密码' }]}
          >
            <Input.Password prefix={<LockOutlined />} placeholder="输入密码" autoComplete="current-password" />
          </Form.Item>

          <Form.Item>
            <Space direction="vertical" size="middle" style={{ width: '100%' }}>
              <Button type="primary" htmlType="submit" loading={loading} block icon={<LoginOutlined />}>
                登录
              </Button>
              <Space style={{ justifyContent: 'space-between', width: '100%' }}>
                <Checkbox>记住我</Checkbox>
                <Text type="secondary" style={{ fontSize: 12 }}>
                  登录失败 5 次锁定 15 分钟（NFR-03.5）
                </Text>
              </Space>
            </Space>
          </Form.Item>
        </Form>

        <div style={{ textAlign: 'center', marginTop: 16 }}>
          <Text type="secondary" style={{ fontSize: 12 }}>
            未登录可浏览公开目录，阅读正文需登录（FR-05.3）
          </Text>
        </div>
      </Card>
    </div>
  )
}