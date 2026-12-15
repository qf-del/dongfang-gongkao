<template>
  <div>
    <div class="page-card">
      <h3 class="page-title">学员管理</h3>
      <p class="page-sub">查看全部注册学员，支持按邮箱/昵称/手机号模糊搜索与角色筛选</p>
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="邮箱 / 昵称 / 手机号" clearable style="width:240px" @keyup.enter="search" />
        <el-select v-model="query.role" placeholder="全部角色" clearable style="width:150px">
          <el-option label="管理员" value="ADMIN" />
          <el-option label="学员" value="STUDENT" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>

      <el-table :data="list" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="220" />
        <el-table-column prop="phone" label="手机号" width="130">
          <template #default="{ row }">{{ row.phone || '—' }}</template>
        </el-table-column>
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'success'" effect="plain">
              {{ row.role === 'ADMIN' ? '管理员' : '学员' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="170">
          <template #default="{ row }">{{ fmt(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="最近登录" width="170">
          <template #default="{ row }">{{ fmt(row.lastLoginAt) }}</template>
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { adminApi } from '../../api'

const query = reactive({ keyword: '', role: '', pageNum: 1, pageSize: 10 })
const list = ref([])
const total = ref(0)
const loading = ref(false)

const fmt = (v) => (v ? String(v).replace('T', ' ').slice(0, 16) : '—')

const load = async () => {
  loading.value = true
  try {
    const res = await adminApi.users({ ...query })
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
  Object.assign(query, { keyword: '', role: '', pageNum: 1 })
  load()
}

onMounted(load)
</script>
