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
            <span @click="openAdminGate">管理员密码登录 →</span>
          </p>
        </el-form>

        <el-form v-else :model="pwdForm" label-position="top" @submit.prevent>
          <p class="gate-tip">口令已通过，进入管理后台登录</p>
          <el-form-item label="管理员邮箱">
            <el-input v-model="pwdForm.email" placeholder="admin@dongfang.com" size="large" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="pwdForm.password" type="password" show-password placeholder="请输入密码" size="large" @keyup.enter="loginByPassword" />
          </el-form-item>
          <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="loginByPassword">
            进入管理后台
          </el-button>
          <p class="tip">
            演示账号：管理员 admin@dongfang.com / Admin@123
          </p>
          <p class="tip admin-switch">
            <span @click="backToEmail">← 返回邮箱验证码登录</span>
          </p>
        </el-form>
      </el-card>

      <el-dialog v-model="gateOpen" title="管理后台口令" width="380px" align-center :close-on-click-modal="false">
        <p class="tip" style="margin-top:0">进入管理后台前需先输入口令。</p>
        <el-input
          v-model="gateCode"
          type="password"
          show-password
          size="large"
          placeholder="请输入口令"
          @keyup.enter="confirmGate"
        />
        <template #footer>
          <el-button @click="gateOpen = false">取消</el-button>
          <el-button type="primary" @click="confirmGate">确认</el-button>
        </template>
      </el-dialog>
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

// 管理后台口令（前端校验，仅作入口隔离；真正的权限由后端 JWT + 角色拦截器保证）
const ADMIN_GATE = 'dongfang2026'
const gateOpen = ref(false)
const gateCode = ref('')
const gatePassed = ref(false)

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

const openAdminGate = () => {
  if (gatePassed.value) {
    pwdMode.value = true
    return
  }
  gateCode.value = ''
  gateOpen.value = true
}

const confirmGate = () => {
  if (!gateCode.value) return ElMessage.warning('请输入口令')
  if (gateCode.value !== ADMIN_GATE) {
    gateCode.value = ''
    return ElMessage.error('口令不正确')
  }
  gatePassed.value = true
  gateOpen.value = false
  pwdMode.value = true
}

const backToEmail = () => {
  pwdMode.value = false
  gatePassed.value = false
  pwdForm.password = ''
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
.mark-inline {
  width: 38px; height: 38px; border-radius: 11px; display: grid; place-items: center;
  background: var(--brand); color: #fffdf8; font-family: var(--serif);
  font-size: 18px; font-weight: 700; margin: 0 auto 12px;
  box-shadow: 0 8px 18px rgba(224, 74, 32, .24);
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
.gate-tip { margin: 0 0 12px; font-size: 12.5px; color: var(--accent); background: #eaf4f2; border-radius: 999px; padding: 5px 12px; display: inline-block; }
.admin-switch span { cursor: pointer; color: var(--muted); }
.admin-switch span:hover { color: var(--brand); }
@media (max-width: 900px) {
  .login-left { display: none; }
  .login-box { width: 100%; }
}
</style>
