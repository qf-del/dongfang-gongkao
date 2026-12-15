<template>
  <div>
    <div class="page-card">
      <h3 class="page-title">报名审核</h3>
      <p class="page-sub">支持关键字（姓名/学号/手机号）、状态、学院、意向岗位组合筛选，结果可一键导出 Excel</p>
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="姓名 / 学号 / 手机号" clearable style="width:220px" @keyup.enter="search" />
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width:140px">
          <el-option label="待审核" value="PENDING" />
          <el-option label="已通过" value="APPROVED" />
          <el-option label="已驳回" value="REJECTED" />
        </el-select>
        <el-select v-model="query.college" placeholder="全部学院" clearable style="width:180px">
          <el-option v-for="c in colleges" :key="c" :label="c" :value="c" />
        </el-select>
        <el-select v-model="query.targetPost" placeholder="全部岗位" clearable style="width:140px">
          <el-option v-for="p in posts" :key="p" :label="p" :value="p" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <el-button type="success" plain @click="exportExcel">导出 Excel</el-button>
      </div>

      <el-table :data="list" stripe v-loading="loading">
        <el-table-column prop="realName" label="姓名" width="90" />
        <el-table-column prop="studentNo" label="学号" width="110" />
        <el-table-column prop="college" label="学院" min-width="130" />
        <el-table-column prop="major" label="专业" min-width="140" show-overflow-tooltip />
        <el-table-column prop="className" label="班级" width="100" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="targetPost" label="意向岗位" width="100" />
        <el-table-column label="提交时间" width="160">
          <template #default="{ row }">{{ fmt(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="96">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="success" :disabled="row.status !== 'PENDING'" @click="openReview(row, 'APPROVED')">通过</el-button>
            <el-button link type="danger" :disabled="row.status !== 'PENDING'" @click="openReview(row, 'REJECTED')">驳回</el-button>
            <el-button link type="primary" @click="showAudit(row.id)">流水</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        style="margin-top:16px; justify-content:flex-end"
        layout="total, sizes, prev, pager, next"
        :total="total"
        :page-size="query.pageSize"
        :current-page="query.pageNum"
        :page-sizes="[5, 10, 20, 50]"
        @current-change="(p) => { query.pageNum = p; load() }"
        @size-change="(s) => { query.pageSize = s; query.pageNum = 1; load() }"
      />
    </div>

    <el-dialog v-model="reviewVisible" :title="reviewForm.status === 'APPROVED' ? '通过报名' : '驳回报名'" width="480px">
      <p style="color:#5b6577; margin-top:0">
        {{ reviewTarget.realName }}（{{ reviewTarget.studentNo }}）— {{ reviewForm.status === 'APPROVED' ? '通过后学员可查看到审核结果' : '请填写驳回原因，便于学员修改后重新提交' }}
      </p>
      <el-input v-model="reviewForm.remark" type="textarea" :rows="3" placeholder="审核意见" />
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReview">确认提交</el-button>
      </template>
    </el-dialog>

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
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi, registrationApi } from '../../api'

const posts = ['国考', '省考', '事业单位', '烟草', '选调生', '西部计划']
const query = reactive({ keyword: '', status: '', college: '', targetPost: '', pageNum: 1, pageSize: 10 })
const list = ref([])
const total = ref(0)
const colleges = ref([])
const loading = ref(false)

const reviewVisible = ref(false)
const reviewTarget = ref({})
const reviewForm = reactive({ status: 'APPROVED', remark: '' })
const submitting = ref(false)

const auditVisible = ref(false)
const auditList = ref([])

const statusText = (s) => ({ PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回', NONE: '初始' }[s] || s || '—')
const statusType = (s) => ({ PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }[s] || 'info')
const fmt = (v) => (v ? String(v).replace('T', ' ').slice(0, 16) : '')

const load = async () => {
  loading.value = true
  try {
    const res = await adminApi.registrations({ ...query })
    list.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const search = () => {
  query.pageNum = 1
  load()
}

const reset = () => {
  Object.assign(query, { keyword: '', status: '', college: '', targetPost: '', pageNum: 1 })
  load()
}

const openReview = (row, status) => {
  reviewTarget.value = row
  reviewForm.status = status
  reviewForm.remark = status === 'APPROVED' ? '资料审核通过，请留意后续模考通知' : ''
  reviewVisible.value = true
}

const submitReview = async () => {
  submitting.value = true
  try {
    await adminApi.review(reviewTarget.value.id, { ...reviewForm })
    ElMessage.success('审核完成')
    reviewVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

const showAudit = async (id) => {
  auditList.value = (await registrationApi.audit(id)).data || []
  auditVisible.value = true
}

const exportExcel = async () => {
  const res = await adminApi.exportExcel({
    keyword: query.keyword || undefined,
    status: query.status || undefined,
    college: query.college || undefined,
    targetPost: query.targetPost || undefined
  })
  const blob = new Blob([res.data], {
    type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
  })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `东方公考报名名单_${new Date().toISOString().slice(0, 10)}.xlsx`
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('已开始下载 Excel')
}

onMounted(async () => {
  await load()
  colleges.value = (await adminApi.colleges()).data || []
})
</script>
