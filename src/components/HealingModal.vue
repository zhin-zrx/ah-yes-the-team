<template>
  <Transition name="healing">
    <div
      v-if="modelValue"
      class="healing-mask"
      @click.self="close"
    >
      <div class="healing-card" role="dialog" aria-modal="true">
        <div class="healing-deco" aria-hidden="true">{{ icon }}</div>

        <h3 v-if="title" class="healing-title">{{ title }}</h3>

        <div class="healing-body">
          <slot>
            <p v-if="message" class="healing-message">{{ message }}</p>
          </slot>
        </div>

        <button type="button" class="healing-btn" @click="close">
          {{ confirmText }}
        </button>
      </div>
    </div>
  </Transition>
</template>

<script setup>
// 治愈系弹窗 · 通用公共组件（成员6）
// 用法：
//   <HealingModal v-model="show" title="打卡成功" message="今天也很棒～" />
//   自定义内容：把内容放进默认插槽即可，例如
//   <HealingModal v-model="show"><p>自定义暖心话</p></HealingModal>
defineProps({
  // 用 v-model 控制显隐（内部触发 update:modelValue）
  modelValue: { type: Boolean, default: false },
  title: { type: String, default: '' },
  message: { type: String, default: '' },
  icon: { type: String, default: '🌿' },
  confirmText: { type: String, default: '好，继续' }
})

const emit = defineEmits(['update:modelValue', 'close'])

function close() {
  emit('update:modelValue', false)
  emit('close')
}
</script>

<style scoped>
.healing-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-4);
  background: rgba(74, 63, 58, 0.35);
  box-sizing: border-box;
}

.healing-card {
  width: 100%;
  max-width: 320px;
  padding: var(--space-6) var(--space-5) var(--space-5);
  text-align: center;
  background: var(--color-bg-elevated);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-soft);
  box-sizing: border-box;
}

.healing-deco {
  font-size: 48px;
  line-height: 1;
  margin-bottom: var(--space-3);
}

.healing-title {
  margin: 0 0 var(--space-3);
  font-size: 20px;
  color: var(--color-primary-dark);
}

.healing-body {
  margin-bottom: var(--space-5);
}

.healing-message {
  margin: 0;
  font-size: 15px;
  line-height: 1.7;
  color: var(--color-text-secondary);
  white-space: pre-wrap;
}

.healing-btn {
  width: 100%;
  padding: var(--space-3);
  border: none;
  border-radius: var(--radius-pill);
  background: var(--color-primary);
  color: var(--color-text-inverse);
  font-size: 16px;
  cursor: pointer;
  transition: background 0.2s;
}

.healing-btn:hover {
  background: var(--color-primary-dark);
}

/* 出现 / 消失的柔和过渡 */
.healing-enter-active,
.healing-leave-active {
  transition: opacity 0.25s ease;
}
.healing-enter-active .healing-card,
.healing-leave-active .healing-card {
  transition: transform 0.25s ease;
}
.healing-enter-from,
.healing-leave-to {
  opacity: 0;
}
.healing-enter-from .healing-card,
.healing-leave-to .healing-card {
  transform: scale(0.9);
}
</style>
