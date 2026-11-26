<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getStatistics } from '../../api/statistics'
import type { StatisticItem } from '../../api/statistics'

const days = ref(7)
const rows = ref<StatisticItem[]>([])
const loading = ref(false)
const error = ref('')
const chartRef = ref<HTMLDivElement | null>(null)
let chart: echarts.ECharts | null = null

interface Card {
  label: string
  value: number
  sub: string
}

const cards = computed<Card[]>(() => {
  const sum = (key: keyof StatisticItem) =>
    rows.value.reduce((total, item) => total + (Number(item[key]) || 0), 0)
  const followNet = sum('follow') - sum('unfollow')
  return [
    { label: '阅读量', value: sum('read_count'), sub: '所选周期内文章阅读总量' },
    { label: '评论数', value: sum('comment'), sub: '所选周期内评论总量' },
    { label: '点赞量', value: sum('likes'), sub: '所选周期内点赞总量' },
    { label: '粉丝净增', value: followNet, sub: '关注数减去取消关注数' },
  ]
})

function formatDate(text: string): string {
  // 出参形如 2026-11-20T00:00:00Z 或 2026-11-20，统一取 MM-DD
  const match = /(\d{4})-(\d{2})-(\d{2})/.exec(text)
  return match ? `${match[2]}-${match[3]}` : text
}

async function load(): Promise<void> {
  loading.value = true
  error.value = ''
  try {
    const etime = new Date()
    const stime = new Date()
    stime.setDate(stime.getDate() - (days.value - 1))
    const format = (d: Date) =>
      `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    rows.value = await getStatistics(1, format(stime), format(etime))
  } catch (e) {
    error.value = e instanceof Error ? e.message : '统计数据加载失败'
    ElMessage.error(error.value)
  } finally {
    loading.value = false
  }
  renderChart()
}

function renderChart(): void {
  if (!chartRef.value) return
  if (!chart) {
    chart = echarts.init(chartRef.value)
  }
  const xAxis = rows.value.map((item) => formatDate(item.created_time))
  const series = (key: keyof StatisticItem) =>
    rows.value.map((item) => Number(item[key]) || 0)
  const followNet = rows.value.map((item) => (Number(item.follow) || 0) - (Number(item.unfollow) || 0))

  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['阅读量', '评论数', '点赞量', '粉丝净增'] },
    grid: { left: 48, right: 24, top: 40, bottom: 32 },
    xAxis: { type: 'category', boundaryGap: false, data: xAxis },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      { name: '阅读量', type: 'line', smooth: true, data: series('read_count') },
      { name: '评论数', type: 'line', smooth: true, data: series('comment') },
      { name: '点赞量', type: 'line', smooth: true, data: series('likes') },
      { name: '粉丝净增', type: 'line', smooth: true, data: followNet },
    ],
  })
}

function handleResize(): void {
  chart?.resize()
}

onMounted(() => {
  load()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chart?.dispose()
  chart = null
})
</script>

<template>
  <div class="page" v-loading="loading">
    <div class="page-head">
      <span class="page-title">数据统计</span>
      <el-radio-group v-model="days" @change="load">
        <el-radio-button :value="7">近 7 天</el-radio-button>
        <el-radio-button :value="30">近 30 天</el-radio-button>
      </el-radio-group>
    </div>

    <div class="cards">
      <div v-for="card in cards" :key="card.label" class="card">
        <div class="card-label">{{ card.label }}</div>
        <div class="card-value">{{ card.value }}</div>
        <div class="card-sub">{{ card.sub }}</div>
      </div>
    </div>

    <div class="panel">
      <div class="panel-title">趋势</div>
      <el-empty v-if="!rows.length && !loading && !error" description="暂无统计数据" />
      <el-empty v-if="!rows.length && !loading && error" :description="error" />
      <div v-show="rows.length" ref="chartRef" class="chart"></div>
    </div>
  </div>
</template>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
}
.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.page-title {
  font-size: var(--font-title);
  font-weight: 600;
  color: var(--text-title);
}
.cards {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-4);
}
@media (width <= 1024px) {
  .cards {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
@media (width <= 640px) {
  .cards {
    grid-template-columns: minmax(0, 1fr);
  }
  .page-head {
    flex-direction: column;
    align-items: flex-start;
  }
}
.card {
  background: var(--surface-card);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  padding: var(--space-5);
}
.card-label {
  font-size: var(--font-small);
  color: var(--text-caption);
}
.card-value {
  margin-top: var(--space-2);
  font-size: var(--font-display);
  font-weight: 600;
  color: var(--text-title);
  font-variant-numeric: tabular-nums;
}
.card-sub {
  margin-top: var(--space-2);
  font-size: var(--font-caption);
  color: var(--text-caption);
}
.panel {
  background: var(--surface-card);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  padding: var(--space-5);
}
.panel-title {
  margin-bottom: var(--space-4);
  font-size: var(--font-block);
  font-weight: 600;
  color: var(--text-title);
}
.chart {
  width: 100%;
  height: var(--chart-h);
}
</style>
