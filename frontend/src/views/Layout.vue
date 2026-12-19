<template>
  <div class="shell">
    <header class="top">
      <div class="top-in">
        <div class="brand" @click="router.push(isAdmin ? '/admin' : '/home')">
          <div class="brand-mark">公</div>
          <div>
            <div class="brand-text">东方公考</div>
            <div class="brand-sub">杨林校区 · 备考系统</div>
          </div>
        </div>

        <nav class="nav">
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            :class="{ on: activeMenu === item.path }"
          >{{ item.label }}</router-link>
        </nav>

        <div class="top-cta">
          <span class="who">
            <span class="role-dot" :class="isAdmin ? 'is-admin' : ''"></span>
            {{ user.nickname || '未登录' }}<i v-if="isAdmin">管理员</i>
          </span>
          <button class="btn btn-ghost" @click="logout">退出</button>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>

    <footer class="foot">
      东方公考 · 杨林校区 ｜ 报名登记 · 行测刷题 · 学习数据 ｜ Spring Boot + Vue 3 前后端分离
    </footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const user = JSON.parse(localStorage.getItem('gk_user') || '{}')
const isAdmin = computed(() => user.role === 'ADMIN')
const activeMenu = computed(() => route.path)

const navItems = computed(() => {
  const base = [
    { path: '/home', label: '首页' },
    { path: '/registration', label: '报名' },
    { path: '/jobs', label: '岗位查询' },
    { path: '/practice', label: '刷题' },
    { path: '/wrong-book', label: '错题本' },
    { path: '/my-stats', label: '学习数据' }
  ]
  if (!isAdmin.value) return base
  return base.concat([
    { path: '/admin', label: '数据看板' },
    { path: '/admin/registrations', label: '报名审核' },
    { path: '/admin/students', label: '学员管理' },
    { path: '/admin/questions', label: '题库管理' }
  ])
})

const logout = () => {
  localStorage.removeItem('gk_token')
  localStorage.removeItem('gk_user')
  router.push('/login')
}
</script>

<style scoped>
.shell { min-height: 100vh; display: flex; flex-direction: column; }

.top {
  position: sticky; top: 0; z-index: 40;
  background: rgba(246, 241, 230, .88);
  backdrop-filter: blur(16px) saturate(150%);
  border-bottom: 1px solid rgba(231, 221, 203, .9);
}
.top-in {
  max-width: 1160px; margin: 0 auto; padding: 0 24px;
  display: flex; align-items: center; gap: 16px; height: 66px;
}
.brand { display: flex; align-items: center; gap: 10px; flex-shrink: 0; cursor: pointer; }
.brand-mark {
  width: 36px; height: 36px; border-radius: 10px; display: grid; place-items: center;
  background: var(--brand); color: #fffdf8; font-family: var(--serif);
  font-size: 17px; font-weight: 700; box-shadow: 0 8px 18px rgba(224, 74, 32, .22);
}
.brand-text { font-family: var(--serif); font-size: 19px; font-weight: 700; letter-spacing: .02em; }
.brand-sub { font-size: 11px; color: var(--muted); letter-spacing: .08em; }

.nav { display: flex; gap: 2px; margin-left: auto; }
.nav a {
  padding: 8px 13px; border-radius: 999px; color: var(--ink-soft);
  font-size: 14px; transition: .18s; white-space: nowrap;
}
.nav a:hover { background: rgba(255, 253, 248, .72); color: var(--brand-deep); }
.nav a.on { background: var(--brand-soft); color: var(--brand-deep); font-weight: 500; }

.top-cta { display: flex; align-items: center; gap: 10px; margin-left: 8px; }
.who { display: inline-flex; align-items: center; gap: 6px; font-size: 13.5px; color: var(--ink-soft); }
.who i { font-style: normal; font-size: 11.5px; color: var(--brand-deep); background: var(--brand-soft); padding: 1px 7px; border-radius: 999px; }
.role-dot { width: 7px; height: 7px; border-radius: 50%; background: var(--accent); }
.role-dot.is-admin { background: var(--brand); }

.btn {
  display: inline-flex; align-items: center; justify-content: center; gap: 8px;
  padding: 8px 16px; border-radius: 999px; border: 1px solid var(--line-strong);
  background: var(--paper); color: var(--ink-soft); font-size: 13.5px; cursor: pointer; transition: .2s;
}
.btn:hover { border-color: var(--brand); color: var(--brand-deep); }

.main { max-width: 1160px; width: 100%; margin: 0 auto; padding: 28px 24px 18px; flex: 1; }
.foot { text-align: center; color: var(--muted); font-size: 12px; padding: 16px 24px 26px; }

@media (max-width: 900px) {
  .top-in { flex-wrap: wrap; height: auto; padding: 9px 16px 7px; gap: 8px; }
  .nav { order: 3; width: 100%; overflow-x: auto; margin-left: 0; gap: 4px; padding-bottom: 2px; }
  .nav a { font-size: 13px; padding: 6px 11px; }
  .top-cta { margin-left: auto; }
  .brand-sub { display: none; }
  .main { padding: 18px 14px 32px; }
}
/* responsive-3end */
@media (max-width: 600px) {
  .top-in { padding: 8px 12px 6px; gap: 6px; }
  .brand-mark { width: 32px; height: 32px; font-size: 15px; border-radius: 9px; }
  .brand-text { font-size: 17px; }
  .nav { gap: 2px; }
  .nav a { font-size: 12.5px; padding: 6px 10px; }
  .top-cta { gap: 6px; margin-left: 0; }
  .who { max-width: 104px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  .btn { padding: 6px 12px; font-size: 12.5px; }
  .main { padding: 14px 12px 26px; }
  .foot { padding: 18px 12px 22px; font-size: 11.5px; }
}
</style>
