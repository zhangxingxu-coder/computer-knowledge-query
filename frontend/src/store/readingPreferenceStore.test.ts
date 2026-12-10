/**
 * 计算机知识查询软件 — 阅读偏好 Store 测试
 * 覆盖字号档位设置、进度记录/读取、恢复、默认与异常回退
 */

import { useReadingPreferenceStore } from './readingPreferenceStore'

describe('readingPreferenceStore', () => {
  beforeEach(() => {
    localStorage.clear()
    useReadingPreferenceStore.setState({
      preference: { 字号档位: 'medium', 进度缓存: {} },
    })
  })

  test('初始字号档位为 medium，进度缓存为空', () => {
    expect(useReadingPreferenceStore.getState().preference.字号档位).toBe('medium')
    expect(useReadingPreferenceStore.getState().preference.进度缓存).toEqual({})
  })

  test('setFontSize 更新字号档位并持久化', () => {
    useReadingPreferenceStore.getState().setFontSize('large')
    expect(useReadingPreferenceStore.getState().preference.字号档位).toBe('large')
    const raw = localStorage.getItem('ckq_reading_preference')
    expect(raw).toContain('"字号档位":"large"')
  })

  test('setProgress 记录著作阅读进度', () => {
    useReadingPreferenceStore.getState().setProgress('B-001', 'CH-001')
    expect(useReadingPreferenceStore.getState().preference.进度缓存['B-001']).toBe('CH-001')
  })

  test('getProgress 返回已记录进度', () => {
    useReadingPreferenceStore.getState().setProgress('B-001', 'CH-001')
    expect(useReadingPreferenceStore.getState().getProgress('B-001')).toBe('CH-001')
  })

  test('getProgress 对未记录著作返回 undefined', () => {
    expect(useReadingPreferenceStore.getState().getProgress('unknown')).toBeUndefined()
  })

  test('setProgress 累加多著作进度', () => {
    useReadingPreferenceStore.getState().setProgress('B-001', 'CH-001')
    useReadingPreferenceStore.getState().setProgress('B-002', 'CH-002')
    const cache = useReadingPreferenceStore.getState().preference.进度缓存
    expect(cache['B-001']).toBe('CH-001')
    expect(cache['B-002']).toBe('CH-002')
  })

  test('restore 从 localStorage 恢复偏好', () => {
    localStorage.setItem(
      'ckq_reading_preference',
      JSON.stringify({ 字号档位: 'large', 进度缓存: { 'B-001': 'CH-009' } }),
    )
    useReadingPreferenceStore.getState().restore()
    expect(useReadingPreferenceStore.getState().preference.字号档位).toBe('large')
    expect(useReadingPreferenceStore.getState().preference.进度缓存['B-001']).toBe('CH-009')
  })

  test('loadPreference 缺进度缓存时默认为空对象', () => {
    localStorage.setItem('ckq_reading_preference', JSON.stringify({ 字号档位: 'small' }))
    useReadingPreferenceStore.getState().restore()
    expect(useReadingPreferenceStore.getState().preference.进度缓存).toEqual({})
    expect(useReadingPreferenceStore.getState().preference.字号档位).toBe('small')
  })

  test('loadPreference 无效 JSON 回退默认值', () => {
    localStorage.setItem('ckq_reading_preference', 'not-json')
    useReadingPreferenceStore.getState().restore()
    expect(useReadingPreferenceStore.getState().preference.字号档位).toBe('medium')
    expect(useReadingPreferenceStore.getState().preference.进度缓存).toEqual({})
  })
})