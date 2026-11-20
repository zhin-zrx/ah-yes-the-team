<template>
  <div class="checkin-page">
    <h2 class="title">今日情绪打卡</h2>
    <h3 class="sub-title">选择今天的心情</h3>
    <div class="mood-wrap">
      <div
        v-for="item in moodList"
        :key="item.value"
        class="mood-item"
        :class="{active: mood === item.value}"
        @click="mood = item.value"
      >
        <span>{{ item.emoji }}</span>
        {{ item.label }}
      </div>
    </div>

    <div class="textarea-wrap">
      <h3>记录此刻感受</h3>
      <textarea
        v-model="content"
        placeholder="写下今天的心情..."
      ></textarea>
    </div>

    <button class="submit-btn" @click="handleSubmit" :disabled="loading">
      {{ loading ? '提交中...' : '提交打卡' }}
    </button>
    <!-- <TabBar /> -->

    <HealingModal
      v-model="showHealing"
      title="打卡成功 🌱"
      :message="healingMessage"
      icon="🌿"
      confirm-text="带着好心情继续"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'
// import TabBar from '@/components/TabBar.vue'
import request from '@/utils/request'
import HealingModal from '../components/HealingModal.vue'

const mood = ref('')
const content = ref('')
const loading = ref(false)
const showHealing = ref(false)
const healingMessage = ref('')

const moodList = [
  { label: '开心', value: 'happy', emoji: '😊' },
  { label: '平静', value: 'calm', emoji: '😌' },
  { label: '疲惫', value: 'tired', emoji: '😔' },
  { label: '焦虑', value: 'anxious', emoji: '😰' },
  { label: '难过', value: 'sad', emoji: '😢' },
]

const handleSubmit = async () => {
  if (!mood.value) {
    alert('请先选择今天的心情！')
    return
  }
  if (!content.value.trim()) {
    alert('请写下此刻的感受～')
    return
  }
  try {
    loading.value = true
    const res = await request({
      url: '/checkin/submit',
      method: 'post',
      data: {
        emotion: mood.value,
        content: content.value.trim()
      }
    })
    healingMessage.value = '今天也有好好照顾自己的情绪，真棒～\n明天也来和自己待一会儿吧 🌼'
    showHealing.value = true
    mood.value = ''
    content.value = ''
  } catch (err) {
    console.error('打卡接口报错：', err)
    alert('❌ 打卡失败，请稍后重试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.checkin-page{
  padding: 30px 20px;
  text-align: center;
}
.title{
  color:#40796b;
  font-size:28px;
}
.sub-title{
  margin-bottom:24px;
  font-weight:normal;
}
.mood-wrap{
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap:16px;
  margin-bottom:32px;
}
.mood-item{
  border:1px solid #ccc;
  padding:14px 8px;
  border-radius:12px;
  cursor:pointer;
  font-size:18px;
}
.mood-item.active{
  border-color:#40796b;
  background:#e8f3f0;
}
.textarea-wrap{
  margin-bottom:32px;
}
textarea{
  width:100%;
  box-sizing: border-box;
  border:1px solid #ccc;
  border-radius:12px;
  padding:14px;
  font-size:16px;
  min-height:120px;
}
.submit-btn{
  width:100%;
  padding:16px;
  border:none;
  border-radius:12px;
  background:#40796b;
  color:white;
  font-size:20px;
  cursor:pointer;
}
.submit-btn:disabled{
  background:#88a89f;
  cursor: not-allowed;
}
</style>