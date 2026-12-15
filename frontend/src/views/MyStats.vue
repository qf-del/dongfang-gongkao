<template>
  <div>
    <div class="page-card">
      <h3 class="page-title">我的学习数据</h3>
      <p class="page-sub">答题量、正确率与各模块掌握情况实时统计</p>
      <div class="stat-grid">
        <div class="stat-box"><div class="label">累计答题</div><div class="value">{{ stats.total || 0 }}</div></div>
        <div class="stat-box green"><div class="label">答对题数</div><div class="value">{{ stats.correct || 0 }}</div></div>
        <div class="stat-box orange"><div class="label">正确率</div><div class="value">{{ stats.accuracy || 0 }}%</div></div>
        <div class="stat-box purple"><div class="label">错题待复习</div><div class="value">{{ stats.wrongBookCount || 0 }}</div></div>
      </div>
    </div>

    <div class="grid2">
      <div class="page-card">
        <h3 class="page-title">近 7 天答题趋势</h3>
        <EChart :option="trendOption" />
      </div>
      <div class="page-card">
        <h3 class="page-title">各模块正确率</h3>
        <EChart :option="categoryOption" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import EChart from '../components/EChart.vue'
import { practiceApi } from '../api'

const stats = ref({})

const trendOption = computed(() => {
  const rows = stats.value.trend7Days || []
  const total = rows.map(r => Number(r.total ?? r.TOTAL ?? 0))
  const correct = rows.map(r => Number(r.correct ?? r.CORRECT ?? 0))
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: ['答题量', '答对数'], right: 0 },
    grid: { left: 40, right: 16, bottom: 30, top: 40 },
    xAxis: { type: 'category', data: rows.map(r => r.name) },
    yAxis: { type: 'value' },
    series: [
      { name: '答题量', type: 'bar', data: total, itemStyle: { color: '#2f6fed', borderRadius: [4, 4, 0, 0] } },
      { name: '答对数', type: 'line', smooth: true, data: correct, itemStyle: { color: '#12a06a' } }
    ]
  }
})

const categoryOption = computed(() => {
  const rows = stats.value.byCategory || []
  const data = rows.map(r => {
    const total = Number(r.total ?? r.TOTAL ?? 0)
    const correct = Number(r.correct ?? r.CORRECT ?? 0)
    return { name: r.name, value: total ? Math.round((correct / total) * 100) : 0 }
  })
  return {
    tooltip: { trigger: 'item', formatter: '{b}：{c}%' },
    radar: {
      indicator: data.length ? data.map(d => ({ name: d.name, max: 100 })) : [{ name: '暂无数据', max: 100 }],
      radius: '62%'
    },
    series: [{
      type: 'radar',
      areaStyle: { opacity: .25 },
      data: [{ value: data.map(d => d.value), name: '正确率(%)' }]
    }]
  }
})

onMounted(async () => {
  stats.value = (await practiceApi.stats()).data || {}
})
</script>

<style scoped>
.grid2 { display: grid; grid-template-columns: 1fr 1fr; gap: 18px; }
@media (max-width: 1000px) { .grid2 { grid-template-columns: 1fr; } }
</style>
