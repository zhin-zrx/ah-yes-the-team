<template>
  <nav class="tab-bar">
    <router-link
      v-for="item in items"
      :key="item.to"
      :to="item.to"
      class="tab-item"
      active-class="tab-item--active"
    >
      <span class="tab-icon">{{ item.icon }}</span>
      <span class="tab-label">{{ item.label }}</span>
    </router-link>
  </nav>
</template>

<script setup>
// 通用底部导航。页面建成后在此 items 里增删即可（取色一律用 var(--...)）。
const items = [
  { to: '/home', icon: '🏠', label: '首页' },
  // 以下路由待成员4/5 的页面合入后取消注释：
  // { to: '/checkin', icon: '📅', label: '打卡' },
  // { to: '/bottle',  icon: '💌', label: '音瓶' },
  // { to: '/report',  icon: '📈', label: '复盘' },
  // { to: '/me',      icon: '👤', label: '我的' },
]
</script>

<style scoped>
.tab-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  height: 56px;
  display: flex;
  background: var(--color-bg-elevated);
  box-shadow: var(--shadow-card);
  border-top: 1px solid var(--color-bg-soft);
}
.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  text-decoration: none;
  color: var(--color-text-secondary);
  font-size: 12px;
}
.tab-item--active {
  color: var(--color-primary);
}
.tab-icon {
  font-size: 20px;
  line-height: 1;
}
</style>
