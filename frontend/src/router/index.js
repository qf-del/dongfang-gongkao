import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/portal', component: () => import('../views/Portal.vue'), meta: { guest: true, title: '站点总入口' } },
  { path: '/login', component: () => import('../views/Login.vue'), meta: { guest: true } },
  { path: '/apply', component: () => import('../views/Apply.vue'), meta: { guest: true } },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/portal',
    children: [
      { path: 'home', component: () => import('../views/Home.vue'), meta: { title: '首页' } },
      { path: 'practice', component: () => import('../views/Practice.vue'), meta: { title: '刷题训练' } },
      { path: 'pk/:code', component: () => import('../views/Pk.vue'), meta: { title: '多人对战 PK' } },
      { path: 'wrong-book', component: () => import('../views/WrongBook.vue'), meta: { title: '我的错题本' } },
      { path: 'my-stats', component: () => import('../views/MyStats.vue'), meta: { title: '我的学习数据' } },
      { path: 'registration', component: () => import('../views/Registration.vue'), meta: { title: '考试报名' } },
      { path: 'jobs', component: () => import('../views/Jobs.vue'), meta: { title: '国考岗位查询' } },
      { path: 'admin', component: () => import('../views/admin/Dashboard.vue'), meta: { title: '数据看板', admin: true } },
      { path: 'admin/registrations', component: () => import('../views/admin/Registrations.vue'), meta: { title: '报名审核', admin: true } },
      { path: 'admin/students', component: () => import('../views/admin/Students.vue'), meta: { title: '学员管理', admin: true } },
      { path: 'admin/questions', component: () => import('../views/admin/Questions.vue'), meta: { title: '题库管理', admin: true } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/home' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 前端路由守卫：未登录跳登录页，非管理员禁止进入 /admin
router.beforeEach((to) => {
  const token = localStorage.getItem('gk_token')
  const user = JSON.parse(localStorage.getItem('gk_user') || '{}')
  if (to.meta.guest) {
    return true
  }
  if (!token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.admin && user.role !== 'ADMIN') {
    return { path: '/home' }
  }
  return true
})

export default router
