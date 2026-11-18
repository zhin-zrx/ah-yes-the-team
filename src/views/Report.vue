<template>
  <div class="report-page">
    <h2>📊 情绪周报复盘</h2>
    <!-- ECharts图表容器 -->
    <div ref="chartRef" class="chart-box"></div>

    <div class="info">
      <p>本周打卡总次数：{{ totalCount }}</p>
      <p>本周主导情绪：{{ mainMood }}</p>
    </div>

    <button class="share-btn" @click="generatePoster">生成分享海报</button>

    <!-- 海报弹窗 -->
    <div v-if="showPoster" class="poster-mask" @click="showPoster=false">
      <div class="poster" @click.stop>
        <h3>我的情绪周报</h3>
        <p>本周心情：{{ mainMood }}</p>
        <p>打卡 {{ totalCount }} 次</p>
        <p>安放你的每一种情绪✨</p>
        <button @click="downloadPoster">保存海报</button>
      </div>
    </div>

    <!-- TabBar还没完成，先注释 -->
    <!-- <TabBar /> -->
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
// import TabBar from '@/components/TabBar.vue'

const chartRef = ref(null)
const totalCount = ref(0)
const mainMood = ref('')
const showPoster = ref(false)
let myChart = null

// 模拟后端返回数据
const mockData = [
  { name: '开心', value: 4 },
  { name: '平静', value: 2 },
  { name: '疲惫', value: 1 },
  { name: '焦虑', value: 2 },
  { name: '难过', value: 1 }
]

const initChart = () => {
  myChart = echarts.init(chartRef.value)
  const option = {
    title: { text: '本周情绪分布', left: 'center' },
    tooltip: { trigger: 'item' },
    series: [
      {
        type: 'pie',
        radius: '60%',
        data: mockData
      }
    ]
  }
  myChart.setOption(option)

  // 统计
  totalCount.value = mockData.reduce((sum, item) => sum + item.value, 0)
  const sortArr = [...mockData].sort((a, b) => b.value - a.value)
  mainMood.value = sortArr[0].name
}

const generatePoster = () => {
  showPoster.value = true
}
const downloadPoster = () => {
  alert('海报下载演示')
}

onMounted(() => {
  initChart()
})
</script>

<style scoped>
.report-page {
  padding: 20px;
  padding-bottom: 80px;
}
.chart-box {
  width: 100%;
  height: 320px;
  background: #fff;
  border-radius: 12px;
  margin: 20px 0;
}
.info {
  font-size: 16px;
  margin: 16px 0;
}
.share-btn {
  width: 100%;
  padding: 12px;
  background: #7c68ee;
  color: #fff;
  border: none;
  border-radius: 10px;
  font-size: 16px;
}
.poster-mask {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 99;
}
.poster {
  width: 280px;
  padding: 30px;
  background: #fff;
  border-radius: 16px;
  text-align: center;
}
.poster button {
  margin-top: 20px;
  padding: 8px 16px;
}
</style>