<template>
  <div class="login-wrap">
    <div class="login-left">
      <img src="../assets/mail-icon.jpg" alt="东方公考" class="brand-badge" />
      <h1>东方公考 · 杨林校区</h1>
      <p class="slogan">报名登记 · 行测刷题 · 学习数据，一个站搞定</p>
      <ul>
        <li>邮箱验证码登录，无需记密码</li>
        <li>五大模块随机组卷，答对自动跳题</li>
        <li>错题本与正确率趋势自动沉淀</li>
      </ul>
    </div>

    <div class="login-box">
      <el-card shadow="never">
        <img src="../assets/mail-icon.jpg" alt="邮箱登录" class="box-badge" />
        <h2 class="box-title">登录 / 注册</h2>

        <el-form v-if="!pwdMode" :model="emailForm" label-position="top" @submit.prevent>
          <el-form-item label="邮箱">
            <el-input v-model="emailForm.email" placeholder="请输入常用邮箱，如 xxx@qq.com" clearable size="large" />
          </el-form-item>
          <el-form-item label="验证码">
            <div style="display:flex; gap:8px; width:100%">
              <el-input v-model="emailForm.code" placeholder="6 位验证码" maxlength="6" size="large" />
              <el-button :disabled="countdown > 0" @click="sendCode('LOGIN')">
                {{ countdown > 0 ? `${countdown}s 后重发` : '获取验证码' }}
              </el-button>
            </div>
          </el-form-item>
          <el-alert v-if="demoCode" type="success" :closable="false" show-icon
                    style="margin-bottom:12px"
                    :title="`演示模式（未接入 SMTP），本次验证码：${demoCode}`" />
          <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="loginByEmail">
            登录 / 自动注册
          </el-button>
          <p class="tip">首次使用该邮箱会自动注册账号，验证码 5 分钟内有效。</p>
          <p class="tip admin-switch">
            <span @click="pwdMode = true">管理员密码登录 →</span>
          </p>
        </el-form>

        <el-form v-else :model="pwdForm" label-position="top" @submit.prevent>
          <el-form-item label="邮箱">
            <el-input v-model="pwdForm.email" placeholder="admin@dongfang.com" size="large" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="pwdForm.password" type="password" show-password placeholder="请输入密码" size="large" />
          </el-form-item>
          <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="loginByPassword">
            登录
          </el-button>
          <p class="tip">
            演示账号：管理员 admin@dongfang.com / Admin@123；学员 student@dongfang.com / Student@123
          </p>
          <p class="tip admin-switch">
            <span @click="pwdMode = false">← 返回邮箱验证码登录</span>
          </p>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'

const router = useRouter()
const route = useRoute()
const pwdMode = ref(false)
const loading = ref(false)
const countdown = ref(0)
const demoCode = ref('')

const emailForm = reactive({ email: '', code: '' })
const pwdForm = reactive({ email: 'admin@dongfang.com', password: '' })

const saveLogin = (data) => {
  localStorage.setItem('gk_token', data.token)
  localStorage.setItem('gk_user', JSON.stringify({
    userId: data.userId, email: data.email, nickname: data.nickname, role: data.role
  }))
}

const afterLogin = (data) => {
  saveLogin(data)
  ElMessage.success(`欢迎回来，${data.nickname}`)
  const redirect = route.query.redirect
  router.push(redirect || (data.role === 'ADMIN' ? '/admin' : '/home'))
}

const sendCode = async (scene) => {
  if (!emailForm.email) return ElMessage.warning('请先填写邮箱')
  const res = await authApi.sendCode(emailForm.email, scene)
  demoCode.value = res.data?.demoCode || ''
  ElMessage.success(res.data?.mode === 'smtp' ? '验证码已发送到邮箱' : '验证码已生成（演示模式）')
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) clearInterval(timer)
  }, 1000)
}

const loginByEmail = async () => {
  if (!emailForm.email || !emailForm.code) return ElMessage.warning('邮箱和验证码都要填')
  loading.value = true
  try {
    const res = await authApi.loginByEmail(emailForm)
    afterLogin(res.data)
  } finally {
    loading.value = false
  }
}

const loginByPassword = async () => {
  if (!pwdForm.email || !pwdForm.password) return ElMessage.warning('邮箱和密码都要填')
  loading.value = true
  try {
    const res = await authApi.loginByPassword(pwdForm)
    afterLogin(res.data)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrap { display: flex; min-height: 100vh; }
.login-left {
  flex: 1; padding: 64px 56px; color: #fff;
  background: linear-gradient(150deg, #1b3fb0, #2f6fed 55%, #5b8def);
  display: flex; flex-direction: column; justify-content: center;
}
.login-left h1 { font-size: 34px; margin: 0 0 12px; }
.brand-badge {
  width: 72px; height: 72px; border-radius: 18px; margin-bottom: 22px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, .22);
}
.box-badge {
  width: 56px; height: 56px; border-radius: 14px; display: block;
  margin: 0 auto 10px; box-shadow: 0 6px 18px rgba(255, 152, 0, .22);
}
.slogan { opacity: .9; margin-bottom: 28px; }
.login-left ul { line-height: 2; opacity: .92; padding-left: 18px; }
.logo { width: 96px; margin-top: 32px; opacity: .95; }
.login-box { width: 440px; display: flex; align-items: center; padding: 32px; background: #fff; }
.login-box :deep(.el-card) { width: 100%; border: none; }
.box-title { margin: 0 0 8px; font-size: 20px; }
.tip { color: #9aa3b2; font-size: 12px; line-height: 1.7; margin-top: 14px; }
.admin-switch { margin-top: 6px; text-align: right; }
.admin-switch span { cursor: pointer; color: #7b8798; }
.admin-switch span:hover { color: #2f6fed; }
@media (max-width: 900px) {
  .login-left { display: none; }
  .login-box { width: 100%; }
}
</style>
