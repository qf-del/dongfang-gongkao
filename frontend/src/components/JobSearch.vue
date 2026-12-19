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
      <div class="years">
        <button v-for="y in yearOptions" :key="y.name" type="button"
                :class="{ on: form.year === y.name }" @click="pickYear(y.name)">
          {{ y.name }} 年度<span>{{ y.value }}</span>
        </button>
      </div>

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
          <select v-model="form.edu">
            <option value="">学历不限</option>
            <option v-for="e in eduOptions" :key="e.name" :value="e.name">{{ e.name }}（{{ e.value }}）</option>
          </select>
        </label>
        <label class="fld">
          <span>政治面貌</span>
          <select v-model="form.political">
            <option value="">政治面貌不限</option>
            <option value="中共党员">中共党员</option>
            <option value="共青团员">共青团员</option>
            <option value="不限">不限</option>
          </select>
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
        <a v-for="y in yearOptions" :key="'dl' + y.name"
           :href="'/static/positions/' + y.name + 'guokao_jobs.xls'"
           :download="y.name + 'guokao_jobs.xls'">{{ y.name }} 年度</a>
      </div>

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
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { publicApi } from '../api'

const form = reactive({ year: 2027, keyword: '', dept: '', place: '', major: '', edu: '', political: '' })
const list = ref([])
const eduOptions = ref([])
const yearOptions = ref([])
const total = ref(0)
const yearCount = ref(0)
const totalAll = ref(0)
const page = ref(1)
const pageSize = 10
const loading = ref(false)
const pages = computed(() => Math.max(1, Math.ceil(total.value / pageSize)))

const opt = reactive({ post: [], dept: [], place: [] })
const loadingOpt = reactive({ post: false, dept: false, place: false })

async function loadOpt(field, kw = '') {
  loadingOpt[field] = true
  try {
    const rows = await publicApi.jobOptions({ year: form.year, field, kw: kw || '', limit: 60 })
    opt[field] = rows || []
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
}

async function search(p) {
  loading.value = true
  try {
    const data = await publicApi.jobs({ ...form, pageNum: p, pageSize })
    list.value = data.list || []
    total.value = data.total || 0
    totalAll.value = data.allCount || 0
    yearCount.value = data.yearCount || 0
    yearOptions.value = data.yearOptions || []
    eduOptions.value = data.eduOptions || []
    page.value = p
  } catch (e) {
    ElMessage.error(e?.message || '岗位查询失败')
  } finally {
    loading.value = false
  }
}

const majorTips = ['计算机类', '计算机科学与技术', '软件工程', '法学类', '经济学类', '会计学', '汉语言文学', '数学类']

const majorGroups = [
  { label: '计算机相关（大类 / 小类）', options: ['计算机类', '计算机科学与技术', '软件工程', '网络工程', '信息安全', '物联网工程', '数据科学与大数据技术', '人工智能', '数字媒体技术'] },
  { label: '其他常见大类', options: ['法学类', '经济学类', '财政学类', '金融学类', '中国语言文学类', '数学类', '统计学类', '电子信息类', '自动化类', '机械类', '管理科学与工程类', '工商管理类', '公共管理类', '新闻传播学类'] }
]

function applyMajor(m) {
  form.major = m
  search(1)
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

onMounted(() => {
  search(1)
  reloadOptions()
})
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
.filters { display: grid; grid-template-columns: repeat(auto-fit, minmax(190px, 1fr)); gap: 10px 12px; margin-bottom: 14px; }
.fld { display: flex; flex-direction: column; gap: 5px; }
.fld > span { font-size: 12px; color: var(--muted); }
.fld > input, .fld > select { height: 36px; padding: 0 10px; border: 1px solid var(--line); border-radius: 10px; background: #fff; font-size: 13px; width: 100%; }
.fld > input:focus, .fld > select:focus { outline: none; border-color: var(--brand); }
.fld :deep(.el-select) { width: 100%; }
.fld :deep(.el-select__wrapper) { min-height: 36px; }
.opt-num { float: right; margin-left: 12px; color: #9aa0a6; font-size: 12px; }
.fld.btns { flex-direction: row; align-items: flex-end; gap: 8px; }
.job-btn { height: 36px; padding: 0 20px; border: none; border-radius: 10px; background: var(--brand); color: #fff; font-size: 13px; cursor: pointer; }
.job-btn.ghost { background: #f2f3f5; color: #555; }
.major-tips { display: flex; align-items: center; flex-wrap: wrap; gap: 8px; margin: 0 0 12px; font-size: 13px; color: var(--muted); }
.major-tips button { height: 28px; padding: 0 12px; border: 1px solid var(--line); border-radius: 14px; background: #fff; color: #555; font-size: 12px; cursor: pointer; }
.major-tips button.on { border-color: var(--brand); background: rgba(193,39,45,.08); color: var(--brand-deep); }
.major-tips button.clear { border-style: dashed; color: #9aa0a6; }
.downloads { display: flex; align-items: center; flex-wrap: wrap; gap: 8px; margin-bottom: 12px; font-size: 13px; color: var(--muted); }
.downloads a { padding: 4px 10px; border: 1px dashed var(--brand); border-radius: 8px; color: var(--brand-deep); text-decoration: none; }
.count { margin: 0 0 10px; font-size: 13px; color: var(--muted); }
.pager { display: flex; align-items: center; justify-content: center; gap: 12px; margin-top: 12px; font-size: 13px; color: var(--muted); }
</style>
