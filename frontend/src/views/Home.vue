<template>
  <div>
    <div class="page-card hello">
      <div>
        <h2 class="page-title">你好，{{ user.nickname }} 👋</h2>
        <p class="page-sub">
          当前目标：{{ targetText }} · 距期末答辩还有
          <b>{{ daysLeft }}</b> 天，今天也来刷几道题吧。
        </p>
        <el-space>
          <el-button type="primary" @click="$router.push('/practice')">开始刷题</el-button>
          <el-button @click="$router.push('/registration')">查看报名状态</el-button>
        </el-space>
      </div>
      <div class="stat-grid hello-stats">
        <div class="stat-box"><div class="label">累计答题</div><div class="value">{{ stats.total || 0 }}</div></div>
        <div class="stat-box green"><div class="label">正确率</div><div class="value">{{ stats.accuracy || 0 }}%</div></div>
        <div class="stat-box orange"><div class="label">错题待复习</div><div class="value">{{ stats.wrongBookCount || 0 }}</div></div>
      </div>
    </div>

    <div class="page-card">
      <h3 class="page-title">站内公告</h3>
      <p class="page-sub">管理员发布的考试与模考安排</p>
      <el-empty v-if="!announcements.length" description="暂无公告" />
      <el-timeline v-else>
        <el-timeline-item v-for="item in announcements" :key="item.id" :timestamp="fmt(item.createdAt)" placement="top">
          <b>{{ item.title }}</b>
          <p style="color:#5b6577; margin:6px 0 0">{{ item.content }}</p>
        </el-timeline-item>
      </el-timeline>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { practiceApi, publicApi } from '../api'

const user = JSON.parse(localStorage.getItem('gk_user') || '{}')
const stats = ref({})
const announcements = ref([])

const targetText = computed(() => (user.role === 'ADMIN' ? '管理站点运营' : '2028 应届上岸'))
const daysLeft = computed(() => {
  const target = new Date('2026-12-28')
  return Math.max(0, Math.ceil((target - new Date()) / 86400000))
})
const fmt = (v) => (v ? String(v).replace('T', ' ').slice(0, 16) : '')

onMounted(async () => {
  announcements.value = (await publicApi.announcements()).data || []
  try {
    stats.value = (await practiceApi.stats()).data || {}
  } catch (e) {
    stats.value = {}
  }
})
</script>

<style scoped>
.hello { display: flex; gap: 24px; align-items: center; justify-content: space-between; flex-wrap: wrap; }
.hello-stats { flex: 1; min-width: 420px; }
</style>
