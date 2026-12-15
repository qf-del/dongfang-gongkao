<template>
  <div>
    <div class="page-card">
      <h3 class="page-title">刷题训练</h3>
      <p class="page-sub">选择模块与难度开始组卷；答对 1.2 秒后自动进入下一题，答错需手动点「下一题」。</p>
      <div class="toolbar">
        <el-select v-model="query.category" placeholder="全部模块" clearable style="width:160px">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
        </el-select>
        <el-select v-model="query.difficulty" placeholder="全部难度" clearable style="width:140px">
          <el-option label="简单" :value="1" />
          <el-option label="中等" :value="2" />
          <el-option label="困难" :value="3" />
        </el-select>
        <el-select v-model="query.limit" style="width:140px">
          <el-option v-for="n in [5, 10, 15, 20]" :key="n" :label="`每次 ${n} 题`" :value="n" />
        </el-select>
        <el-button type="primary" :loading="loading" @click="start">开始 / 换一组</el-button>
      </div>
    </div>

    <div v-if="queue.length" class="page-card">
      <div class="quiz-head">
        <el-tag effect="plain">{{ current.category }}</el-tag>
        <el-tag type="info" effect="plain">{{ difficultyText(current.difficulty) }}</el-tag>
        <span class="progress">第 {{ idx + 1 }} / {{ queue.length }} 题</span>
        <span class="score">本组已答对 {{ correctCount }} 题</span>
      </div>
      <el-progress :percentage="Math.round(((idx + 1) / queue.length) * 100)" :show-text="false" style="margin:12px 0 18px" />
      <h3 class="stem">{{ current.stem }}</h3>
      <div class="options">
        <div v-for="opt in options" :key="opt.key"
             class="option"
             :class="optionClass(opt.key)"
             @click="choose(opt.key)">
          <span class="key">{{ opt.key }}</span>
          <span class="text">{{ opt.text }}</span>
        </div>
      </div>

      <el-alert v-if="result" :type="result.correct ? 'success' : 'error'" :closable="false" show-icon
                style="margin:16px 0">
        <template #title>
          {{ result.correct ? '回答正确' : `回答错误，正确答案是 ${result.answer}` }}
        </template>
        <div style="line-height:1.7">{{ result.analysis || '暂无解析' }}</div>
      </el-alert>

      <div class="quiz-actions">
        <el-button plain @click="finish">结束本组</el-button>
        <el-button type="primary" :disabled="!result" @click="next">
          {{ idx === queue.length - 1 ? '查看结果' : '下一题' }}
        </el-button>
      </div>
    </div>

    <div v-if="finished" class="page-card result-card">
      <h3 class="page-title">本组完成</h3>
      <p class="page-sub">共 {{ queue.length }} 题，答对 {{ correctCount }} 题，正确率 {{ rate }}%</p>
      <el-button type="primary" @click="start">再来一组</el-button>
      <el-button @click="$router.push('/wrong-book')">去错题本复习</el-button>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { practiceApi } from '../api'

const categories = ['言语理解', '数量关系', '判断推理', '资料分析', '常识判断']
const query = reactive({ category: '', difficulty: null, limit: 5 })
const queue = ref([])
const idx = ref(0)
const result = ref(null)
const picked = ref('')
const loading = ref(false)
const finished = ref(false)
const correctCount = ref(0)
const startedAt = ref(Date.now())
let autoTimer = null

const current = computed(() => queue.value[idx.value] || {})
const rate = computed(() => queue.value.length ? Math.round((correctCount.value / queue.value.length) * 100) : 0)
const options = computed(() => {
  const q = current.value
  if (!q.id) return []
  return [
    { key: 'A', text: q.optionA },
    { key: 'B', text: q.optionB },
    { key: 'C', text: q.optionC },
    { key: 'D', text: q.optionD }
  ]
})

const difficultyText = (d) => ({ 1: '简单', 2: '中等', 3: '困难' }[d] || '未标注')

const start = async () => {
  clearTimeout(autoTimer)
  loading.value = true
  finished.value = false
  try {
    const res = await practiceApi.questions({
      category: query.category || undefined,
      difficulty: query.difficulty || undefined,
      limit: query.limit
    })
    queue.value = res.data || []
    idx.value = 0
    result.value = null
    picked.value = ''
    correctCount.value = 0
    startedAt.value = Date.now()
  } finally {
    loading.value = false
  }
}

const choose = async (key) => {
  if (result.value) return
  picked.value = key
  const q = current.value
  const res = await practiceApi.answer({
    questionId: q.id,
    chosen: key,
    costMs: Date.now() - startedAt.value
  })
  result.value = res.data
  if (res.data.correct) {
    correctCount.value += 1
    // 答对：1.2 秒后自动进入下一题；最后一题不自动跳，交由用户查看结果
    if (idx.value < queue.value.length - 1) {
      clearTimeout(autoTimer)
      autoTimer = setTimeout(() => next(), 1200)
    }
  }
  // 答错：停留在原题，等用户手动点「下一题」
}

const next = () => {
  clearTimeout(autoTimer)
  if (idx.value >= queue.value.length - 1) {
    finish()
    return
  }
  idx.value += 1
  result.value = null
  picked.value = ''
  startedAt.value = Date.now()
}

const finish = () => {
  clearTimeout(autoTimer)
  finished.value = true
  queue.value = []
  ElMessage.success(`本组结束，答对 ${correctCount.value} 题`)
}

// 选项配色：正确项绿色；用户选错的那一项红色
const optionClass = (key) => {
  if (!result.value) return ''
  if (result.value.answer === key) return 'right'
  if (picked.value === key) return 'wrong'
  return 'disabled'
}

onBeforeUnmount(() => clearTimeout(autoTimer))
</script>

<style scoped>
.quiz-head { display: flex; align-items: center; gap: 10px; }
.progress, .score { margin-left: auto; color: #6b7280; font-size: 13px; }
.score { margin-left: 12px; }
.stem { font-size: 17px; line-height: 1.7; margin: 0 0 16px; }
.options { display: flex; flex-direction: column; gap: 10px; }
.option {
  display: flex; gap: 12px; align-items: flex-start;
  border: 1px solid #e3e8f2; border-radius: 10px; padding: 12px 14px;
  cursor: pointer; transition: all .15s;
}
.option:hover { border-color: #7fa6ff; background: #f7faff; }
.option .key {
  width: 24px; height: 24px; border-radius: 50%; background: #eef2fb; color: #2f6fed;
  display: flex; align-items: center; justify-content: center; font-weight: 700; flex: none;
}
.option.right { border-color: #12a06a; background: #effaf4; }
.option.right .key { background: #12a06a; color: #fff; }
.option.wrong { border-color: #e04747; background: #fdf1f1; }
.option.wrong .key { background: #e04747; color: #fff; }
.option.disabled { opacity: .72; }
.quiz-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 18px; }
.result-card { text-align: center; }
/* responsive-3end */
@media (max-width: 767px) {
  .quiz-head { flex-wrap: wrap; gap: 6px; }
  .progress, .score { margin-left: 0; font-size: 12px; }
  .score { margin-left: 10px; }
  .stem { font-size: 15.5px; margin-bottom: 12px; }
  .option { padding: 10px 12px; gap: 10px; }
  .option .key { width: 22px; height: 22px; font-size: 12.5px; }
  .quiz-actions { gap: 8px; margin-top: 14px; }
}
</style>
