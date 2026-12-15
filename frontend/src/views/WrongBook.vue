<template>
  <div>
    <div class="page-card">
      <h3 class="page-title">我的错题本</h3>
      <p class="page-sub">只保留「答错且之后没有再答对」的题目，答对后会自动从错题本移除。</p>
      <el-empty v-if="!list.length" description="暂时没有错题，继续保持" />
      <div v-else class="list">
        <el-card v-for="q in list" :key="q.id" shadow="hover" class="item">
          <div class="head">
            <el-tag effect="plain">{{ q.category }}</el-tag>
            <el-tag type="info" effect="plain" size="small">正确答案 {{ q.answer }}</el-tag>
          </div>
          <p class="stem">{{ q.stem }}</p>
          <p class="opt">A. {{ q.optionA }}</p>
          <p class="opt">B. {{ q.optionB }}</p>
          <p class="opt">C. {{ q.optionC }}</p>
          <p class="opt">D. {{ q.optionD }}</p>
          <el-collapse>
            <el-collapse-item title="查看解析">
              <div style="line-height:1.8">{{ q.analysis || '暂无解析' }}</div>
            </el-collapse-item>
          </el-collapse>
        </el-card>
      </div>
      <el-pagination
        v-if="total > pageSize"
        style="margin-top:16px; justify-content:flex-end"
        layout="prev, pager, next, total"
        :total="total" :page-size="pageSize" :current-page="pageNum"
        @current-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { practiceApi } from '../api'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 5

const load = async (page = 1) => {
  pageNum.value = page
  const res = await practiceApi.wrongBook({ pageNum: page, pageSize })
  list.value = res.data.list || []
  total.value = res.data.total || 0
}

onMounted(() => load(1))
</script>

<style scoped>
.list { display: grid; gap: 14px; }
.head { display: flex; gap: 8px; margin-bottom: 8px; }
.stem { font-size: 15px; line-height: 1.7; margin: 0 0 8px; }
.opt { color: #4b5563; margin: 2px 0; font-size: 14px; }
/* responsive-3end */
@media (max-width: 767px) {
  .stem { font-size: 14.5px; }
  .opt { font-size: 13px; }
}
</style>
