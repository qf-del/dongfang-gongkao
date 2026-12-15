<template>
  <div class="login-wrap">
    <div class="login-left">
      <img src="../assets/brand-icon.svg" alt="东方公考" class="brand-badge" />
      <h1>东方公考 · 杨林校区</h1>
      <p class="slogan">报名登记 · 行测刷题 · 学习数据，一个站搞定</p>
      <ul>
        <li>手机号 / 邮箱验证码登录，无需记密码</li>
        <li>五大模块随机组卷，答对自动跳题</li>
        <li>错题本与正确率趋势自动沉淀</li>
      </ul>
    </div>

    <div class="login-box">
      <el-card shadow="never">
        <img src="../assets/brand-icon.svg" alt="登录" class="box-badge" />
        <h2 class="box-title">{{ adminMode ? '管理后台' : '登录 / 注册' }}</h2>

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
            <div style="display:flex; gap:8px; width:100%">
              <el-input v-model="phoneForm.code" placeholder="6 位验证码" maxlength="6" size="large" />
              <el-button :disabled="smsCountdown > 0" @click="sendSmsCode">
                {{ smsCountdown > 0 ? `${smsCountdown}s 后重发` : '获取验证码' }}
              </el-button>
            </div>
          </el-form-item>
          <el-alert v-if="smsDemoCode" type="success" :closable="false" show-icon
                    style="margin-bottom:12px"
                    :title="`演示模式（未接入短信通道），本次验证码：${smsDemoCode}`" />
          <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="loginByPhone">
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
        </el-form>

        <div v-if="!adminMode">
          <p class="tip">只想报名、不想注册？<router-link to="/apply" class="plain-link">直接填报名表 →</router-link></p>
          <p class="tip admin-switch">
            <span @click="adminMode = true">管理员登录 →</span>
          </p>
        </div>

        <!-- 管理入口：只需要管理口令 -->
        <el-form v-else :model="adminForm" label-position="top" @submit.prevent>
          <el-form-item label="管理口令">
            <el-input v-model="adminForm.gateCode" type="password" show-password size="large"
                      placeholder="请输入管理口令" @keyup.enter="loginAsAdmin" />
          </el-form-item>
          <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="loginAsAdmin">
            进入管理后台
          </el-button>
          <p class="tip">口令由服务端校验，验证通过后本次会话获得管理员权限。</p>
          <p class="tip admin-switch">
            <span @click="backToEmail">← 返回学员登录</span>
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
.login-wrap { display: flex; min-height: 100vh; }
.login-left {
  flex: 1; padding: 72px 56px; color: var(--ink);
  background: radial-gradient(circle at 12% 4%, #fdf8ee 0, transparent 52%),
              radial-gradient(circle at 88% 6%, #fbeade 0, transparent 46%), var(--bg);
  border-right: 1px solid var(--line);
  display: flex; flex-direction: column; justify-content: center;
}
.login-left h1 { font-family: var(--serif); font-size: 36px; margin: 0 0 12px; letter-spacing: .01em; }
.brand-badge {
  width: 64px; height: 64px; border-radius: 16px; margin-bottom: 24px;
  box-shadow: 0 10px 24px rgba(46, 33, 20, .16);
}
.box-badge {
  width: 54px; height: 54px; border-radius: 14px; display: block;
  margin: 0 auto 10px; box-shadow: 0 8px 20px rgba(46, 33, 20, .14);
}
.slogan { color: var(--ink-soft); opacity: .92; margin-bottom: 28px; }
.login-left ul { line-height: 2.1; color: var(--ink-soft); padding-left: 18px; }
.login-box { width: 460px; display: flex; align-items: center; padding: 32px; background: var(--paper); }
.login-box :deep(.el-card) { width: 100%; border: none; background: transparent !important; }
.box-title { font-family: var(--serif); margin: 0 0 14px; font-size: 22px; text-align: center; }
.tip { color: var(--muted); font-size: 12px; line-height: 1.7; margin-top: 14px; }
.admin-switch { margin-top: 6px; text-align: right; }
.admin-switch span { color: var(--brand); cursor: pointer; }
.admin-switch span:hover { text-decoration: underline; }
.plain-link { color: var(--brand); }
.mode-switch {
  display: flex; gap: 6px; margin-bottom: 16px; padding: 4px;
  background: var(--brand-soft); border-radius: 12px;
}
.mode-switch span {
  flex: 1; text-align: center; padding: 8px 0; border-radius: 9px;
  font-size: 14px; color: var(--ink-soft); cursor: pointer; transition: all .18s;
}
.mode-switch span.active { background: var(--paper); color: var(--brand); font-weight: 600; box-shadow: 0 2px 8px rgba(46,33,20,.10); }

@media (max-width: 900px) {
  .login-wrap { flex-direction: column; }
  .login-left { padding: 36px 24px; border-right: none; border-bottom: 1px solid var(--line); }
  .login-left h1 { font-size: 26px; }
  .login-box { width: 100%; padding: 20px 16px 40px; }
}
/* responsive-3end */
@media (max-width: 600px) {
  .login-left { padding: 26px 16px; }
  .login-left h1 { font-size: 22px; }
  .login-box { padding: 16px 12px 28px; }
}
</style>
