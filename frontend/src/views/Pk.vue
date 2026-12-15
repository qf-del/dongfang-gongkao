<template>
  <div class="pk-page">
    <section class="pk-head">
      <div class="pk-head-top">
        <span class="room">房间 {{ code }}</span>
        <span class="status">{{ statusText }} · {{ room.playerCount || 0 }}/{{ room.maxPlayers || 5 }} 人</span>
      </div>

      <div class="board">
        <div v-for="p in room.players || []" :key="p.name + p.rank" class="board-row" :class="{ me: p.me }">
          <span class="rank" :class="'r' + p.rank">{{ p.rank }}</span>
          <span class="who">{{ p.name }}<i v-if="p.me">（我）</i></span>
          <span class="prog">{{ p.idx }}/{{ room.total || 10 }}{{ p.finished ? ' ✓' : '' }}</span>
          <span class="score">{{ p.score }}</span>
        </div>
      </div>
    </section>

    <section v-if="room.status === 'WAITING'" class="panel waiting">
      <div class="wait-emoji">⏳</div>
      <h3>{{ room.owner ? '房间已创建，等人齐后开始' : '已进入房间，等待房主开始' }}</h3>
      <p class="code-big">{{ code }}</p>
      <p class="tip">把房间号发给 2~4 位同学，对方在「刷题 → 多人对战 PK」里输入房间号加入。当前 {{ room.playerCount }} 人，房满 {{ room.maxPlayers }} 人。</p>
      <div class="wait-actions">
        <el-button plain @click="copyCode">复制房间号</el-button>
        <el-button plain @click="copyLink">复制邀请链接</el-button>
        <el-button v-if="room.owner" type="primary" :loading="acting" @click="startGame">开始对战</el-button>
        <el-button v-else plain @click="$router.push('/practice')">返回刷题</el-button>
      </div>
      <p v-if="room.owner && (room.playerCount || 0) < 2" class="tip small">至少 2 人才能开始</p>
    </section>

    <section v-else-if="room.myFinished && allDone" class="panel result">
      <div class="result-emoji">{{ result.emoji }}</div>
      <h3>{{ result.title }}</h3>
      <p class="result-line">我答对 <b>{{ room.myScore }}</b> / {{ room.total }} 题，排名第 <b>{{ myRank }}</b></p>
      <div class="wait-actions">
        <el-button plain @click="$router.push('/practice')">返回刷题</el-button>
        <el-button type="primary" @click="reload">看看最新排名</el-button>
      </div>
    </section>

    <section v-else-if="room.myFinished" class="panel waiting">
      <div class="wait-emoji">✅</div>
      <h3>你已答完，等其他人</h3>
      <p class="tip">还有 {{ waitingCount }} 位选手在作答，页面会自动刷新排名。</p>
    </section>

    <section v-else-if="room.question" class="panel quiz">
      <div class="q-head">
        <el-tag effect="plain">{{ room.question.category }}</el-tag>
        <span class="q-idx">第 {{ (room.myIdx || 0) + 1 }} / {{ room.total }} 题</span>
        <span class="opp-hint">领先者 {{ leaderText }}</span>
      </div>
      <h3 class="stem">{{ room.question.stem }}</h3>
      <img v-if="room.question.image" class="q-img" :src="room.question.image" alt="题目图形" />
      <div class="options">
        <div v-for="opt in options" :key="opt.key" class="option" :class="optClass(opt.key)" @click="choose(opt.key)">
          <span class="key">{{ opt.key }}</span>
          <span class="text">{{ opt.text }}</span>
        </div>
      </div>
      <div v-if="feedback" class="feedback" :class="feedback.correct ? 'ok' : 'no'">
        <b>{{ feedback.correct ? '答对了 +1 分' : '答错了' }}</b>
        <span>正确答案：{{ feedback.answer }}</span>
      </div>
    </section>

    <p class="hint-line">同房间所有人同一组 10 道题，答对得 1 分；页面每 1.5 秒自动同步排名。</p>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { pkApi } from '../api'

const route = useRoute()
const code = computed(() => String(route.params.code || ''))
const room = ref({})
const feedback = ref(null)
const submitting = ref(false)
const acting = ref(false)
let timer = null

const options = computed(() => {
  const q = room.value.question || {}
  const list = [
    { key: 'A', text: q.optionA },
    { key: 'B', text: q.optionB },
    { key: 'C', text: q.optionC },
    { key: 'D', text: q.optionD }
  ]
  const filled = list.filter((o) => o.text && String(o.text).trim())
  if (filled.length) return filled
  // 图形推理题：选项在图里，给四个可点按钮
  if (q.image) return ['A', 'B', 'C', 'D'].map((k) => ({ key: k, text: `图 ${k}` }))
  return []
})

const statusText = computed(() =>
  room.value.status === 'WAITING' ? '等待开始' : room.value.status === 'FINISHED' ? '已结束' : '对战中'
)

const players = computed(() => room.value.players || [])
const allDone = computed(() => players.value.length > 0 && players.value.every((p) => p.finished))
const myRank = computed(() => players.value.find((p) => p.me)?.rank || '-')
const waitingCount = computed(() => players.value.filter((p) => !p.finished).length)
const leaderText = computed(() => {
  const top = players.value[0]
  return top ? `${top.name} ${top.score} 分` : '—'
})

const result = computed(() => {
  const rank = myRank.value
  if (rank === 1) return { emoji: '🏆', title: '你拿了第一！' }
  if (rank === 2) return { emoji: '🥈', title: '第二名，很稳' }
  if (rank === 3) return { emoji: '🥉', title: '第三名，继续冲' }
  return { emoji: '💪', title: '再来一局追上去' }
})

const optClass = (key) => {
  if (!feedback.value) return ''
  if (key === feedback.value.answer) return 'right'
  if (key === feedback.value.chosen) return 'wrong'
  return 'disabled'
}

const load = async () => {
  try {
    const res = await pkApi.state(code.value)
    room.value = res.data || {}
  } catch (e) {
    stop()
  }
}

const reload = async () => {
  await load()
}

const startGame = async () => {
  acting.value = true
  try {
    const res = await pkApi.start(code.value)
    room.value = res.data || {}
  } finally {
    acting.value = false
  }
}

const choose = async (key) => {
  if (submitting.value || feedback.value) return
  submitting.value = true
  try {
    const res = await pkApi.answer(code.value, { index: room.value.myIdx, chosen: key })
    const r = res.data || {}
    feedback.value = { correct: !!r.correct, answer: r.answer, chosen: key }
    setTimeout(async () => {
      feedback.value = null
      await load()
    }, 1000)
  } finally {
    submitting.value = false
  }
}

const copyCode = async () => {
  await navigator.clipboard.writeText(code.value).catch(() => {})
  ElMessage.success('房间号已复制')
}
const copyLink = async () => {
  await navigator.clipboard.writeText(location.href).catch(() => {})
  ElMessage.success('邀请链接已复制')
}

const stop = () => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

watch(() => code.value, () => load())

onMounted(async () => {
  await load()
  timer = setInterval(() => {
    if (room.value.status !== 'FINISHED') load()
  }, 1500)
})
onBeforeUnmount(stop)
</script>

<style scoped>
.pk-page { display: flex; flex-direction: column; gap: 18px; max-width: 720px; margin: 0 auto; }
.pk-head {
  border-radius: 22px; padding: 20px; color: #fff;
  background: linear-gradient(160deg, #5b6bf0 0%, #4a55e6 55%, #3b45d6 100%);
  box-shadow: 0 18px 38px rgba(74, 85, 230, .26);
}
.pk-head-top { display: flex; justify-content: space-between; font-size: 12.5px; opacity: .92; }
.board { margin-top: 14px; display: flex; flex-direction: column; gap: 8px; }
.board-row {
  display: flex; align-items: center; gap: 10px; padding: 9px 12px; border-radius: 12px;
  background: rgba(255, 255, 255, .13); border: 1px solid rgba(255, 255, 255, .16); font-size: 13px;
}
.board-row.me { background: rgba(255, 255, 255, .26); border-color: rgba(255, 255, 255, .5); }
.rank { width: 22px; height: 22px; border-radius: 50%; display: grid; place-items: center; font-size: 11.5px; font-weight: 700; background: rgba(255, 255, 255, .22); flex: none; }
.rank.r1 { background: #ffd666; color: #7a4a00; }
.rank.r2 { background: #e6ecf5; color: #4a5568; }
.rank.r3 { background: #f0c39a; color: #6b3d13; }
.who { flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.who i { font-style: normal; font-size: 11px; opacity: .8; }
.prog { font-size: 11.5px; opacity: .85; }
.score { font-family: var(--serif); font-size: 19px; font-weight: 700; min-width: 26px; text-align: right; }

.panel { background: var(--paper); border: 1px solid var(--line); border-radius: 20px; padding: 22px; box-shadow: var(--shadow-sm); text-align: center; }
.panel.quiz { text-align: left; }
.wait-emoji, .result-emoji { font-size: 36px; }
.panel h3 { font-family: var(--serif); margin: 8px 0; font-size: 18px; }
.code-big { font-family: var(--serif); font-size: 34px; letter-spacing: .18em; color: var(--brand-deep); margin: 6px 0 10px; }
.tip { color: var(--muted); font-size: 12.5px; line-height: 1.85; }
.tip.small { margin-top: 8px; font-size: 11.5px; }
.wait-actions { display: flex; gap: 10px; justify-content: center; flex-wrap: wrap; margin-top: 12px; }
.result-line { color: var(--ink-soft); font-size: 14px; margin: 6px 0 10px; }
.q-head { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; margin-bottom: 12px; }
.q-idx, .opp-hint { margin-left: auto; font-size: 12.5px; color: var(--muted); }
.opp-hint { margin-left: 12px; }
.stem { font-size: 16px; line-height: 1.75; margin: 0 0 14px; }
.q-img { display: block; width: 100%; max-width: 520px; margin: 0 auto 14px; border-radius: 12px; border: 1px solid var(--line); background: #fff; }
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
.hint-line { text-align: center; color: var(--muted); font-size: 12px; }

@media (max-width: 600px) {
  .pk-head { padding: 16px; border-radius: 18px; }
  .board-row { font-size: 12.5px; padding: 8px 10px; }
  .panel { padding: 16px; }
}
</style>

