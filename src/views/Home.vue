<template>
  <div class="home-page">
    <header class="page-header">
      <h1 class="page-title">Right3 情绪陪伴 🌿</h1>
      <p class="page-subtitle">安放每一种情绪，遇见温柔的回应</p>
    </header>

    <nav class="menu-grid">
      <router-link v-for="item in items" :key="item.to" :to="item.to" class="menu-card">
        <span class="menu-emoji">{{ item.emoji }}</span>
        <span class="menu-label">{{ item.label }}</span>
        <span class="menu-desc">{{ item.desc }}</span>
      </router-link>
    </nav>
  </div>
</template>

<script setup>
// 首页作为功能入口，集中放所有子页面的链接（底部 TabBar 只保留高频入口）
const items = [
  { to: '/bottle', emoji: '💌', label: '投递音瓶', desc: '写下心情，漂向有缘人' },
  { to: '/receive', emoji: '🌊', label: '接收音瓶', desc: '捞起陌生人的心事' },
  { to: '/checkin', emoji: '📅', label: '情绪打卡', desc: '记录今天的感受' },
  { to: '/report', emoji: '📈', label: '情绪复盘', desc: '看看本周情绪分布' },
  { to: '/replies', emoji: '💬', label: '我的回复', desc: '查看收到的暖心回复' },
  { to: '/profile', emoji: '⚙️', label: '个人资料', desc: '昵称、头像与密码' }
]
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  max-width: 480px;
  margin: 0 auto;
  padding: var(--space-6) var(--space-4) 88px;
  box-sizing: border-box;
}

.page-header {
  margin-bottom: var(--space-5);
}
.page-title {
  margin: 0 0 var(--space-2);
  font-size: 26px;
  color: var(--color-text);
}
.page-subtitle {
  margin: 0;
  font-size: 14px;
  color: var(--color-text-secondary);
}

.menu-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--space-3);
}
.menu-card {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
  padding: var(--space-5) var(--space-4);
  background: var(--color-bg-elevated);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  text-decoration: none;
  transition: transform 0.2s;
}
.menu-card:hover {
  transform: translateY(-2px);
}
.menu-emoji {
  font-size: 30px;
  line-height: 1;
}
.menu-label {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text);
}
.menu-desc {
  font-size: 12px;
  color: var(--color-text-secondary);
  line-height: 1.5;
}
</style>
