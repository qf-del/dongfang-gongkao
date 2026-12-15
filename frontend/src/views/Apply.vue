<template>
  <div class="apply-wrap">
    <header class="apply-top">
      <div class="brand">
        <div class="brand-mark">公</div>
        <div>
          <div class="brand-text">东方公考 · 杨林校区</div>
          <div class="brand-sub">学员报名登记</div>
        </div>
      </div>
      <router-link to="/login" class="to-login">我是老师 / 管理员 →</router-link>
    </header>

    <main class="apply-main">
      <section class="intro">
        <div class="eyebrow">ORIENTAL CIVIL SERVICE · YANGLIN CAMPUS</div>
        <h1>填个报名表<br /><span>剩下的我们联系你</span></h1>
        <p>
          姓名、学号、学院专业班级、手机号、意向方向，六项填完直接提交。
          提交后进入待审核，校区老师会按你留的手机号联系你确认试听时间。
          不用注册、不用登录、不用装 App。
        </p>
        <ul>
          <li>校内备考 · 免费试听</li>
          <li>滇池学院杨林校区学生活动中心 · 东方公考办公室</li>
        </ul>
      </section>

      <section class="form-card">
        <div v-if="done" class="done">
          <div class="done-icon">✓</div>
          <h2>报名已提交</h2>
          <p>姓名：{{ result.realName }}　学号：{{ result.studentNo }}</p>
          <p>状态：<b>待审核</b> · 提交时间：{{ fmt(result.createdAt) }}</p>
          <p class="muted">老师会按你留的手机号联系你，请保持电话畅通。</p>
          <div class="done-btns">
            <button class="btn ghost" @click="reset">再填一份</button>
          </div>
        </div>

        <el-form v-else :model="form" label-position="top" @submit.prevent>
          <h2 class="form-title">东方公考报名表</h2>
          <el-form-item label="真实姓名" required>
            <el-input v-model="form.realName" placeholder="请填写真实姓名" size="large" />
          </el-form-item>
          <el-form-item label="学号" required>
            <el-input v-model="form.studentNo" placeholder="如 20240001" size="large" />
          </el-form-item>
          <div class="row2">
            <el-form-item label="学院" required>
              <el-select v-model="form.college" style="width:100%" size="large" @change="onCollegeChange">
                <el-option v-for="c in collegeNames" :key="c" :label="c" :value="c" />
              </el-select>
            </el-form-item>
            <el-form-item label="专业" required>
              <el-select v-if="majorOptions.length" v-model="form.major" style="width:100%" size="large">
                <el-option v-for="m in majorOptions" :key="m" :label="m" :value="m" />
              </el-select>
              <el-input v-else v-model="form.major" placeholder="请填写专业名称" size="large" />
            </el-form-item>
          </div>
          <div class="row2">
            <el-form-item label="年级" required>
              <el-select v-model="form.grade" style="width:100%" size="large">
                <el-option v-for="g in grades" :key="g" :label="g" :value="g" />
              </el-select>
            </el-form-item>
            <el-form-item label="班级" required>
              <el-input v-model="form.className" placeholder="如 计科3班" size="large" />
            </el-form-item>
          </div>
          <div class="row2">
            <el-form-item label="手机号" required>
              <el-input v-model="form.phone" maxlength="11" placeholder="11 位手机号" size="large" />
            </el-form-item>
            <el-form-item label="意向方向" required>
              <el-select v-model="form.targetPost" style="width:100%" size="large">
                <el-option v-for="p in posts" :key="p" :label="p" :value="p" />
              </el-select>
            </el-form-item>
          </div>
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="方便联系的时间、想报的班型等（选填）" />
          </el-form-item>
          <button class="btn solid submit" :disabled="submitting" @click="submit">
            {{ submitting ? '提交中…' : '提交报名' }}
          </button>
          <p class="tip">提交即表示同意校区老师通过所留手机号与你联系。</p>
        </el-form>
      </section>
    </main>

    <footer class="apply-foot">
      东方公考 · 杨林校区 ｜ 报名登记 · 行测刷题 ｜ Spring Boot + Vue 3 前后端分离
    </footer>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { publicApi } from '../api'

const posts = ['国考', '省考', '事业单位', '烟草', '选调生', '西部计划']
const grades = ['2026级', '2025级', '2024级', '2023级', '2022级']
const COLLEGE_MAJORS = {
  '信息工程学院': ['计算机科学与技术', '软件工程', '网络工程', '物联网工程', '数据科学与大数据技术', '电子信息工程'],
  '计算机学院': ['计算机科学与技术', '软件工程', '网络工程', '物联网工程', '人工智能', '数据科学与大数据技术'],
  '经济管理学院': ['经济学', '金融学', '会计学', '财务管理', '工商管理', '市场营销', '人力资源管理', '物流管理', '国际经济与贸易'],
  '法学院': ['法学', '社会工作'],
  '人文学院': ['汉语言文学', '新闻学', '广告学', '秘书学'],
  '外国语学院': ['英语', '泰语', '商务英语'],
  '艺术学院': ['视觉传达设计', '环境设计', '产品设计', '音乐学', '舞蹈学', '绘画'],
  '建筑工程学院': ['土木工程', '工程管理', '工程造价', '建筑学', '城乡规划'],
  '体育学院': ['社会体育指导与管理', '休闲体育'],
  '教育学院': ['学前教育', '小学教育', '教育技术学']
}
const collegeNames = Object.keys(COLLEGE_MAJORS).concat(['其他学院（手填专业）'])
const majorOptions = computed(() => COLLEGE_MAJORS[form.college] || [])
const onCollegeChange = () => { form.major = majorOptions.value[0] || '' }
const submitting = ref(false)
const done = ref(false)
const result = ref({})

const blank = {
  realName: '', studentNo: '', college: '信息工程学院', major: '计算机科学与技术',
  grade: '2024级', className: '计科3班', phone: '', targetPost: '国考', remark: ''
}
const form = reactive({ ...blank })

const fmt = (v) => (v ? String(v).replace('T', ' ').slice(0, 16) : '')

const reset = () => {
  Object.assign(form, blank)
  done.value = false
  result.value = {}
}

const submit = async () => {
  const required = [
    ['realName', '请填写真实姓名'], ['studentNo', '请填写学号'],
    ['college', '请填写学院'], ['major', '请填写专业'],
    ['grade', '请填写年级'], ['className', '请填写班级'],
    ['phone', '请填写手机号'], ['targetPost', '请选择意向方向']
  ]
  for (const [k, msg] of required) {
    if (!String(form[k] || '').trim()) return ElMessage.warning(msg)
  }
  if (!/^1[3-9]\d{9}$/.test(form.phone.trim())) return ElMessage.warning('手机号格式不正确')
  submitting.value = true
  try {
    const res = await publicApi.apply({ ...form, phone: form.phone.trim() })
    result.value = res.data || {}
    done.value = true
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.apply-wrap { min-height: 100vh; background: var(--bg); display: flex; flex-direction: column; }
.apply-top {
  display: flex; align-items: center; justify-content: space-between;
  max-width: 1080px; width: 100%; margin: 0 auto; padding: 18px 24px;
}
.brand { display: flex; align-items: center; gap: 10px; }
.brand-mark {
  width: 36px; height: 36px; border-radius: 10px; display: grid; place-items: center;
  background: var(--brand); color: #fffdf8; font-family: var(--serif); font-weight: 700;
  box-shadow: 0 8px 18px rgba(224, 74, 32, .22);
}
.brand-text { font-family: var(--serif); font-size: 18px; font-weight: 700; }
.brand-sub { font-size: 11px; color: var(--muted); letter-spacing: .08em; }
.to-login { font-size: 13px; color: var(--muted); }
.to-login:hover { color: var(--brand); }

.apply-main {
  flex: 1; max-width: 1080px; width: 100%; margin: 0 auto; padding: 12px 24px 48px;
  display: grid; grid-template-columns: 1fr 460px; gap: 40px; align-items: start;
}
.eyebrow { font-size: 11px; letter-spacing: .2em; color: var(--brand-deep); opacity: .78; margin-bottom: 16px; }
.intro h1 {
  font-family: var(--serif); font-size: 44px; line-height: 1.2; margin: 0 0 18px; font-weight: 800;
}
.intro h1 span { color: var(--brand); font-size: 26px; display: inline-block; margin-top: 8px; }
.intro p { color: var(--ink-soft); font-size: 14px; line-height: 2; max-width: 460px; }
.intro ul { margin: 22px 0 0; padding-left: 18px; color: var(--ink-soft); font-size: 13px; line-height: 2; }

.form-card {
  background: var(--paper); border: 1px solid var(--line); border-radius: 20px;
  padding: 26px 26px 30px; box-shadow: 0 18px 40px rgba(46, 33, 20, .06);
}
.form-title { font-family: var(--serif); font-size: 21px; margin: 0 0 18px; text-align: center; }
.row2 { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.btn {
  border: 1px solid transparent; border-radius: 999px; cursor: pointer; font-family: inherit;
  padding: 12px 26px; font-size: 15px; transition: .18s;
}
.btn.solid { background: var(--brand); color: #fffdf8; box-shadow: 0 10px 22px rgba(224, 74, 32, .24); }
.btn.solid:hover { background: var(--brand-deep); }
.btn.solid:disabled { opacity: .7; cursor: default; }
.btn.ghost { background: transparent; border-color: var(--line-strong); color: var(--ink); }
.btn.ghost:hover { border-color: var(--brand); color: var(--brand-deep); }
.submit { width: 100%; margin-top: 6px; }
.tip { color: var(--muted); font-size: 12px; text-align: center; margin-top: 12px; }

.done { text-align: center; padding: 20px 0 10px; }
.done-icon {
  width: 54px; height: 54px; border-radius: 50%; margin: 0 auto 14px;
  display: grid; place-items: center; background: #e6f1ee; color: var(--accent); font-size: 26px;
}
.done h2 { font-family: var(--serif); font-size: 22px; margin: 0 0 12px; }
.done p { color: var(--ink-soft); font-size: 14px; line-height: 1.9; margin: 4px 0; }
.done .muted { color: var(--muted); font-size: 12.5px; margin-top: 10px; }
.done-btns { margin-top: 20px; }

.apply-foot { text-align: center; color: var(--muted); font-size: 12px; padding: 8px 24px 30px; }

@media (max-width: 960px) {
  .apply-main { grid-template-columns: 1fr; gap: 22px; padding: 8px 16px 36px; }
  .intro h1 { font-size: 32px; }
  .intro h1 span { font-size: 21px; }
  .form-card { padding: 20px 16px 24px; }
  .row2 { grid-template-columns: 1fr; gap: 0; }
}
/* responsive-3end */
@media (max-width: 600px) {
  .apply-main { padding: 6px 12px 26px; gap: 16px; }
  .intro h1 { font-size: 26px; }
  .intro h1 span { font-size: 18px; }
  .form-card { padding: 16px 12px 20px; }
  .foot { padding: 6px 12px 20px; }
}
</style>
