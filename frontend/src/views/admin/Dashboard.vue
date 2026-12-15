<template>
  <div>
    <div class="page-card">
      <h3 class="page-title">运营数据看板</h3>
      <p class="page-sub">报名、审核、题库与刷题四类指标，数据实时来自 MySQL</p>
      <div class="stat-grid">
        <div class="stat-box"><div class="label">注册学员</div><div class="value">{{ summary.studentCount || 0 }}</div></div>
        <div class="stat-box green"><div class="label">报名总数</div><div class="value">{{ data.summary?.registrationTotal || 0 }}</div></div>
        <div class="stat-box orange"><div class="label">待审核</div><div class="value">{{ data.summary?.pending || 0 }}</div></div>
        <div class="stat-box purple"><div class="label">题库总量</div><div class="value">{{ data.summary?.questionCount || 0 }}</div></div>
      </div>
    </div>

    <div class="grid2">
      <div class="page-card">
        <h3 class="page-title">报名状态分布</h3>
        <EChart :option="statusOption" />
      </div>
      <div class="page-card">
        <h3 class="page-title">近 7 天报名趋势</h3>
        <EChart :option="trendOption" />
      </div>
      <div class="page-card">
        <h3 class="page-title">各学院报名人数</h3>
        <EChart :option="collegeOption" />
      </div>
      <div class="page-card">
        <h3 class="page-title">题库模块构成</h3>
        <EChart :option="categoryOption" />
      </div>
    </div>

    <div class="page-card">
      <h3 class="page-title">刷题概况</h3>
      <p class="page-sub">
        全站累计答题 {{ data.practice?.totalAnswer || 0 }} 次，整体正确率
        {{ data.practice?.accuracy || 0 }}%，近 7 天活跃学员 {{ data.practice?.activeUsers || 0 }} 人。
      </p>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import EChart from '../../components/EChart.vue'
import { adminApi } from '../../api'

const data = ref({})
const summary = computed(() => ({ studentCount: data.value.studentCount || 0 }))

const palette = ['#2f6fed', '#12a06a', '#f0a92b', '#7a5cf0', '#e04747', '#36b6d8']

const statusOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['42%', '68%'],
    itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
    label: { formatter: '{b}\n{c} 人' },
    data: data.value.statusPie || []
  }]
}))

const trendOption = computed(() => {
  const rows = data.value.registrationTrend || []
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 16, bottom: 30, top: 30 },
    xAxis: { type: 'category', data: rows.map(r => r.name) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      type: 'line', smooth: true, areaStyle: { opacity: .18 },
      data: rows.map(r => Number(r.value ?? 0)),
      itemStyle: { color: '#2f6fed' }
    }]
  }
})

const collegeOption = computed(() => {
  const rows = data.value.collegeBar || []
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 110, right: 24, bottom: 20, top: 20 },
    xAxis: { type: 'value', minInterval: 1 },
    yAxis: { type: 'category', data: rows.map(r => r.name) },
    series: [{
      type: 'bar',
      data: rows.map(r => Number(r.value ?? 0)),
      itemStyle: { color: '#12a06a', borderRadius: [0, 4, 4, 0] }
    }]
  }
})

const categoryOption = computed(() => {
  const rows = data.value.categoryPie || []
  return {
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      roseType: 'radius',
      radius: ['28%', '66%'],
      itemStyle: { color: (i) => palette[i.dataIndex % palette.length] },
      label: { formatter: '{b} {c}' },
      data: rows.map(r => ({ name: r.name, value: Number(r.value ?? 0) }))
    }]
  }
})

onMounted(async () => {
  data.value = (await adminApi.dashboard()).data || {}
})
</script>

<style scoped>
.grid2 { display: grid; grid-template-columns: 1fr 1fr; gap: 18px; }
@media (max-width: 1100px) { .grid2 { grid-template-columns: 1fr; } }
</style>
