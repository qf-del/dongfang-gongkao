<template>
  <div class="app">
    <div class="phone">
      <div class="head">
        <img src="../assets/brand-icon.svg" alt="东方公考" class="logo" />
        <h2>{{ adminMode ? '管理后台' : '登录 / 注册' }}</h2>
        <p class="sub">{{ adminMode ? '输入管理口令进入后台' : '手机号或邮箱验证码登录，首次自动注册' }}</p>
      </div>

      <!-- 学员入口：手机号验证码 / 邮箱验证码 两种方式 -->
      <div v-if="!adminMode" class="mode-switch">
        <span :class="{ active: loginMode === 'phone' }" @click="loginMode = 'phone'">手机号验证码</span>
        <span :class="{ active: loginMode === 'email' }" @click="loginMode = 'email'">邮箱验证码</span>
      </div>

      <!-- 手机号 + 短信验证码 -->
      <el-form v-if="!adminMode && loginMode === 'phone'" :model="phoneForm" label-position="top" @submit.prevent>
        <el-form-item label="手机号">
          <el-input v-model="phoneForm.phone" placeholder="请输入 11 位手机号" maxlength="11" clearable size="large" />
        </el-form-item>
        <el-form-item label="短信验证码">
          <div class="code-row">
            <el-input v-model="phoneForm.code" placeholder="6 位验证码" maxlength="6" size="large" />
            <el-button class="code-btn" :disabled="smsCountdown > 0" @click="sendSmsCode">
              {{ smsCountdown > 0 ? `${smsCountdown}s` : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>
        <el-alert v-if="smsDemoCode" type="success" :closable="false" show-icon
                  class="demo-alert"
                  :title="`演示模式，本次验证码：${smsDemoCode}`" />
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="loginByPhone">
          登录 / 自动注册
        </el-button>
        <p class="tip">首次使用该手机号会自动注册账号，验证码 5 分钟内有效、一次性使用。</p>
      </el-form>

      <!-- 学员入口：邮箱 + 验证码 -->
      <el-form v-if="!adminMode && loginMode === 'email'" :model="emailForm" label-position="top" @submit.prevent>
        <el-form-item label="邮箱">
          <el-input v-model="emailForm.email" placeholder="请输入常用邮箱，如 xxx@qq.com" clearable size="large" />
        </el-form-item>
        <el-form-item label="验证码">
          <div class="code-row">
            <el-input v-model="emailForm.code" placeholder="6 位验证码" maxlength="6" size="large" />
            <el-button class="code-btn" :disabled="countdown > 0" @click="sendCode('LOGIN')">
              {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>
        <el-alert v-if="demoCode" type="success" :closable="false" show-icon
                  class="demo-alert"
                  :title="`演示模式，本次验证码：${demoCode}`" />
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="loginByEmail">
          登录 / 自动注册
        </el-button>
        <p class="tip">首次使用该邮箱会自动注册账号，验证码 5 分钟内有效。</p>
      </el-form>

      <div v-if="!adminMode" class="links">
        <p class="tip">只想报名、不想注册？<router-link to="/apply" class="plain-link">直接填报名表 →</router-link></p>
        <p class="tip admin-switch"><span @click="adminMode = true">管理员登录 →</span></p>
      </div>

      <!-- 管理入口：只需要管理口令 -->
      <el-form v-else :model="adminForm" label-position="top" @submit.prevent>
        <el-form-item label="管理口令">
          <el-input v-model="adminForm.gateCode" type="password" show-password size="large"
                    placeholder="请输入管理口令" @keyup.enter="loginAsAdmin" />
        </el-form-item>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="loginAsAdmin">
          进入管理后台
        </el-button>
        <p class="tip">口令由服务端校验，验证通过后本次会话获得管理员权限。</p>
        <p class="tip admin-switch"><span @click="backToEmail">← 返回学员登录</span></p>
      </el-form>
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
const adminMode = ref(false)
const loading = ref(false)
const countdown = ref(0)
const demoCode = ref('')

const emailForm = reactive({ email: '', code: '' })
const phoneForm = reactive({ phone: '', code: '' })
const adminForm = reactive({ gateCode: '' })
const loginMode = ref('phone')
const smsCountdown = ref(0)
const smsDemoCode = ref('')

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
  startCountdown(countdown)
}

const backToEmail = () => {
  adminMode.value = false
  adminForm.gateCode = ''
}

const startCountdown = (target) => {
  target.value = 60
  const timer = setInterval(() => {
    target.value -= 1
    if (target.value <= 0) clearInterval(timer)
  }, 1000)
}

const sendSmsCode = async () => {
  if (!/^1[3-9]\d{9}$/.test(phoneForm.phone)) return ElMessage.warning('请输入正确的 11 位手机号')
  const res = await authApi.sendSmsCode(phoneForm.phone)
  smsDemoCode.value = res.data?.demoCode || ''
  ElMessage.success(res.data?.mode === 'aliyun-sms' ? '验证码已发送到手机' : '验证码已生成（演示模式）')
  startCountdown(smsCountdown)
}

const loginByPhone = async () => {
  if (!phoneForm.phone || !phoneForm.code) return ElMessage.warning('手机号和验证码都要填')
  loading.value = true
  try {
    const res = await authApi.loginByPhone(phoneForm)
    afterLogin(res.data)
  } finally {
    loading.value = false
  }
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

const loginAsAdmin = async () => {
  if (!adminForm.gateCode) return ElMessage.warning('请输入管理口令')
  loading.value = true
  try {
    const res = await authApi.loginAsAdmin({ gateCode: adminForm.gateCode })
    afterLogin(res.data)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.app {
  min-height: 100vh; display: flex; align-items: center; justify-content: center;
  padding: 24px 16px;
  background: radial-gradient(circle at 20% 0%, #fdf6ea 0, transparent 55%),
              radial-gradient(circle at 90% 10%, #fbe7d8 0, transparent 45%), var(--bg);
}
.phone {
  width: 100%; max-width: 420px;
  background: var(--paper); border: 1px solid var(--line);
  border-radius: 26px; box-shadow: 0 24px 60px rgba(46, 33, 20, .14);
  padding: 34px 26px 26px;
}
.head { text-align: center; margin-bottom: 20px; }
.logo { width: 62px; height: 62px; border-radius: 17px; box-shadow: 0 10px 24px rgba(190, 78, 32, .2); }
.head h2 { font-family: var(--serif); font-size: 22px; margin: 14px 0 6px; }
.sub { margin: 0; font-size: 12px; color: var(--muted); }

.mode-switch { display: flex; gap: 6px; margin-bottom: 16px; padding: 4px; background: var(--brand-soft); border-radius: 12px; }
.mode-switch span { flex: 1; text-align: center; padding: 9px 0; border-radius: 9px; font-size: 13.5px; color: var(--ink-soft); cursor: pointer; transition: all .18s; }
.mode-switch span.active { background: var(--paper); color: var(--brand); font-weight: 600; box-shadow: 0 2px 8px rgba(46,33,20,.10); }

.code-row { display: flex; gap: 8px; width: 100%; }
.code-btn { min-width: 92px; }
.submit { width: 100%; margin-top: 4px; }
.demo-alert { margin-bottom: 12px; }

.tip { color: var(--muted); font-size: 12px; line-height: 1.7; margin-top: 14px; }
.links { margin-top: 4px; text-align: center; }
.admin-switch { margin-top: 6px; text-align: center; }
.admin-switch span { color: var(--brand); cursor: pointer; }
.admin-switch span:hover { text-decoration: underline; }
.plain-link { color: var(--brand); }

@media (max-width: 480px) {
  .app { padding: 0; background: var(--paper); }
  .phone { max-width: none; min-height: 100vh; border: none; border-radius: 0; box-shadow: none; padding: 52px 22px 28px; }
}
</style>
