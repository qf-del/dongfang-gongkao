<template>
  <div class="jobs">
    <div class="jobs-head">
      <div>
        <span class="eyebrow">POSITION SEARCH</span>
        <h2>国考岗位查询（2023—2027）</h2>
      </div>
      <p>数据来自国家公务员局历年度《招考简章》，五个年度共 {{ totalAll }} 个职位，原表可逐年下载。</p>
    </div>

    <div class="jobs-card">
      <div class="step"><b>1</b> 先选择年份（近五年）</div>
      <div class="years">
        <button v-for="y in yearOptions" :key="y.name" type="button"
                :class="{ on: form.year === y.name }" @click="pickYear(y.name)">
          {{ y.name }} 年度<span>{{ y.value }}</span>
        </button>
      </div>

      <div class="step" :class="{ dim: !form.year }"><b>2</b> 再按条件筛选（可不选，直接查全部）</div>
      <div class="filters">
        <label class="fld">
          <span>职位名称</span>
          <el-select v-model="form.keyword" filterable remote clearable allow-create default-first-option
                     :remote-method="(q) => loadOpt('post', q)" :loading="loadingOpt.post"
                     placeholder="选择职位，或直接输入" @change="search(1)" @focus="() => ensureOpt('post')">
            <el-option v-for="o in opt.post" :key="o.name" :label="o.name" :value="o.name">
              <span>{{ o.name }}</span>
              <span class="opt-num">{{ o.value }}</span>
            </el-option>
          </el-select>
        </label>
        <label class="fld">
          <span>部门名称</span>
          <el-select v-model="form.dept" filterable remote clearable allow-create default-first-option
                     :remote-method="(q) => loadOpt('dept', q)" :loading="loadingOpt.dept"
                     placeholder="选择部门，或直接输入" @change="search(1)" @focus="() => ensureOpt('dept')">
            <el-option v-for="o in opt.dept" :key="o.name" :label="o.name" :value="o.name">
              <span>{{ o.name }}</span>
              <span class="opt-num">{{ o.value }}</span>
            </el-option>
          </el-select>
        </label>
        <label class="fld">
          <span>工作地点</span>
          <el-select v-model="form.place" filterable remote clearable allow-create default-first-option
                     :remote-method="(q) => loadOpt('place', q)" :loading="loadingOpt.place"
                     placeholder="选择地点，或直接输入" @change="search(1)" @focus="() => ensureOpt('place')">
            <el-option v-for="o in opt.place" :key="o.name" :label="o.name" :value="o.name">
              <span>{{ o.name }}</span>
              <span class="opt-num">{{ o.value }}</span>
            </el-option>
          </el-select>
        </label>
        <label class="fld">
          <span>专业（可选大类，也可选小类）</span>
          <el-select v-model="form.major" filterable allow-create clearable default-first-option
                     placeholder="下拉选择，或直接输入" @change="search(1)">
            <el-option-group v-for="g in majorGroups" :key="g.label" :label="g.label">
              <el-option v-for="m in g.options" :key="m" :label="m" :value="m" />
            </el-option-group>
          </el-select>
        </label>
        <label class="fld">
          <span>学历</span>
          <el-select v-model="form.edu" clearable placeholder="学历不限" @change="search(1)">
            <el-option v-for="e in eduOptions" :key="e.name" :label="e.name" :value="e.name">
              <span>{{ e.name }}</span>
              <span class="opt-num">{{ e.value }}</span>
            </el-option>
          </el-select>
        </label>
        <label class="fld">
          <span>政治面貌</span>
          <el-select v-model="form.political" clearable placeholder="政治面貌不限" @change="search(1)">
            <el-option v-for="p in politicalOptions" :key="p" :label="p" :value="p" />
          </el-select>
        </label>
        <div class="fld btns">
          <button type="button" class="job-btn" @click="search(1)">查询</button>
          <button type="button" class="job-btn ghost" @click="reset">重置</button>
        </div>
      </div>

      <div class="major-tips">
        <span>常用专业：</span>
        <button v-for="m in majorTips" :key="m" type="button"
                :class="{ on: form.major === m }" @click="applyMajor(m)">{{ m }}</button>
        <button v-if="form.major" type="button" class="clear" @click="applyMajor('')">清空</button>
      </div>

      <div class="downloads">
        <span>下载岗位表：</span>
        <el-dropdown trigger="click" @command="download">
          <button type="button" class="dl-btn">选择年份下载 ▾</button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-for="y in yearOptions" :key="'dl' + y.name" :command="y.name">
                {{ y.name }} 年度岗位表（{{ y.value }} 个职位）
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <span class="dl-tip">点选某一年度即开始下载该年原表（.xls）</span>
      </div>

      <p v-if="!form.year" class="hint">请先在上方选择年份，再筛选或翻页。</p>
      <template v-else>
      <section class="insight">
        <div class="insight-head">
          <h3>数据速览</h3>
          <span>{{ form.year }} 年度 · 招录机关口径按《招考简章》原表统计</span>
        </div>

        <div class="stat-row">
          <div class="stat">
            <b>{{ totalAll }}</b>
            <span>近五年职位总数</span>
          </div>
          <div class="stat">
            <b>{{ yearCount }}</b>
            <span>{{ form.year }} 年度职位数</span>
          </div>
          <div class="stat">
            <b>{{ total }}</b>
            <span>当前筛选结果</span>
          </div>
          <div class="stat">
            <b>{{ pages }}</b>
            <span>结果页数</span>
          </div>
        </div>

        <div class="two-col">
          <div class="panel">
            <div class="panel-title">专业需求分布 <i>点击即筛选</i></div>
            <button v-for="m in topMajors" :key="'m' + m.name" type="button" class="bar-row"
                    :class="{ on: form.major === m.name }" @click="applyMajor(m.name)">
              <span class="bar-name">{{ m.name }}</span>
              <span class="bar"><i :style="{ width: barWidth(m.value, maxMajor) }"></i></span>
              <span class="bar-num">{{ m.value }}</span>
            </button>
            <p v-if="!topMajors.length" class="panel-empty">暂无数据</p>
          </div>

          <div class="panel">
            <div class="panel-title">学历要求分布 <i>点击即筛选</i></div>
            <button v-for="e in eduOptions" :key="'e' + e.name" type="button" class="bar-row"
                    :class="{ on: form.edu === e.name }" @click="pickEdu(e.name)">
              <span class="bar-name">{{ e.name }}</span>
              <span class="bar"><i :style="{ width: barWidth(e.value, maxEdu) }"></i></span>
              <span class="bar-num">{{ e.value }}</span>
            </button>
            <p v-if="!eduOptions.length" class="panel-empty">暂无数据</p>
          </div>

          <div class="panel">
            <div class="panel-title">招录人数最多的部门 <i>点击即筛选</i></div>
            <button v-for="d in topDepts" :key="'d' + d.name" type="button" class="bar-row"
                    :class="{ on: form.dept === d.name }" @click="pickDept(d.name)">
              <span class="bar-name">{{ d.name }}</span>
              <span class="bar"><i :style="{ width: barWidth(d.value, maxDept) }"></i></span>
              <span class="bar-num">{{ d.value }}</span>
            </button>
            <p v-if="!topDepts.length" class="panel-empty">暂无数据</p>
          </div>
        </div>

        <div class="tips">
          <div class="tip"><b>报名提示</b>国考每人限报一个职位，报名前先确认专业、学历、政治面貌、基层工作年限四项硬条件。</div>
          <div class="tip"><b>数据来源</b>国家公务员局 2023—2027 年度《招考简章》，共 97553 条职位，可按年度下载原表核对。</div>
        </div>
      </section>

      <p class="count">{{ form.year }} 年度共 {{ yearCount }} 个职位，当前筛选出 {{ total }} 个，第 {{ page }} 页</p>

      <el-table :data="list" stripe size="small" v-loading="loading">
        <el-table-column prop="deptName" label="部门" width="150" show-overflow-tooltip />
        <el-table-column prop="bureau" label="用人司局" width="150" show-overflow-tooltip />
        <el-table-column prop="postName" label="职位" min-width="180" show-overflow-tooltip />
        <el-table-column prop="major" label="专业要求" min-width="200" show-overflow-tooltip />
        <el-table-column prop="edu" label="学历" width="130" show-overflow-tooltip />
        <el-table-column prop="political" label="政治面貌" width="100" show-overflow-tooltip />
        <el-table-column prop="headcount" label="人数" width="60" />
        <el-table-column prop="workPlace" label="工作地点" width="110" show-overflow-tooltip />
        <el-table-column prop="postCode" label="职位代码" width="120" />
      </el-table>

      <div class="pager">
        <el-button size="small" :disabled="page <= 1" @click="search(page - 1)">上一页</el-button>
        <span>{{ page }} / {{ pages }}</span>
        <el-button size="small" :disabled="page >= pages" @click="search(page + 1)">下一页</el-button>
      </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { publicApi } from '../api'

const form = reactive({ year: null, keyword: '', dept: '', place: '', major: '', edu: '', political: '' })
const list = ref([])
const eduOptions = ref([])
const yearOptions = ref([])
const total = ref(0)
const yearCount = ref(0)
const totalAll = ref(0)
const page = ref(1)
const pageSize = 20
const loading = ref(false)
const pages = computed(() => Math.max(1, Math.ceil(total.value / pageSize)))

const opt = reactive({ post: [], dept: [], place: [] })
const loadingOpt = reactive({ post: false, dept: false, place: false })
const topDepts = ref([])
const topMajors = ref([])
const maxDept = computed(() => Math.max(1, ...topDepts.value.map((d) => Number(d.value) || 0)))
const maxMajor = computed(() => Math.max(1, ...topMajors.value.map((m) => Number(m.value) || 0)))
const maxEdu = computed(() => Math.max(1, ...eduOptions.value.map((e) => Number(e.value) || 0)))

function barWidth(v, max) {
  return Math.max(3, Math.round((Number(v) || 0) / max * 100)) + '%'
}

async function loadTopDepts() {
  try {
    const body = await publicApi.jobOptions({ year: form.year, field: 'dept', limit: 8 })
    const rows = body?.data ?? body
    topDepts.value = Array.isArray(rows) ? rows : []
  } catch (e) {
    topDepts.value = []
  }
}

async function loadTopMajors() {
  try {
    const body = await publicApi.jobOptions({ year: form.year, field: 'major', limit: 8 })
    const rows = body?.data ?? body
    topMajors.value = Array.isArray(rows) ? rows : []
  } catch (e) {
    topMajors.value = []
  }
}

function pickDept(name) {
  form.dept = name
  search(1)
}

function pickEdu(name) {
  form.edu = name
  search(1)
}

async function loadOpt(field, kw = '') {
  loadingOpt[field] = true
  try {
    const body = await publicApi.jobOptions({ year: form.year, field, kw: kw || '', limit: 60 })
    const rows = body?.data ?? body
    opt[field] = Array.isArray(rows) ? rows : []
  } catch (e) {
    opt[field] = []
  } finally {
    loadingOpt[field] = false
  }
}

function ensureOpt(field) {
  if (!opt[field].length) loadOpt(field)
}

function reloadOptions() {
  loadOpt('post')
  loadOpt('dept')
  loadOpt('place')
  loadTopDepts()
  loadTopMajors()
}

async function search(p) {
  if (!form.year) return
  loading.value = true
  try {
    const body = await publicApi.jobs({ ...form, pageNum: p, pageSize })
    const data = body?.data ?? body ?? {}
    list.value = data.list || []
    total.value = data.total || 0
    totalAll.value = data.allCount || 0
    yearCount.value = data.yearCount || 0
    if (data.yearOptions) yearOptions.value = data.yearOptions
    eduOptions.value = data.eduOptions || []
    page.value = p
  } catch (e) {
    ElMessage.error(e?.message || '岗位查询失败')
  } finally {
    loading.value = false
  }
}

const majorTips = ['计算机类', '计算机科学与技术', '软件工程', '法学类', '经济学类', '会计学', '汉语言文学', '数学类']

const politicalOptions = ['中共党员', '共青团员', '不限']

const majorGroups = [
  { label: '计算机相关（大类 / 小类）', options: ['计算机类', '计算机科学与技术', '软件工程', '网络工程', '信息安全', '物联网工程', '数据科学与大数据技术', '人工智能', '数字媒体技术'] },
  { label: '其他常见大类', options: ['法学类', '经济学类', '财政学类', '金融学类', '中国语言文学类', '数学类', '统计学类', '电子信息类', '自动化类', '机械类', '管理科学与工程类', '工商管理类', '公共管理类', '新闻传播学类'] }
]

function applyMajor(m) {
  form.major = m
  search(1)
}

/** 选择某一年度岗位表：直接触发浏览器下载并保存文件 */
function download(y) {
  const name = y + 'guokao_jobs.xls'
  const a = document.createElement('a')
  a.href = '/static/positions/' + name
  a.download = name
  document.body.appendChild(a)
  a.click()
  a.remove()
  ElMessage.success(y + ' 年度岗位表开始下载')
}

function pickYear(y) {
  if (form.year === y) return
  form.year = y
  form.edu = ''
  reloadOptions()
  search(1)
}

function reset() {
  form.keyword = ''
  form.dept = ''
  form.place = ''
  form.major = ''
  form.edu = ''
  form.political = ''
  search(1)
}

async function initYears() {
  try {
    const body = await publicApi.jobs({ pageNum: 1, pageSize: 1 })
    const data = body?.data ?? body ?? {}
    yearOptions.value = data.yearOptions || []
    totalAll.value = data.allCount || 0
  } catch (e) {
    yearOptions.value = [2027, 2026, 2025, 2024, 2023].map((y) => ({ name: y, value: 0 }))
  }
}

onMounted(initYears)
</script>

<style scoped>
.jobs-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 20px; flex-wrap: wrap; margin-bottom: 16px; }
.jobs-head h2 { margin: 6px 0 0; font-size: 24px; }
.jobs-head p { margin: 0; color: var(--muted); font-size: 13px; max-width: 460px; }
.jobs-card { background: #fff; border-radius: 16px; padding: 18px; box-shadow: 0 6px 24px rgba(16,24,40,.06); }
.years { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 16px; }
.years button { display: flex; align-items: center; gap: 6px; height: 34px; padding: 0 14px; border: 1px solid var(--line); border-radius: 17px; background: #fff; color: #555; font-size: 13px; cursor: pointer; transition: .15s; }
.years button span { color: #9aa0a6; font-size: 12px; }
.years button.on { border-color: var(--brand); background: var(--brand); color: #fff; }
.years button.on span { color: rgba(255,255,255,.8); }
.filters { display: grid; grid-template-columns: repeat(auto-fit, minmax(190px, 1fr)); gap: 10px 12px; margin-bottom: 14px; font-size: 13px; }
.fld { display: flex; flex-direction: column; gap: 5px; }
.fld > span { font-size: 12px; line-height: 18px; color: var(--muted); }
.fld :deep(.el-select) { width: 100%; font-size: 13px; }
.fld :deep(.el-select__wrapper) { min-height: 36px; font-size: 13px; box-shadow: 0 0 0 1px var(--line) inset; border-radius: 10px; }
.fld :deep(.el-select__placeholder), .fld :deep(.el-select__selected-item), .fld :deep(.el-select__input) { font-size: 13px; }
.fld :deep(.el-select__placeholder) { color: #9aa0a6; }
.opt-num { float: right; margin-left: 12px; color: #9aa0a6; font-size: 12px; }
.fld.btns { flex-direction: row; align-items: flex-end; gap: 8px; }
.job-btn { height: 36px; padding: 0 20px; border: none; border-radius: 10px; background: var(--brand); color: #fff; font-size: 13px; cursor: pointer; }
.job-btn.ghost { background: #f2f3f5; color: #555; }
.major-tips { display: flex; align-items: center; flex-wrap: wrap; gap: 8px; margin: 0 0 12px; font-size: 13px; color: var(--muted); }
.major-tips button { height: 28px; padding: 0 12px; border: 1px solid var(--line); border-radius: 14px; background: #fff; color: #555; font-size: 12px; cursor: pointer; }
.major-tips button.on { border-color: var(--brand); background: rgba(193,39,45,.08); color: var(--brand-deep); }
.major-tips button.clear { border-style: dashed; color: #9aa0a6; }
.downloads { display: flex; align-items: center; flex-wrap: wrap; gap: 8px; margin-bottom: 12px; font-size: 13px; color: var(--muted); }
.dl-btn { height: 32px; padding: 0 14px; border: 1px dashed var(--brand); border-radius: 8px; background: #fff; color: var(--brand-deep); font-size: 13px; cursor: pointer; }
.dl-btn:hover { background: rgba(193,39,45,.06); }
.dl-tip { font-size: 12px; color: #9aa0a6; }
.step { display: flex; align-items: center; gap: 8px; margin-bottom: 10px; font-size: 14px; color: #333; font-weight: 600; }
.step b { display: inline-flex; align-items: center; justify-content: center; width: 20px; height: 20px; border-radius: 50%; background: var(--brand); color: #fff; font-size: 12px; }
.step.dim { color: #9aa0a6; }
.step.dim b { background: #c9ccd1; }
.hint { margin: 6px 0 0; padding: 26px 0; text-align: center; color: var(--muted); font-size: 13px; background: #fafafa; border-radius: 12px; }
.count { margin: 0 0 10px; font-size: 13px; color: var(--muted); }
:deep(.el-table td.el-table__cell), :deep(.el-table th.el-table__cell) { padding: 5px 0; }
:deep(.el-table .cell) { font-size: 12px; line-height: 18px; padding: 0 8px; }
.pager { display: flex; align-items: center; justify-content: center; gap: 12px; margin-top: 12px; font-size: 13px; color: var(--muted); }
.insight { margin: 4px 0 18px; padding-bottom: 16px; border-bottom: 1px dashed var(--line); }
.insight-head { display: flex; align-items: baseline; justify-content: space-between; gap: 12px; flex-wrap: wrap; margin-bottom: 12px; }
.insight-head h3 { margin: 0; font-size: 16px; }
.insight-head span { font-size: 12px; color: var(--muted); }
.stat-row { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 10px; margin-bottom: 16px; }
.stat { padding: 12px 14px; border-radius: 12px; background: #faf7f4; }
.stat b { display: block; font-size: 20px; color: var(--brand-deep); line-height: 1.3; }
.stat span { font-size: 12px; color: var(--muted); }
.two-col { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; }
.panel { border: 1px solid var(--line); border-radius: 12px; padding: 12px 14px; }
.panel-title { font-size: 13px; font-weight: 600; color: #333; margin-bottom: 8px; }
.panel-title i { font-style: normal; font-weight: 400; font-size: 12px; color: #9aa0a6; margin-left: 6px; }
.bar-row { display: flex; align-items: center; gap: 8px; width: 100%; padding: 4px 0; border: none; background: none; cursor: pointer; font-size: 12px; color: #555; text-align: left; }
.bar-row:hover .bar-name { color: var(--brand-deep); }
.bar-row.on .bar-name { color: var(--brand-deep); font-weight: 600; }
.bar-name { flex: 0 0 38%; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.bar { flex: 1; height: 8px; border-radius: 4px; background: #f2f3f5; overflow: hidden; }
.bar i { display: block; height: 100%; border-radius: 4px; background: linear-gradient(90deg, rgba(193,39,45,.55), var(--brand)); }
.bar-num { flex: 0 0 52px; text-align: right; color: #9aa0a6; }
.panel-empty { margin: 6px 0; font-size: 12px; color: #9aa0a6; }
.tips { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-top: 16px; }
.tip { font-size: 12px; line-height: 1.7; color: var(--muted); background: #fafafa; border-radius: 10px; padding: 10px 12px; }
.tip b { color: #333; margin-right: 6px; }
@media (max-width: 860px) { .two-col, .tips { grid-template-columns: 1fr; } }
</style>
