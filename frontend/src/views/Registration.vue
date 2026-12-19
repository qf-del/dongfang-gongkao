<template>
  <div class="gk">
    <section class="section tight">
      <div class="gk-head">
        <span class="eyebrow">ENROLL · YANGLIN CAMPUS</span>
        <h2>东方公考 · 杨林校区报名</h2>
        <p>十四年本土办学，32 人教职团队、12 名专职教师。2028 年度长期班与校内冲刺班均在招，填完这张表，我们按顺序联系你确认试听时间。</p>
        <div class="gk-points">
          <span>校内教学楼授课 · 零通勤</span>
          <span>公益免费试听</span>
          <span>到校领真题集与考点手册</span>
          <span>大三 / 大四专属优惠价</span>
        </div>
      </div>

      <div class="enroll-wrap">
        <div class="form-card">
          <template v-if="!done">
            <h3>报名 / 试听登记</h3>
            <p class="hint">带 <b>*</b> 的为必填，手机号仅用于预约确认。</p>
            <form @submit.prevent="submit">
              <div class="f-grid">
                <div class="f-field">
                  <label>姓名 <b>*</b></label>
                  <input v-model.trim="form.realName" type="text" placeholder="真实姓名" autocomplete="name" />
                </div>
                <div class="f-field">
                  <label>学号 <b>*</b></label>
                  <input v-model.trim="form.studentNo" type="text" placeholder="如 20242122129" />
                </div>
                <div class="f-field">
                  <label>学院 <b>*</b></label>
                  <select v-model="form.college" @change="onCollegeChange">
                    <option v-for="c in collegeNames" :key="c" :value="c">{{ c }}</option>
                  </select>
                </div>
                <div class="f-field">
                  <label>专业 <b>*</b></label>
                  <select v-if="majorOptions.length" v-model="form.major">
                    <option v-for="m in majorOptions" :key="m" :value="m">{{ m }}</option>
                  </select>
                  <input v-else v-model.trim="form.major" type="text" placeholder="请填写专业名称" />
                </div>
                <div class="f-field">
                  <label>年级 <b>*</b></label>
                  <select v-model="form.grade">
                    <option v-for="g in grades" :key="g" :value="g">{{ g }}</option>
                  </select>
                </div>
                <div class="f-field">
                  <label>班级 <b>*</b></label>
                  <input v-model.trim="form.className" type="text" placeholder="如 计科3班" />
                </div>
                <div class="f-field">
                  <label>手机号 <b>*</b></label>
                  <input v-model.trim="form.phone" type="tel" inputmode="numeric" maxlength="11" placeholder="11 位手机号" autocomplete="tel" />
                </div>
                <div class="f-field">
                  <label>考试方向 <b>*</b></label>
                  <select v-model="form.targetPost">
                    <option v-for="p in posts" :key="p" :value="p">{{ p }}</option>
                  </select>
                </div>
                <div class="f-field full">
                  <label>备注</label>
                  <textarea v-model="form.remark" placeholder="想试听的科目、现在的备考进度、其他想说的"></textarea>
                  <div class="err">{{ errMsg }}</div>
                </div>
              </div>
              <div class="form-actions">
                <button class="btn btn-main" type="submit" :disabled="submitting">{{ submitting ? '提交中…' : '提交报名' }}</button>
                <button class="btn btn-ghost" type="button" @click="copyWx('kccydk', '康耳总')"><span>加康老师微信</span></button>
                <a class="btn btn-ghost" href="tel:18987857175"><span>打电话</span></a>
              </div>
            </form>
          </template>

          <div v-else class="success on">
            <h4>报名信息已记下</h4>
            <p>姓名：<b>{{ last.realName }}</b>　方向：<b>{{ last.targetPost }}</b>　学号：<b>{{ last.studentNo }}</b></p>
            <p>下一步：加下面任意一位老师的微信，备注「姓名 + 方向」；我们按你留的时间联系你确认试听。</p>
            <div class="contacts" style="margin-bottom:12px">
              <div class="contact-row" v-for="c in contacts" :key="c.n">
                <b>{{ c.n }}</b><a :href="'tel:' + c.tel">{{ c.tel }}</a>
                <button type="button" @click="copyWx(c.wx, c.n)">微信 {{ c.wx }}</button>
              </div>
            </div>
            <div style="display:flex;gap:10px;flex-wrap:wrap">
              <router-link class="btn btn-ghost btn-sm" to="/practice"><span>先去刷题</span></router-link>
              <button class="btn btn-ghost btn-sm" type="button" @click="resetForm"><span>再填一份</span></button>
            </div>
          </div>
        </div>

        <div class="side-col">
          <div class="side-card">
            <h4>校区与联系</h4>
            <div class="kline"><span>校区</span><b>滇池学院杨林校区<br />学生活动中心东方公考办公室</b></div>
            <div class="kline"><span>上课</span><b>真也课堂（真也堂）<br />杨林校区教学楼内</b></div>
            <h4 style="margin:14px 0 8px;font-size:15px">咨询老师</h4>
            <div class="contacts">
              <div class="contact-row" v-for="c in contacts" :key="c.n">
                <b>{{ c.n }}</b><a :href="'tel:' + c.tel">{{ c.tel }}</a>
                <button type="button" @click="copyWx(c.wx, c.n)">微信 {{ c.wx }}</button>
              </div>
            </div>
          </div>
          <div class="side-card">
            <h4>报名后会发生什么</h4>
            <p class="mini" style="margin:0">1. 按你留的时间电话或微信联系；<br />2. 约一次免费试听，到校参加；<br />3. 试听后领真题集与考点手册；<br />4. 满意再选班型、办报名。</p>
          </div>
          <div class="side-card">
            <h4>报名状态</h4>
            <p class="mini" style="margin:0">提交后进入「待审核」，管理员审核通过即报名成功。下方可查看你的全部报名记录与流转明细。</p>
          </div>
        </div>
      </div>
    </section>

    <section class="section tight">
      <div class="sec-head">
        <div><span class="eyebrow">MY RECORDS</span><h2>我的报名记录</h2></div>
        <p>数据来自后端接口 /api/registrations/mine 与审核流水表。</p>
      </div>
      <div class="rec-card">
        <el-empty v-if="!mine.length" description="还没有提交报名" />
        <el-table v-else :data="mine" stripe>
          <el-table-column prop="realName" label="姓名" width="90" />
          <el-table-column prop="studentNo" label="学号" width="130" />
          <el-table-column prop="college" label="学院" min-width="140" />
          <el-table-column prop="major" label="专业" min-width="130" />
          <el-table-column prop="targetPost" label="方向" width="90" />
          <el-table-column prop="createdAt" label="提交时间" width="160">
            <template #default="{ row }">{{ fmt(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="审核意见" min-width="150">
            <template #default="{ row }">{{ row.reviewRemark || '—' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="110">
            <template #default="{ row }">
              <el-button link type="primary" @click="showAudit(row.id)">流转记录</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </section>

    <section class="section tight" id="jobs">
      <div class="sec-head">
        <div><span class="eyebrow">POSITION SEARCH</span><h2>2027 国考岗位查询</h2></div>
        <p>数据来自《中央机关及其直属机构 2027 年度考试录用公务员招考简章》，共 {{ jobTotalAll }} 个职位。</p>
      </div>
      <div class="rec-card">
        <div class="job-filter">
          <input v-model.trim="jobForm.keyword" type="text" placeholder="职位名称 / 部门 / 专业 / 职位代码" @keyup.enter="searchJobs(1)" />
          <input v-model.trim="jobForm.dept" type="text" placeholder="部门名称，如 税务局" @keyup.enter="searchJobs(1)" />
          <input v-model.trim="jobForm.place" type="text" placeholder="工作地点，如 云南" @keyup.enter="searchJobs(1)" />
          <input v-model.trim="jobForm.major" type="text" placeholder="专业，如 计算机" @keyup.enter="searchJobs(1)" />
          <select v-model="jobForm.edu">
            <option value="">学历不限</option>
            <option v-for="e in jobEduOptions" :key="e.name" :value="e.name">{{ e.name }}（{{ e.value }}）</option>
          </select>
          <select v-model="jobForm.political">
            <option value="">政治面貌不限</option>
            <option value="中共党员">中共党员</option>
            <option value="共青团员">共青团员</option>
            <option value="不限">不限</option>
          </select>
          <button type="button" class="job-btn" @click="searchJobs(1)">查询</button>
          <button type="button" class="job-btn ghost" @click="resetJobs">重置</button>
          <a class="job-dl" href="/static/positions/2027guokao_jobs.xls" download>下载岗位表（.xls）</a>
        </div>

        <p class="job-count">共 {{ jobTotal }} 个职位符合条件，当前第 {{ jobPage }} 页</p>
        <el-table :data="jobList" stripe size="small" v-loading="jobLoading">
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
        <div class="job-page">
          <el-button size="small" :disabled="jobPage <= 1" @click="searchJobs(jobPage - 1)">上一页</el-button>
          <span>{{ jobPage }} / {{ jobPages }}</span>
          <el-button size="small" :disabled="jobPage >= jobPages" @click="searchJobs(jobPage + 1)">下一页</el-button>
        </div>
      </div>
    </section>

    <section class="section tight" id="courses">
      <div class="sec-head">
        <div><span class="eyebrow">COURSE SYSTEM</span><h2>课程体系与收费</h2></div>
        <p>纸质课程简章口径，班型与优惠以校区现场为准。</p>
      </div>
      <div class="tbl-wrap">
        <table class="price-table">
          <colgroup><col style="width:17%" /><col style="width:25%" /><col style="width:19%" /><col style="width:10%" /><col style="width:29%" /></colgroup>
          <thead><tr><th>班型</th><th>覆盖内容</th><th>有效期</th><th>收费</th><th>说明</th></tr></thead>
          <tbody>
            <tr v-for="p in prices" :key="p.name">
              <td data-label="班型"><b>{{ p.name }}</b></td>
              <td data-label="覆盖内容">{{ p.scope }}</td>
              <td data-label="有效期">{{ p.valid }}</td>
              <td data-label="收费" class="price">{{ p.price }}</td>
              <td data-label="说明">{{ p.note }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="card" style="margin-top:18px">
        <h4 style="margin:0 0 12px;font-size:16px">怎么选班</h4>
        <div class="grid2" style="gap:10px 26px">
          <p class="mini" style="margin:0">· <b class="ink">时间紧、目标明确</b>：先看国考／省考单班，按科目补短板。</p>
          <p class="mini" style="margin:0">· <b class="ink">多个方向都想试</b>：全年规划班，笔面一体，一年内有效。</p>
          <p class="mini" style="margin:0">· <b class="ink">人在杨林、不想通勤</b>：校内冲刺班，晚课加周末。</p>
          <p class="mini" style="margin:0">· <b class="ink">拿不准</b>：先免费试听一节课，听完再决定报不报。</p>
        </div>
      </div>
    </section>

    <section class="section tight" id="campus">
      <div class="sec-head">
        <div><span class="eyebrow">ON CAMPUS</span><h2>真也课堂 · 校内班</h2></div>
        <p>教学楼内上课，省下往返市区通勤；本期班已于 11 月 27 日结课，新班次待定。</p>
      </div>
      <div class="campus-bonus">
        <div class="feature" v-for="f in campus" :key="f.t"><h4>{{ f.t }}</h4><p>{{ f.d }}</p></div>
      </div>
    </section>

    <section class="section tight" id="teachers">
      <div class="sec-head">
        <div><span class="eyebrow">TEACHERS</span><h2>杨林校区在校授课老师</h2></div>
        <p>海报即老师本人，课时安排以校区通知为准。</p>
      </div>
      <div class="grid4">
        <article class="teacher" v-for="t in teachers" :key="t.name">
          <img :src="t.img" :alt="t.name + '老师'" loading="lazy" />
          <div class="meta"><h4>{{ t.name }}</h4><p>{{ t.subject }}</p></div>
        </article>
      </div>
      <p class="mini" style="margin-top:14px">机构另有鲁必胜、吴豪爽、刘晓峰、余外芬等名师，覆盖笔试全科、申论写作、英语与综合能力等方向。</p>
    </section>

    <el-dialog v-model="auditVisible" title="审核流转记录" width="560px">
      <el-timeline>
        <el-timeline-item v-for="a in auditList" :key="a.id" :timestamp="fmt(a.createdAt)" placement="top">
          <b>{{ statusText(a.toStatus) }}</b>
          <p class="mini" style="margin:4px 0 0">{{ a.remark || '无备注' }} · 操作人 {{ a.operator || '—' }}</p>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-if="!auditList.length" description="暂无流转记录" />
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { publicApi, registrationApi } from '../api'

const posts = ['2028 国考', '2028 云南省考', '事业单位联考', '烟草', '选调生', '西部计划', '考研 / 考公一起准备']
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

const contacts = [
  { n: '康耳总', tel: '18987857175', wx: 'kccydk' },
  { n: '钱不飞', tel: '18388566649', wx: 'wxid_659yorut6elg22' },
  { n: '吴民土', tel: '15288616575', wx: 'ABC262758922' }
]

const prices = [
  { name: '全年规划班（一）', scope: '国考 + 省考 + 事业单位（含笔试、面试）', valid: '报名之日起一年内有效', price: '¥19,800', note: '赠三支一扶笔试面试、军队文职等面试；考上无需补交任何费用' },
  { name: '全年规划班（二）', scope: '国考 + 省考 + 事业单位（含笔试、面试）', valid: '报名之日起一年内有效', price: '¥12,800', note: '赠三支一扶笔试面试等；考上后按协议补交后续费用' },
  { name: '国省事笔试全程班', scope: '国考 + 省考 + 事业单位（仅笔试）', valid: '培训至事业单位笔试结束', price: '¥13,800', note: '赠三支一扶笔试' },
  { name: '国考笔试班', scope: '国考笔试', valid: '培训至国考笔试结束', price: '¥9,800', note: '提供一对一岗位报考指导' },
  { name: '省考笔试班', scope: '省考笔试', valid: '培训至省考笔试结束', price: '¥8,800', note: '提供一对一岗位报考指导' },
  { name: '事业单位笔试班', scope: '事业单位联考 A/B/C/D/E 分类', valid: '培训至事业单位笔试结束', price: '¥6,800', note: '提供一对一岗位报考指导' },
  { name: '考研 / 考公一体规划班', scope: '考研（笔试+复试）、考公（笔试+面试）', valid: '详见协议', price: '¥29,800', note: '点金考研、东方公考联合培养' }
]

const campus = [
  { t: '校内授课', d: '教学楼内上课，每天省下约 2 小时通勤。' },
  { t: '专属优惠', d: '本校在校生专享价，团报另有折扣。' },
  { t: '弹性安排', d: '工作日晚间加周末白天，不占正常上课时间。' },
  { t: '同学社群', d: '同校同学一起备考，互相督促。' },
  { t: '现场领资料', d: '报名后到校领真题集与考点手册。' },
  { t: '课后刷题', d: '课听完直接在本站「刷题」里练，不用另找题库。' }
]

const teachers = [
  { name: '姚正琴', subject: '申论 · 面试', img: '/assets/t_yao.jpg' },
  { name: '李潜阳', subject: '判断推理 · 言语理解', img: '/assets/t_li.jpg' },
  { name: '杨川', subject: '行测全科 · 快速提分', img: '/assets/t_yang.jpg' },
  { name: '鲁健勇', subject: '数量关系 · 资料分析', img: '/assets/t_lu.jpg' }
]

const blank = {
  realName: '', studentNo: '', college: '信息工程学院', major: '计算机科学与技术',
  grade: '2024级', className: '计科3班', phone: '', targetPost: '2028 国考', remark: ''
}
const form = reactive({ ...blank })
const majorOptions = computed(() => COLLEGE_MAJORS[form.college] || [])
const onCollegeChange = () => { form.major = majorOptions.value[0] || '' }

const mine = ref([])
const submitting = ref(false)
const done = ref(false)

/* ===== 岗位查询 ===== */
const jobForm = reactive({ keyword: '', dept: '', place: '', major: '', edu: '', political: '' })
const jobList = ref([])
const jobEduOptions = ref([])
const jobTotal = ref(0)
const jobTotalAll = ref(0)
const jobPage = ref(1)
const jobPageSize = 10
const jobLoading = ref(false)
const jobPages = computed(() => Math.max(1, Math.ceil(jobTotal.value / jobPageSize)))

async function searchJobs(page) {
  jobLoading.value = true
  try {
    const data = await publicApi.jobs({
      ...jobForm,
      pageNum: page,
      pageSize: jobPageSize
    })
    jobList.value = data.list || []
    jobTotal.value = data.total || 0
    jobTotalAll.value = data.allCount || 0
    jobEduOptions.value = data.eduOptions || []
    jobPage.value = page
  } catch (e) {
    ElMessage.error(e?.message || '岗位查询失败')
  } finally {
    jobLoading.value = false
  }
}

function resetJobs() {
  jobForm.keyword = ''
  jobForm.dept = ''
  jobForm.place = ''
  jobForm.major = ''
  jobForm.edu = ''
  jobForm.political = ''
  searchJobs(1)
}
const last = ref({})
const errMsg = ref('')
const auditVisible = ref(false)
const auditList = ref([])

const statusText = (s) => ({ PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回', NONE: '初始' }[s] || s || '—')
const statusType = (s) => ({ PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }[s] || 'info')
const fmt = (v) => (v ? String(v).replace('T', ' ').slice(0, 16) : '')

const copyWx = async (wx, who) => {
  try {
    await navigator.clipboard.writeText(wx)
    ElMessage.success('已复制' + who + '的微信：' + wx)
  } catch (e) {
    ElMessage.warning('请手动添加微信：' + wx)
  }
}

const resetForm = () => {
  Object.assign(form, blank)
  done.value = false
  errMsg.value = ''
}

const loadMine = async () => {
  mine.value = (await registrationApi.my()).data || []
}

const submit = async () => {
  errMsg.value = ''
  const required = [
    ['realName', '请填写真实姓名'], ['studentNo', '请填写学号'],
    ['college', '请选择学院'], ['major', '请选择专业'],
    ['grade', '请选择年级'], ['className', '请填写班级'],
    ['phone', '请填写手机号']
  ]
  for (const [k, msg] of required) {
    if (!String(form[k] || '').trim()) { errMsg.value = msg; return ElMessage.warning(msg) }
  }
  if (!/^1[3-9]\d{9}$/.test(form.phone)) { errMsg.value = '手机号格式不正确'; return ElMessage.warning('手机号格式不正确') }
  submitting.value = true
  try {
    await registrationApi.submit({ ...form })
    last.value = { ...form }
    done.value = true
    ElMessage.success('报名已提交，等待管理员审核')
    await loadMine()
  } finally {
    submitting.value = false
  }
}

const showAudit = async (id) => {
  auditList.value = (await registrationApi.audit(id)).data || []
  auditVisible.value = true
}

onMounted(() => {
  loadMine()
  searchJobs(1)
})
</script>

<style scoped>
.gk { margin: -28px -24px -48px; }
.job-filter { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 14px; }
.job-filter input, .job-filter select { height: 36px; padding: 0 10px; border: 1px solid var(--line); border-radius: 10px; background: #fff; font-size: 13px; min-width: 150px; flex: 1 1 150px; }
.job-filter input:focus, .job-filter select:focus { outline: none; border-color: var(--brand); }
.job-btn { height: 36px; padding: 0 18px; border: none; border-radius: 10px; background: var(--brand); color: #fff; font-size: 13px; cursor: pointer; }
.job-btn.ghost { background: #f2f3f5; color: #555; }
.job-dl { height: 36px; line-height: 36px; padding: 0 14px; border-radius: 10px; border: 1px dashed var(--brand); color: var(--brand-deep); font-size: 13px; text-decoration: none; }
.job-count { margin: 0 0 10px; font-size: 13px; color: var(--muted); }
.job-page { display: flex; align-items: center; justify-content: center; gap: 12px; margin-top: 12px; font-size: 13px; color: var(--muted); }.section { padding: 50px 0; }
.section.tight { padding: 32px 0; }
.section.tight:first-child { padding-top: 34px; }
.eyebrow { font-size: 11.5px; letter-spacing: .22em; color: var(--brand-deep); font-weight: 500; text-transform: uppercase; }
.mini { font-size: 12.5px; color: var(--muted); line-height: 1.75; margin: 0; }
.ink { color: var(--ink); }

.gk-head { background: var(--paper); border: 1px solid var(--line); border-radius: var(--radius); padding: 28px; box-shadow: var(--shadow-sm); margin-bottom: 22px; }
.gk-head h2 { margin: 8px 0 8px; font-size: clamp(24px, 3.2vw, 32px); line-height: 1.3; font-family: var(--serif); }
.gk-head p { margin: 0; color: var(--ink-soft); font-size: 14.5px; max-width: 720px; }
.gk-points { display: flex; gap: 10px; flex-wrap: wrap; margin-top: 16px; }
.gk-points span { font-size: 12.5px; color: var(--ink-soft); background: #faf6ec; border: 1px solid var(--line); border-radius: 999px; padding: 6px 12px; }

.enroll-wrap { display: grid; grid-template-columns: 1.35fr .65fr; gap: 22px; align-items: start; }
.form-card { background: var(--paper); border: 1px solid var(--line); border-radius: var(--radius); padding: 26px; box-shadow: var(--shadow-sm); }
.form-card h3 { margin: 0 0 4px; font-size: 19px; font-family: var(--serif); }
.form-card .hint { margin: 0 0 18px; font-size: 12.5px; color: var(--muted); }
.form-card .hint b { color: var(--brand); font-weight: 500; }
.f-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; }
.f-field { display: flex; flex-direction: column; gap: 6px; }
.f-field label { font-size: 13px; color: var(--ink-soft); }
.f-field label b { color: var(--brand); font-weight: 500; }
.f-field input, .f-field select, .f-field textarea { width: 100%; border: 1px solid var(--line-strong); border-radius: 12px; padding: 11px 13px; background: #fffefa; font-size: 14px; font-family: inherit; color: var(--ink); }
.f-field input:focus, .f-field select:focus, .f-field textarea:focus { border-color: var(--brand); outline: none; }
.f-field textarea { resize: vertical; min-height: 78px; }
.f-field.full { grid-column: 1/-1; }
.err { color: #b23a17; font-size: 12px; min-height: 16px; }
.form-actions { display: flex; gap: 12px; align-items: center; margin-top: 16px; flex-wrap: wrap; }

.btn { display: inline-flex; align-items: center; justify-content: center; gap: 8px; padding: 11px 20px; border-radius: 999px; border: 1px solid transparent; font-size: 14.5px; font-weight: 500; transition: .2s; white-space: nowrap; background: none; font-family: inherit; cursor: pointer; }
.btn-main { background: var(--brand); color: #fffdf8; box-shadow: 0 10px 22px rgba(224, 74, 32, .24); }
.btn-main:hover { background: var(--brand-deep); }
.btn-main:disabled { opacity: .7; cursor: default; }
.btn-ghost { background: var(--paper); color: var(--ink); border-color: var(--line-strong); }
.btn-ghost:hover { border-color: var(--brand); color: var(--brand-deep); }
.btn-sm { padding: 8px 15px; font-size: 13.5px; }

.success { margin-top: 6px; background: #f3f8f4; border: 1px solid #cfe3d7; border-radius: 14px; padding: 18px; }
.success h4 { margin: 0 0 6px; font-size: 16px; color: #1f6b4a; }
.success p { margin: 0 0 10px; font-size: 13.5px; color: var(--ink-soft); }

.side-col { display: flex; flex-direction: column; gap: 16px; }
.side-card { background: #fffefa; border: 1px solid var(--line); border-radius: var(--radius-sm); padding: 18px; }
.side-card h4 { margin: 0 0 10px; font-size: 15px; }
.kline { display: flex; gap: 10px; padding: 8px 0; border-bottom: 1px dashed var(--line); font-size: 13px; }
.kline:last-child { border-bottom: 0; }
.kline span { color: var(--muted); flex: 0 0 42px; }
.kline b { font-weight: 500; line-height: 1.5; }
.contacts { display: flex; flex-direction: column; gap: 7px; }
.contact-row { display: flex; align-items: center; gap: 7px; flex-wrap: wrap; font-size: 12.5px; line-height: 1.5; color: var(--ink-soft); }
.contact-row b { font-weight: 600; color: var(--ink); flex: 0 0 auto; min-width: 48px; }
.contact-row a { color: var(--brand-deep); font-variant-numeric: tabular-nums; }
.contact-row button { background: none; border: 1px dashed var(--line-strong); border-radius: 999px; padding: 2px 9px; font-size: 11.5px; color: var(--muted); transition: .15s; cursor: pointer; font-family: inherit; }
.contact-row button:hover { border-color: var(--brand); color: var(--brand-deep); }

.sec-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 20px; margin-bottom: 24px; flex-wrap: wrap; }
.sec-head h2 { margin: 6px 0 0; font-size: clamp(23px, 2.9vw, 31px); font-family: var(--serif); }
.sec-head p { margin: 0; color: var(--muted); font-size: 14px; max-width: 520px; }

.rec-card { background: var(--paper); border: 1px solid var(--line); border-radius: var(--radius); padding: 18px; box-shadow: var(--shadow-sm); }

.tbl-wrap { overflow-x: auto; border-radius: var(--radius-sm); border: 1px solid var(--line); }
.price-table { width: 100%; border-collapse: collapse; table-layout: fixed; background: var(--paper); font-size: 13.5px; }
.price-table thead { background: #f2eadb; }
.price-table th { text-align: left; padding: 12px 14px; font-weight: 500; color: var(--ink-soft); font-size: 13px; }
.price-table td { padding: 12px 14px; border-top: 1px solid var(--line); vertical-align: top; color: var(--ink-soft); }
.price-table td b { color: var(--ink); font-weight: 600; }
.price-table .price { font-family: var(--serif); font-weight: 700; color: var(--brand-deep); white-space: nowrap; }
.card { background: var(--paper); border: 1px solid var(--line); border-radius: var(--radius); padding: 26px; box-shadow: var(--shadow-sm); }
.grid2 { display: grid; grid-template-columns: 1fr 1fr; }

.campus-bonus { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; }
.feature { background: var(--paper); border: 1px solid var(--line); border-radius: var(--radius-sm); padding: 19px; }
.feature h4 { margin: 0 0 6px; font-size: 15.5px; }
.feature p { margin: 0; font-size: 13.5px; color: var(--ink-soft); }

.grid4 { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.teacher { background: var(--paper); border: 1px solid var(--line); border-radius: var(--radius-sm); overflow: hidden; transition: .2s; }
.teacher:hover { box-shadow: var(--shadow-sm); transform: translateY(-2px); }
.teacher img { width: 100%; aspect-ratio: 3/4; object-fit: cover; object-position: top center; background: #efe7d6; display: block; }
.teacher .meta { padding: 13px 15px 15px; }
.teacher h4 { margin: 0; font-size: 15.5px; }
.teacher p { margin: 3px 0 0; font-size: 12.5px; color: var(--muted); }

@media (max-width: 960px) {
  .gk { margin: -18px -14px -32px; }
  .enroll-wrap { grid-template-columns: 1fr; }
  .grid4 { grid-template-columns: repeat(2, 1fr); }
  .campus-bonus { grid-template-columns: repeat(2, 1fr); }
  .grid2 { grid-template-columns: 1fr; }
  .section { padding: 32px 0; }
  .section.tight { padding: 22px 0; }
}
@media (max-width: 640px) {
  .f-grid { grid-template-columns: 1fr; }
  .grid4 { grid-template-columns: 1fr 1fr; gap: 10px; }
  .campus-bonus { grid-template-columns: 1fr; }
  .gk-head, .form-card, .card, .rec-card { padding: 18px; }
  .tbl-wrap { border: 0; }
  .price-table { display: block; font-size: 13.5px; }
  .price-table colgroup, .price-table thead { display: none; }
  .price-table tbody, .price-table tr, .price-table td { display: block; }
  .price-table tr { background: var(--paper); border: 1px solid var(--line); border-radius: 12px; padding: 14px; margin-bottom: 12px; }
  .price-table td { border: 0; padding: 0; margin-top: 8px; }
  .price-table tr td:first-child { margin: 0; padding-bottom: 8px; border-bottom: 1px solid var(--line); font-size: 15.5px; }
  .price-table td::before { content: attr(data-label); display: block; font-size: 11.5px; color: var(--muted); margin-bottom: 1px; }
  .price-table tr td:first-child::before { display: none; }
  .price-table .price { font-size: 19px; }
}
</style>
