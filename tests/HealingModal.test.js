import { describe, it, expect, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import HealingModal from '../src/components/HealingModal.vue'

// 真实组件测试：挂载到 DOM，断言渲染结果与用户交互，而不是读源码字符串。
describe('HealingModal 治愈系弹窗', () => {
  it('modelValue 为 false 时不渲染', () => {
    const wrapper = mount(HealingModal, { props: { modelValue: false } })
    expect(wrapper.find('.healing-card').exists()).toBe(false)
  })

  it('modelValue 为 true 时渲染标题、正文和默认按钮', () => {
    const wrapper = mount(HealingModal, {
      props: {
        modelValue: true,
        title: '打卡成功',
        message: '今天也很棒',
        icon: '🌱'
      }
    })
    expect(wrapper.find('.healing-card').exists()).toBe(true)
    expect(wrapper.find('.healing-title').text()).toBe('打卡成功')
    expect(wrapper.find('.healing-message').text()).toBe('今天也很棒')
    expect(wrapper.find('.healing-deco').text()).toBe('🌱')
    expect(wrapper.find('.healing-btn').text()).toBe('好，继续')
  })

  it('点击按钮会关闭弹窗并派发事件', async () => {
    const wrapper = mount(HealingModal, {
      props: { modelValue: true, title: '提示', message: '内容' }
    })
    await wrapper.find('.healing-btn').trigger('click')
    expect(wrapper.emitted('update:modelValue')).toEqual([[false]])
    expect(wrapper.emitted('close')).toHaveLength(1)
  })

  it('点击遮罩空白处也会关闭', async () => {
    const wrapper = mount(HealingModal, {
      props: { modelValue: true, title: '提示', message: '内容' }
    })
    await wrapper.find('.healing-mask').trigger('click')
    expect(wrapper.emitted('update:modelValue')).toEqual([[false]])
  })

  it('自定义 confirmText 生效', () => {
    const wrapper = mount(HealingModal, {
      props: { modelValue: true, confirmText: '我知道啦' }
    })
    expect(wrapper.find('.healing-btn').text()).toBe('我知道啦')
  })

  it('支持默认插槽自定义内容', () => {
    const wrapper = mount(HealingModal, {
      props: { modelValue: true },
      slots: { default: '<p class="custom">自定义暖心话</p>' }
    })
    expect(wrapper.find('.custom').text()).toBe('自定义暖心话')
  })
})
