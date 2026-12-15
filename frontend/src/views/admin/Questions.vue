<template>
  <div>
    <div class="page-card">
      <h3 class="page-title">题库管理</h3>
      <p class="page-sub">新增、编辑、删除题目；学员端刷题组卷会从启用状态的题目中随机抽取</p>
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="题干 / 解析关键字" clearable style="width:220px" @keyup.enter="search" />
        <el-select v-model="query.category" placeholder="全部模块" clearable style="width:150px">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
        </el-select>
        <el-select v-model="query.difficulty" placeholder="全部难度" clearable style="width:130px">
          <el-option label="简单" :value="1" />
          <el-option label="中等" :value="2" />
          <el-option label="困难" :value="3" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button type="success" @click="openCreate">新增题目</el-button>
      </div>

      <el-table :data="list" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="category" label="模块" width="110" />
        <el-table-column label="难度" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.difficulty === 3 ? 'danger' : row.difficulty === 2 ? 'warning' : 'success'">
              {{ difficultyText(row.difficulty) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="stem" label="题干" min-width="320" show-overflow-tooltip />
        <el-table-column prop="answer" label="答案" width="80" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        style="margin-top:16px; justify-content:flex-end"
        layout="total, prev, pager, next"
        :total="total"
        :page-size="query.pageSize"
        :current-page="query.pageNum"
        @current-change="(p) => { query.pageNum = p; load() }"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑题目' : '新增题目'" width="680px">
      <el-form :model="form" label-width="90px">
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="模块">
              <el-select v-model="form.category" style="width:100%">
                <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="难度">
              <el-select v-model="form.difficulty" style="width:100%">
                <el-option label="简单" :value="1" />
                <el-option label="中等" :value="2" />
                <el-option label="困难" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="题干"><el-input v-model="form.stem" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="选项 A"><el-input v-model="form.optionA" /></el-form-item>
        <el-form-item label="选项 B"><el-input v-model="form.optionB" /></el-form-item>
        <el-form-item label="选项 C"><el-input v-model="form.optionC" /></el-form-item>
        <el-form-item label="选项 D"><el-input v-model="form.optionD" /></el-form-item>
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="答案">
              <el-select v-model="form.answer" style="width:100%">
                <el-option v-for="a in ['A', 'B', 'C', 'D']" :key="a" :label="a" :value="a" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="16">
            <el-form-item label="状态">
              <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="解析"><el-input v-model="form.analysis" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '../../api'

const categories = ['言语理解', '数量关系', '判断推理', '资料分析', '常识判断']
const query = reactive({ keyword: '', category: '', difficulty: null, pageNum: 1, pageSize: 10 })
const list = ref([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)

const emptyForm = () => ({
  id: null, category: '言语理解', difficulty: 1, stem: '',
  optionA: '', optionB: '', optionC: '', optionD: '',
  answer: 'A', analysis: '', status: 1
})
const form = reactive(emptyForm())

const difficultyText = (d) => ({ 1: '简单', 2: '中等', 3: '困难' }[d] || '—')

const load = async () => {
  loading.value = true
  try {
    const res = await adminApi.questions({
      keyword: query.keyword || undefined,
      category: query.category || undefined,
      difficulty: query.difficulty || undefined,
      pageNum: query.pageNum,
      pageSize: query.pageSize
    })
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

const openCreate = () => {
  Object.assign(form, emptyForm())
  dialogVisible.value = true
}

const openEdit = (row) => {
  Object.assign(form, emptyForm(), row)
  dialogVisible.value = true
}

const save = async () => {
  saving.value = true
  try {
    if (form.id) {
      await adminApi.updateQuestion(form.id, { ...form })
      ElMessage.success('题目已更新')
    } else {
      await adminApi.createQuestion({ ...form })
      ElMessage.success('题目已新增')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除题目 #${row.id} 吗？`, '删除确认', { type: 'warning' })
  await adminApi.deleteQuestion(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
