<template>
  <div class="drill">
    <!-- 蓝色头部：问候 + 今日练习 + 两个主按钮 + PK -->
    <section class="hero-card">
      <div class="hero-greet">
        <span class="hello">{{ hello }}</span>
        <div class="hello-sub">坚持每天练一点，行测就稳了</div>
        <div class="nick">{{ user.nickname || '考生' }}</div>
      </div>
      <div class="streak">
        <b>{{ streakDays }}</b>
        <span>连续 {{ streakDays }} 天</span>
      </div>

      <div class="today-card">
        <div class="today-left">
          <div class="t-label">今日练习</div>
          <div class="t-num">{{ stats.today || 0 }} <small>题</small></div>
          <div class="t-sub">正确率 {{ stats.todayAccuracy || 0 }}% · 累计 {{ stats.total || 0 }} 题</div>
        </div>
        <div class="ring">
          <svg viewBox="0 0 64 64">
            <circle cx="32" cy="32" r="27" fill="none" stroke="rgba(255,255,255,.28)" stroke-width="5" />
            <circle cx="32" cy="32" r="27" fill="none" stroke="#fff" stroke-width="5" stroke-linecap="round"
                    :stroke-dasharray="ringLen" :stroke-dashoffset="ringOffset" transform="rotate(-90 32 32)" />
          </svg>
          <span>{{ Math.round(stats.todayAccuracy || 0) }}<i>%</i></span>
        </div>
      </div>

      <div class="hero-btns">
        <button class="hb solid" :disabled="quizLoading" @click="continueQuiz">继续刷题</button>
        <button class="hb ghost" :disabled="quizLoading" @click="startQuiz(null, null, 10, true)">模拟考试</button>
      </div>
      <div class="pk-row">
        <button class="pk-btn" @click="pkVisible = true">⚔️ 多人对战 PK（3~5 人）</button>
      </div>
    </section>

    <!-- 答题区 -->
    <section v-if="queue.length" class="quiz-card">
      <div class="quiz-head">
        <el-tag effect="plain">{{ activeLabel }}</el-tag>
        <span class="progress">第 {{ idx + 1 }} / {{ queue.length }} 题</span>
        <span class="score">本组答对 {{ correctCount }} 题</span>
      </div>
      <el-progress :percentage="Math.round(((idx + 1) / queue.length) * 100)" :show-text="false" style="margin:10px 0 16px" />
      <h3 class="stem">{{ current.stem }}</h3>
      <img v-if="current.image" class="q-img" :src="current.image" alt="题目图形" />
      <div class="options">
        <div v-for="opt in options" :key="opt.key" class="option" :class="optionClass(opt.key)" @click="choose(opt.key)">
          <span class="key">{{ opt.key }}</span>
          <span class="text">{{ opt.text }}</span>
        </div>
      </div>
      <div v-if="feedback" class="feedback" :class="feedback.correct ? 'ok' : 'no'">
        <b>{{ feedback.correct ? '回答正确' : '回答错误' }}</b>
        <span>正确答案：{{ feedback.answer }}</span>
        <p v-if="feedback.analysis">{{ feedback.analysis }}</p>
      </div>
      <div class="quiz-actions">
        <el-button plain @click="finish">结束本组</el-button>
        <el-button type="primary" :disabled="!feedback" @click="next">下一题</el-button>
      </div>
    </section>

    <section v-if="finished" class="quiz-card result-card">
      <div class="result-emoji">🎉</div>
      <h3>本组完成</h3>
      <p class="result-line">共 {{ lastCount }} 题，答对 <b>{{ correctCount }}</b> 题，正确率 <b>{{ lastAccuracy }}%</b></p>
      <el-button type="primary" @click="startQuiz(null)">再来一组</el-button>
    </section>

    <!-- 五大模块 + 小板块 -->
    <section class="module-sec">
      <div class="sec-head">
        <h2>行测五大模块</h2>
        <span class="all-link" @click="startQuiz(null)">全部题库 ›</span>
      </div>
      <div class="module-grid">
        <div v-for="m in modules" :key="m.category" class="module-card">
          <div class="m-main" @click="toggle(m.category)">
            <div class="m-icon" :class="iconClass(m.category)">{{ m.category.slice(0, 1) }}</div>
            <div class="m-body">
              <div class="m-name">{{ m.category }}</div>
              <div class="m-desc">{{ descOf(m.category) }}</div>
              <div class="m-bar"><span :style="{ width: pct(m) + '%' }"></span></div>
              <div class="m-foot">
                <span>{{ m.answered }}/{{ m.total }}</span>
                <span>正确率 {{ m.accuracy === null || m.accuracy === undefined ? '—' : m.accuracy + '%' }}</span>
              </div>
            </div>
            <span class="m-arrow" :class="{ open: openCat === m.category }">›</span>
          </div>

          <div v-if="openCat === m.category" class="sub-list">
            <span class="sub-title">小板块（{{ (m.children || []).length }}）</span>
            <div class="sub-grid">
              <span v-for="c in m.children" :key="c.sub" class="sub-chip" @click="startQuiz(m.category, c.sub)">
                {{ c.sub }}
                <i>{{ c.answered }}/{{ c.total }}</i>
              </span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <el-dialog v-model="pkVisible" title="多人对战 PK（3~5 人）" width="400px">
      <p class="pk-tip">创建房间后把 6 位房间号发给同学；2~5 人入房后由房主点「开始对战」。所有人同一组 10 道题，按答对题数排名。</p>
      <div class="pk-create-row">
        <span class="pk-lbl">房间人数</span>
        <el-select v-model="maxPlayers" style="width:110px">
          <el-option v-for="n in [3, 4, 5]" :key="n" :label="`${n} 人房`" :value="n" />
        </el-select>
        <el-button type="primary" :loading="pkLoading" @click="createRoom">创建房间</el-button>
      </div>
      <div class="pk-join">
        <el-input v-model="joinCode" maxlength="6" placeholder="输入 6 位房间号" />
        <el-button plain :loading="pkLoading" @click="joinRoom">加入</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { pkApi, practiceApi } from '../api'

const router = useRouter()
const user = JSON.parse(localStorage.getItem('gk_user') || '{}')

const stats = ref({})
const modules = ref([])
const queue = ref([])
const idx = ref(0)
const correctCount = ref(0)
const feedback = ref(null)
const finished = ref(false)
const startedAt = ref(0)
const lastCount = ref(0)
const lastAccuracy = ref(0)

const openCat = ref('')
const quizLoading = ref(false)
const lastPick = ref({ category: null, sub: null })
const activeLabel = ref('')
const pkVisible = ref(false)
const pkLoading = ref(false)
const joinCode = ref('')
const maxPlayers = ref(5)

const hello = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了，早点休息'
  if (h < 11) return '早上好，今天也要稳稳进步'
  if (h < 14) return '中午好，抽十分钟练几题'
  if (h < 18) return '下午好，今天也要稳稳进步'
  return '晚上好，今天也要稳稳进步'
})
const streakDays = computed(() => (stats.value.trend7Days || []).filter((d) => Number(d.total) > 0).length)
const ringLen = 2 * Math.PI * 27
const ringOffset = computed(() => ringLen * (1 - Math.min(1, (stats.value.todayAccuracy || 0) / 100)))
const current = computed(() => queue.value[idx.value] || {})
const options = computed(() => {
  const q = current.value
  if (!q || !q.stem) return []
  const list = [
    { key: 'A', text: q.optionA },
    { key: 'B', text: q.optionB },
    { key: 'C', text: q.optionC },
    { key: 'D', text: q.optionD }
  ]
  const filled = list.filter((o) => o.text && o.text.trim())
  if (filled.length) return filled
  // 图形推理题：选项在图里，给出四个可点的图形按钮
  if (q.image) return ['A', 'B', 'C', 'D'].map((k) => ({ key: k, text: `图 ${k}` }))
  return []
})

const continueQuiz = () => {
  const { category, sub } = lastPick.value
  startQuiz(category, sub)
}
const toggle = (cat) => { openCat.value = openCat.value === cat ? '' : cat }
const descOf = (c) =>
  ({
    常识判断: '政治 · 法律 · 经济 · 科技 · 人文',
    言语理解: '逻辑填空 · 片段阅读 · 语句表达',
    数量关系: '工程 · 行程 · 利润 · 排列组合',
    判断推理: '类比 · 定义 · 逻辑判断',
    资料分析: '增长率 · 比重 · 平均数 · 综合分析'
  }[c] || '专项练习 · 随机组卷')
const iconClass = (c) =>
  ({ 常识判断: 'purple', 言语理解: 'blue', 数量关系: 'orange', 判断推理: 'teal', 资料分析: 'green' }[c] || 'blue')
const pct = (m) => (m.total ? Math.min(100, Math.round((m.answered / m.total) * 100)) : 0)

const loadStats = async () => {
  try {
    stats.value = (await practiceApi.stats()).data || {}
  } catch (e) {
    stats.value = {}
  }
}
const loadModules = async () => {
  try {
    modules.value = (await practiceApi.modules()).data || []
  } catch (e) {
    modules.value = []
  }
}

const startQuiz = async (category, sub = null, limit = 5, timed = false) => {
  if (quizLoading.value) return
  quizLoading.value = true
  try {
    const res = await practiceApi.questions({ category: category || undefined, sub: sub || undefined, limit })
    const list = res.data || []
    if (!list.length) {
      ElMessage.warning(sub ? `「${sub}」暂时没有题目` : '该模块暂无题目')
      return
    }
    lastPick.value = { category, sub }
    queue.value = list
    idx.value = 0
    correctCount.value = 0
    feedback.value = null
    finished.value = false
    startedAt.value = Date.now()
    activeLabel.value = [category, sub].filter(Boolean).join(' · ') || '全部题库'
    if (timed) ElMessage.info(`模拟考试开始：${list.length} 题，请连续作答`)
    await nextTick()
    document.querySelector('.quiz-card')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
  } catch (e) {
    ElMessage.error(e?.message || '组卷失败，请稍后重试')
  } finally {
    quizLoading.value = false
  }
}

const optionClass = (key) => {
  if (!feedback.value) return ''
  if (key === feedback.value.answer) return 'right'
  if (key === feedback.value.chosen) return 'wrong'
  return 'disabled'
}

const choose = async (key) => {
  if (feedback.value) return
  const q = current.value
  const costMs = Date.now() - startedAt.value
  const res = await practiceApi.answer({ questionId: q.id, chosen: key, costMs })
  const r = res.data || {}
  feedback.value = { correct: !!r.correct, answer: r.answer, analysis: r.analysis, chosen: key }
  if (r.correct) correctCount.value += 1
  loadStats()
  if (r.correct) setTimeout(() => next(), 1200)
}

const next = () => {
  if (idx.value + 1 >= queue.value.length) return finish()
  idx.value += 1
  feedback.value = null
  startedAt.value = Date.now()
}

const finish = () => {
  lastCount.value = queue.value.length
  lastAccuracy.value = queue.value.length ? Math.round((correctCount.value / queue.value.length) * 100) : 0
  finished.value = true
  queue.value = []
  feedback.value = null
  loadStats()
  loadModules()
}

const createRoom = async () => {
  pkLoading.value = true
  try {
    const res = await pkApi.create(maxPlayers.value)
    const code = res.data?.code
    pkVisible.value = false
    router.push(`/pk/${code}`)
  } finally {
    pkLoading.value = false
  }
}

const joinRoom = async () => {
  if (!/^\d{6}$/.test(joinCode.value)) return ElMessage.warning('请输入 6 位房间号')
  pkLoading.value = true
  try {
    await pkApi.join(joinCode.value)
    pkVisible.value = false
    router.push(`/pk/${joinCode.value}`)
  } finally {
    pkLoading.value = false
  }
}

onMounted(() => {
  loadStats()
  loadModules()
})
</script>

<style scoped>
.drill { display: flex; flex-direction: column; gap: 18px; }

.hero-card {
  position: relative; border-radius: 22px; padding: 22px 20px 18px; color: #fff;
  background: linear-gradient(160deg, #3b8cf7 0%, #2f7bf0 55%, #2b6ee0 100%);
  box-shadow: 0 18px 38px rgba(47, 123, 240, .26); overflow: hidden;
}
.hero-card:after {
  content: ''; position: absolute; right: -60px; top: -50px; width: 220px; height: 220px;
  border-radius: 50%; background: rgba(255, 255, 255, .10);
}
.hero-greet { position: relative; z-index: 1; }
.hello { font-size: 13px; opacity: .92; }
.hello-sub { font-size: 11.5px; opacity: .7; margin-top: 2px; }
.nick { font-family: var(--serif); font-size: 27px; font-weight: 700; margin-top: 6px; letter-spacing: .01em; }
.streak {
  position: absolute; right: 18px; top: 18px; z-index: 1;
  background: rgba(255, 255, 255, .18); border: 1px solid rgba(255, 255, 255, .28);
  border-radius: 999px; padding: 5px 12px; font-size: 11.5px; opacity: .95;
}
.streak b { font-size: 13px; margin-right: 3px; }

.today-card {
  position: relative; z-index: 1; margin-top: 16px;
  background: rgba(255, 255, 255, .16); border: 1px solid rgba(255, 255, 255, .22);
  border-radius: 18px; padding: 16px 18px; display: flex; align-items: center; justify-content: space-between; gap: 12px;
}
.t-label { font-size: 12.5px; opacity: .9; }
.t-num { font-family: var(--serif); font-size: 34px; font-weight: 700; line-height: 1.15; }
.t-num small { font-size: 13px; font-family: var(--sans); opacity: .85; margin-left: 4px; }
.t-sub { font-size: 11.5px; opacity: .82; }
.ring { position: relative; width: 68px; height: 68px; flex: none; }
.ring svg { width: 68px; height: 68px; }
.ring span { position: absolute; inset: 0; display: grid; place-items: center; font-size: 15px; font-weight: 700; }
.ring span i { font-style: normal; font-size: 10px; margin-left: 1px; }

.hero-btns { position: relative; z-index: 1; display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-top: 14px; }
.hb { border-radius: 14px; padding: 13px 0; font-size: 15px; font-family: inherit; cursor: pointer; border: 1px solid transparent; transition: .18s; }
.hb.solid { background: #fff; color: #2f7bf0; font-weight: 600; }
.hb.solid:hover { transform: translateY(-1px); }
.hb.ghost { background: rgba(255, 255, 255, .16); color: #fff; border-color: rgba(255, 255, 255, .5); }
.hb.ghost:hover { background: rgba(255, 255, 255, .26); }
.pk-row { position: relative; z-index: 1; margin-top: 10px; }
.pk-btn {
  width: 100%; border-radius: 14px; padding: 11px 0; font-size: 14px; cursor: pointer; font-family: inherit;
  background: rgba(255, 255, 255, .12); color: #fff; border: 1px dashed rgba(255, 255, 255, .55);
}
.pk-btn:hover { background: rgba(255, 255, 255, .22); }

.quiz-card { background: var(--paper); border: 1px solid var(--line); border-radius: 20px; padding: 20px; box-shadow: var(--shadow-sm); }
.quiz-head { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
.progress, .score { margin-left: auto; color: var(--muted); font-size: 12.5px; }
.score { margin-left: 12px; }
.stem { font-size: 16px; line-height: 1.75; margin: 0 0 14px; }
.q-img { display: block; width: 100%; max-width: 620px; margin: 0 auto 16px; border-radius: 12px; border: 1px solid var(--line); background: #fff; }
.options { display: flex; flex-direction: column; gap: 10px; }
.option { display: flex; gap: 12px; align-items: flex-start; border: 1px solid var(--line); border-radius: 14px; padding: 12px 14px; cursor: pointer; transition: .15s; background: #fffefa; }
.option:hover { border-color: var(--brand); }
.option .key { width: 24px; height: 24px; border-radius: 50%; background: var(--brand-soft); color: var(--brand-deep); display: flex; align-items: center; justify-content: center; font-weight: 700; flex: none; }
.option.right { border-color: #12a06a; background: #effaf4; }
.option.right .key { background: #12a06a; color: #fff; }
.option.wrong { border-color: #e04747; background: #fdf1f1; }
.option.wrong .key { background: #e04747; color: #fff; }
.option.disabled { opacity: .72; }
.feedback { margin-top: 14px; border-radius: 12px; padding: 12px 14px; font-size: 13px; }
.feedback.ok { background: #effaf4; border: 1px solid #cfe9db; color: #1f6b4a; }
.feedback.no { background: #fdf1f1; border: 1px solid #f3d2d2; color: #a03030; }
.feedback b { margin-right: 10px; }
.feedback p { margin: 6px 0 0; color: var(--ink-soft); line-height: 1.75; }
.quiz-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 16px; }
.result-card { text-align: center; }
.result-emoji { font-size: 34px; }
.result-line { color: var(--ink-soft); font-size: 14px; margin: 8px 0 16px; }

.module-sec { background: var(--paper); border: 1px solid var(--line); border-radius: 20px; padding: 20px; box-shadow: var(--shadow-sm); }
.sec-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 14px; }
.sec-head h2 { font-family: var(--serif); font-size: 19px; margin: 0; }
.all-link { font-size: 12.5px; color: var(--muted); cursor: pointer; }
.all-link:hover { color: var(--brand); }
.module-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.module-card { background: #fff; border: 1px solid var(--line); border-radius: 16px; padding: 14px; transition: .18s; }
.module-card:hover { box-shadow: var(--shadow-sm); border-color: var(--line-strong); }
.m-main { display: flex; gap: 12px; align-items: flex-start; cursor: pointer; }
.m-body { flex: 1; min-width: 0; }
.m-arrow { color: var(--muted); font-size: 18px; line-height: 1; transition: transform .2s; margin-top: 8px; }
.m-arrow.open { transform: rotate(90deg); color: var(--brand); }
.sub-list { margin-top: 12px; border-top: 1px dashed var(--line); padding-top: 10px; }
.sub-title { font-size: 11.5px; color: var(--muted); }
.sub-grid { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 8px; }
.sub-chip {
  display: inline-flex; align-items: center; gap: 6px; font-size: 12.5px; color: var(--ink-soft);
  background: var(--paper-alt, #f7f4ec); border: 1px solid var(--line); border-radius: 999px;
  padding: 5px 11px; cursor: pointer; transition: .15s;
}
.sub-chip:hover { border-color: var(--brand); color: var(--brand-deep); background: #fff; }
.sub-chip i { font-style: normal; font-size: 11px; color: var(--muted); }
.m-icon { width: 34px; height: 34px; border-radius: 10px; display: grid; place-items: center; color: #fff; font-family: var(--serif); font-size: 16px; font-weight: 700; }
.m-icon.purple { background: linear-gradient(135deg, #8b6ff0, #6f52e0); }
.m-icon.blue { background: linear-gradient(135deg, #56a8f5, #2f7bf0); }
.m-icon.orange { background: linear-gradient(135deg, #f5b74a, #e89314); }
.m-icon.teal { background: linear-gradient(135deg, #43c6ac, #17a58e); }
.m-icon.green { background: linear-gradient(135deg, #7dbf5f, #4f9a35); }
.m-name { font-family: var(--serif); font-size: 16px; margin: 10px 0 3px; }
.m-desc { font-size: 11.5px; color: var(--muted); line-height: 1.6; min-height: 32px; }
.m-bar { height: 4px; border-radius: 999px; background: #f0ece2; overflow: hidden; margin: 8px 0 6px; }
.m-bar span { display: block; height: 100%; border-radius: 999px; background: var(--brand); }
.m-foot { display: flex; justify-content: space-between; font-size: 11.5px; color: var(--muted); }

.pk-tip { color: var(--muted); font-size: 12.5px; line-height: 1.8; margin: 0 0 14px; }
.pk-create-row { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.pk-lbl { font-size: 13px; color: var(--ink-soft); }
.pk-join { display: flex; gap: 8px; }

@media (max-width: 600px) {
  .hero-card { padding: 18px 16px 16px; border-radius: 18px; }
  .nick { font-size: 23px; }
  .t-num { font-size: 30px; }
  .ring, .ring svg { width: 60px; height: 60px; }
  .module-grid { grid-template-columns: 1fr; }
  .module-sec, .quiz-card { padding: 16px; }
}
</style>



