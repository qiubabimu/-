<template>
  <div>
    <div class="stat-grid">
      <div class="stat-card">
        <div class="label">本月成品数</div>
        <div class="value">{{ summary.totalGood ?? 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="label">本月报废数</div>
        <div class="value">{{ summary.totalBad ?? 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="label">本月金额（元）</div>
        <div class="value">{{ formatMoney(summary.totalPrice) }}</div>
      </div>
      <div class="stat-card">
        <div class="label">本月报工条数</div>
        <div class="value">{{ summary.recordCount ?? 0 }}</div>
      </div>
    </div>

    <div class="page-card chart-card">
      <div class="chart-title">近 7 日报工趋势（成品数）</div>
      <div ref="chartRef" class="chart"></div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, reactive, ref } from 'vue'
import dayjs from 'dayjs'
import * as echarts from 'echarts'
import { getAllStatistics } from '@/api/statistics'

const summary = reactive({})
const chartRef = ref()
let chart

function formatMoney(v) {
  const n = Number(v || 0)
  return n < 0.01 && n > 0 ? n.toFixed(4) : n.toFixed(2)
}

async function loadSummary() {
  const start = dayjs().startOf('month').format('YYYY-MM-DD')
  const end = dayjs().format('YYYY-MM-DD')
  Object.assign(summary, await getAllStatistics({ start, end }))
}

async function loadTrend() {
  const dates = []
  const values = []
  for (let i = 6; i >= 0; i--) {
    const d = dayjs().subtract(i, 'day').format('YYYY-MM-DD')
    dates.push(d.slice(5))
    const data = await getAllStatistics({ start: d, end: d })
    values.push(Number(data.totalGood || 0))
  }
  chart = echarts.init(chartRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: dates },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      type: 'line',
      smooth: true,
      data: values,
      areaStyle: { color: 'rgba(37,99,235,0.12)' },
      lineStyle: { color: '#2563eb', width: 3 },
      itemStyle: { color: '#2563eb' }
    }]
  })
}

function onResize() {
  chart?.resize()
}

onMounted(async () => {
  await loadSummary()
  await loadTrend()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  chart?.dispose()
})
</script>

<style scoped>
.chart-card {
  margin-top: 16px;
}
.chart-title {
  font-weight: 600;
  margin-bottom: 8px;
}
.chart {
  height: 360px;
  width: 100%;
  min-height: 220px;
}

@media (max-width: 767px) {
  .chart-card {
    margin-top: 12px;
  }
  .chart {
    height: 260px;
  }
  .chart-title {
    font-size: 14px;
  }
}
</style>
