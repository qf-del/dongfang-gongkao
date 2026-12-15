<template>
  <div>
    <div class="page-card">
      <h3 class="page-title">考试报名登记</h3>
      <p class="page-sub">提交后进入「待审核」，管理员审核通过后可在下方看到完整状态流转记录。</p>
      <el-form :model="form" label-width="100px" style="max-width:760px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="真实姓名"><el-input v-model="form.realName" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="学号"><el-input v-model="form.studentNo" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="学院">
            <el-select v-model="form.college" style="width:100%" @change="onCollegeChange">
              <el-option v-for="c in collegeNames" :key="c" :label="c" :value="c" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="专业">
            <el-select v-if="majorOptions.length" v-model="form.major" style="width:100%">
              <el-option v-for="m in majorOptions" :key="m" :label="m" :value="m" />
            </el-select>
            <el-input v-else v-model="form.major" placeholder="请填写专业名称" />
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="年级">
            <el-select v-model="form.grade" style="width:100%">
              <el-option v-for="g in grades" :key="g" :label="g" :value="g" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="班级"><el-input v-model="form.className" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="手机号"><el-input v-model="form.phone" maxlength="11" /></el-form-item></el-col>
          <el-col :span="12">
            <el-form-item label="意向岗位">
              <el-select v-model="form.targetPost" style="width:100%">
                <el-option v-for="p in posts" :key="p" :label="p" :value="p" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
          </el-col>
        </el-row>
        <el-button type="primary" :loading="submitting" @click="submit">提交报名</el-button>
        <el-button @click="loadMine">刷新我的报名</el-button>
      </el-form>
    </div>

    <div class="page-card">
      <h3 class="page-title">我的报名记录</h3>
      <el-empty v-if="!mine.length" description="还没有提交报名" />
      <el-table v-else :data="mine" stripe>
        <el-table-column prop="realName" label="姓名" width="90" />
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="college" label="学院" min-width="140" />
        <el-table-column prop="targetPost" label="意向岗位" width="100" />
        <el-table-column prop="createdAt" label="提交时间" width="170">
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

    <el-dialog v-model="auditVisible" title="审核流转记录" width="560px">
      <el-timeline>
        <el-timeline-item v-for="a in auditList" :key="a.id" :timestamp="fmt(a.createdAt)" placement="top">
          <b>{{ statusText(a.fromStatus) }} → {{ statusText(a.toStatus) }}</b>
          <span style="color:#8a94a6; margin-left:8px">{{ a.operator }}</span>
          <p style="margin:4px 0 0; color:#5b6577">{{ a.remark || '—' }}</p>
        </el-timeline-item>
      </el-timeline>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { registrationApi } from '../api'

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
const form = reactive({
  realName: '', studentNo: '', college: '信息工程学院', major: '计算机科学与技术',
  grade: '2024级', className: '计科3班', phone: '', targetPost: '国考', remark: ''
})
const majorOptions = computed(() => COLLEGE_MAJORS[form.college] || [])
const onCollegeChange = () => { form.major = majorOptions.value[0] || '' }
const mine = ref([])
const submitting = ref(false)
const auditVisible = ref(false)
const auditList = ref([])

const statusText = (s) => ({ PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回', NONE: '初始' }[s] || s || '—')
const statusType = (s) => ({ PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }[s] || 'info')
const fmt = (v) => (v ? String(v).replace('T', ' ').slice(0, 16) : '')

const loadMine = async () => {
  mine.value = (await registrationApi.my()).data || []
}

const submit = async () => {
  submitting.value = true
  try {
    await registrationApi.submit(form)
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

onMounted(loadMine)
</script>
