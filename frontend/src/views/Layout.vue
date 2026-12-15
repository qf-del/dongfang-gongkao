<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="brand">
        <span class="dot"></span>
        <div>
          <div class="brand-name">东方公考</div>
          <div class="brand-sub">杨林校区 · 备考系统</div>
        </div>
      </div>
      <el-menu :default-active="activeMenu" router class="menu" background-color="#16213e" text-color="#c8d2e6" active-text-color="#ffffff">
        <el-menu-item index="/home"><el-icon><HomeFilled /></el-icon>首页</el-menu-item>
        <el-menu-item index="/practice"><el-icon><EditPen /></el-icon>刷题训练</el-menu-item>
        <el-menu-item index="/wrong-book"><el-icon><Notebook /></el-icon>我的错题本</el-menu-item>
        <el-menu-item index="/my-stats"><el-icon><DataLine /></el-icon>我的学习数据</el-menu-item>
        <el-menu-item index="/registration"><el-icon><Tickets /></el-icon>考试报名</el-menu-item>
        <template v-if="isAdmin">
          <div class="menu-group">管理后台</div>
          <el-menu-item index="/admin"><el-icon><Odometer /></el-icon>数据看板</el-menu-item>
          <el-menu-item index="/admin/registrations"><el-icon><Checked /></el-icon>报名审核</el-menu-item>
          <el-menu-item index="/admin/students"><el-icon><User /></el-icon>学员管理</el-menu-item>
          <el-menu-item index="/admin/questions"><el-icon><Files /></el-icon>题库管理</el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="crumb">{{ route.meta.title || '' }}</div>
        <div class="right">
          <el-tag :type="isAdmin ? 'danger' : 'success'" effect="plain" size="small">
            {{ isAdmin ? '管理员' : '学员' }}
          </el-tag>
          <span class="nickname">{{ user.nickname }}</span>
          <el-button link type="primary" @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  HomeFilled, EditPen, Notebook, DataLine, Tickets, Odometer, Checked, User, Files
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const user = JSON.parse(localStorage.getItem('gk_user') || '{}')
const isAdmin = computed(() => user.role === 'ADMIN')
const activeMenu = computed(() => route.path)

const logout = () => {
  localStorage.removeItem('gk_token')
  localStorage.removeItem('gk_user')
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background: #16213e; color: #fff; display: flex; flex-direction: column; }
.brand { display: flex; gap: 10px; align-items: center; padding: 20px 18px; }
.dot { width: 12px; height: 12px; border-radius: 50%; background: #4d8aff; box-shadow: 0 0 12px #4d8aff; }
.brand-name { font-weight: 700; font-size: 16px; }
.brand-sub { font-size: 11px; color: #8f9db8; }
.menu { border-right: none; flex: 1; }
.menu-group { padding: 18px 20px 6px; font-size: 11px; color: #6d7c99; letter-spacing: 1px; }
.header {
  background: #fff; display: flex; align-items: center; justify-content: space-between;
  box-shadow: 0 1px 6px rgba(31, 41, 55, .06); z-index: 2;
}
.crumb { font-weight: 600; }
.right { display: flex; align-items: center; gap: 12px; }
.nickname { color: #4b5563; font-size: 14px; }
.main { padding: 20px 24px; background: #f4f6fb; overflow-y: auto; }
</style>
