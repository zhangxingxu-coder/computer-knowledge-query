/**
 * 计算机知识查询软件 — 字号调节控件测试
 * 覆盖三档选项、value 覆盖、onChange 回调、store 写入、showLabel
 * mock antd Segmented/Tooltip、@ant-design/icons、readingPreferenceStore
 */

import React from 'react'
import { render, screen, fireEvent } from '@testing-library/react'
import FontSizeControl from './FontSizeControl'
import { useReadingPreferenceStore } from '@/store/readingPreferenceStore'

jest.mock('antd', () => {
  const React = jest.requireActual('react')
  return {
    Segmented: (props: {
      options: { label: string; value: string }[]
      value: string
      onChange: (v: string) => void
    }) =>
      React.createElement(
        'div',
        { 'data-testid': 'segmented', 'data-value': props.value },
        props.options.map((o) =>
          React.createElement(
            'button',
            { key: o.value, 'data-value': o.value, onClick: () => props.onChange(o.value) },
            o.label,
          ),
        ),
      ),
    Tooltip: (props: { children: React.ReactNode }) =>
      React.createElement('div', null, props.children),
  }
})

jest.mock('@ant-design/icons', () => {
  const React = jest.requireActual('react')
  return { FontSizeOutlined: () => React.createElement('span', null, 'icon') }
})

jest.mock('@/store/readingPreferenceStore', () => ({
  useReadingPreferenceStore: jest.fn(),
}))

const mockStore = useReadingPreferenceStore as jest.MockedFunction<
  typeof useReadingPreferenceStore
>

describe('FontSizeControl', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  test('渲染小/中/大三档选项', () => {
    mockStore.mockReturnValue({
      preference: { 字号档位: 'medium', 进度缓存: {} },
      setFontSize: jest.fn(),
    } as never)
    render(<FontSizeControl />)
    expect(screen.getByText('小')).toBeInTheDocument()
    expect(screen.getByText('中')).toBeInTheDocument()
    expect(screen.getByText('大')).toBeInTheDocument()
  })

  test('value 属性覆盖 store 档位', () => {
    mockStore.mockReturnValue({
      preference: { 字号档位: 'medium', 进度缓存: {} },
      setFontSize: jest.fn(),
    } as never)
    render(<FontSizeControl value="large" />)
    expect(screen.getByTestId('segmented').getAttribute('data-value')).toBe('large')
  })

  test('无 value 时使用 store 档位', () => {
    mockStore.mockReturnValue({
      preference: { 字号档位: 'small', 进度缓存: {} },
      setFontSize: jest.fn(),
    } as never)
    render(<FontSizeControl />)
    expect(screen.getByTestId('segmented').getAttribute('data-value')).toBe('small')
  })

  test('点击选项调用 onChange 回调', () => {
    const onChange = jest.fn()
    mockStore.mockReturnValue({
      preference: { 字号档位: 'medium', 进度缓存: {} },
      setFontSize: jest.fn(),
    } as never)
    render(<FontSizeControl onChange={onChange} />)
    fireEvent.click(screen.getByText('大'))
    expect(onChange).toHaveBeenCalledWith('large')
  })

  test('无 onChange 时写入 store', () => {
    const setFontSize = jest.fn()
    mockStore.mockReturnValue({
      preference: { 字号档位: 'medium', 进度缓存: {} },
      setFontSize,
    } as never)
    render(<FontSizeControl />)
    fireEvent.click(screen.getByText('小'))
    expect(setFontSize).toHaveBeenCalledWith('small')
  })

  test('showLabel=false 时不显示图标', () => {
    mockStore.mockReturnValue({
      preference: { 字号档位: 'medium', 进度缓存: {} },
      setFontSize: jest.fn(),
    } as never)
    render(<FontSizeControl showLabel={false} />)
    expect(screen.queryByText('icon')).toBeNull()
  })

  test('默认 showLabel 显示图标', () => {
    mockStore.mockReturnValue({
      preference: { 字号档位: 'medium', 进度缓存: {} },
      setFontSize: jest.fn(),
    } as never)
    render(<FontSizeControl />)
    expect(screen.getByText('icon')).toBeInTheDocument()
  })
})