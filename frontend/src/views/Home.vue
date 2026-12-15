<template>
  <div class="home">
    <!-- 首屏 -->
    <section class="hero">
      <div class="hero-left">
        <div class="eyebrow">ORIENTAL CIVIL SERVICE · YANGLIN CAMPUS</div>
        <h1 class="hero-title">先把名报了<br /><span>再把题刷了</span></h1>
        <p class="hero-sub">
          东方公考杨林校区这一页就够用：报名表在站内填，班型、课表、老师
          在下面；报完名顺手点「刷题」，五大模块、模考、错题本都在里面，
          不用再装 App、也不用跳别的网站。
        </p>
        <div class="hero-btns">
          <button class="btn solid" @click="go('/registration')">填报名表</button>
          <button class="btn ghost" @click="go('/practice')">去刷题</button>
        </div>
      </div>

      <aside class="hero-card">
        <div class="brand-strip">
          <span class="strip-lines">≡</span>
          <span class="strip-name"><i>点</i>师成金</span>
          <span class="strip-div"></span>
          <span class="strip-logo">东方公考</span>
        </div>
        <div class="campus">滇院 · 杨林校区</div>
        <div class="campus-sub">滇池学院杨林校区学生活动中心<br />东方公考办公室</div>
        <div class="campus-stats">
          <div v-for="s in campusStats" :key="s.label">
            <div class="num">{{ s.value }}</div>
            <div class="cap">{{ s.label }}</div>
          </div>
        </div>
      </aside>
    </section>

    <!-- 三张入口卡 -->
    <section class="entries">
      <article class="entry">
        <span class="tag orange">校内备考 · 免费试听</span>
        <h3>东方公考报名</h3>
        <p>姓名、手机号、方向、班型六项填完即提交，我们按你留的时间联系你确认试听。</p>
        <div class="entry-btns">
          <button class="btn solid sm" @click="go('/registration')">去填报名表</button>
          <button class="btn ghost sm" @click="go('/registration')">看班型收费</button>
        </div>
      </article>

      <article class="entry">
        <span class="tag teal">随身练 · 免安装</span>
        <h3>公考随身练 · 刷题</h3>
        <p>行测五大模块随机组卷、答对自动跳下一题、错题本与收藏、学习统计，还有错题重练与 AI 陪练。</p>
        <div class="entry-btns">
          <button class="btn dark sm" @click="go('/practice')">开始刷题</button>
          <button class="btn ghost sm" @click="go('/practice')">模拟考试</button>
        </div>
      </article>

      <article class="entry">
        <span class="tag teal">AI 诊断 · 本机运行</span>
        <h3>AI 学习诊断</h3>
        <p>五个模块的正确率填进去，按提分空间排一条两周计划；题干照片先查清不清楚；报考条件提前筛一遍。</p>
        <div class="entry-btns">
          <button class="btn dark sm" @click="go('/my-stats')">去做诊断</button>
        </div>
      </article>
    </section>

    <!-- 我的数据 + 公告 -->
    <section class="lower">
      <div class="page-card">
        <h3 class="page-title">我的备考数据</h3>
        <p class="page-sub">{{ user.nickname || '同学' }}，当前目标：{{ targetText }}</p>
        <div class="stat-grid">
          <div class="stat-box"><div class="label">累计答题</div><div class="value">{{ stats.total || 0 }}</div></div>
          <div class="stat-box green"><div class="label">正确率</div><div class="value">{{ stats.accuracy || 0 }}%</div></div>
          <div class="stat-box orange"><div class="label">错题待复习</div><div class="value">{{ stats.wrongBookCount || 0 }}</div></div>
          <div class="stat-box"><div class="label">距期末答辩</div><div class="value">{{ daysLeft }} 天</div></div>
        </div>
      </div>

      <div class="page-card">
        <h3 class="page-title">站内公告</h3>
        <p class="page-sub">管理员发布的考试与模考安排</p>
        <el-empty v-if="!announcements.length" description="暂无公告" />
        <el-timeline v-else>
          <el-timeline-item v-for="item in announcements" :key="item.id" :timestamp="fmt(item.createdAt)" placement="top">
            <b>{{ item.title }}</b>
            <p class="ann">{{ item.content }}</p>
          </el-timeline-item>
        </el-timeline>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { practiceApi, publicApi } from '../api'

const router = useRouter()
const user = JSON.parse(localStorage.getItem('gk_user') || '{}')
const stats = ref({})
const announcements = ref([])
const summary = ref({})

const campusStats = computed(() => [
  { value: '14', label: '年本土办学' },
  { value: String(summary.value.moduleCount || 5), label: '大刷题模块' },
  { value: String(summary.value.questionCount || 0), label: '道内置题库' }
])

const targetText = computed(() => (user.role === 'ADMIN' ? '管理站点运营' : '2028 应届上岸'))
const daysLeft = computed(() => {
  const target = new Date('2026-12-28')
  return Math.max(0, Math.ceil((target - new Date()) / 86400000))
})
const fmt = (v) => (v ? String(v).replace('T', ' ').slice(0, 16) : '')
const go = (p) => router.push(p)

onMounted(async () => {
  announcements.value = (await publicApi.announcements()).data || []
  try {
    summary.value = (await publicApi.summary()).data || {}
  } catch (e) {
    summary.value = {}
  }
  try {
    stats.value = (await practiceApi.stats()).data || {}
  } catch (e) {
    stats.value = {}
  }
})
</script>

<style scoped>
.home { display: flex; flex-direction: column; gap: 26px; }

/* 首屏 */
.hero {
  display: grid; grid-template-columns: 1fr 420px; gap: 34px; align-items: center;
  padding: 34px 8px 6px;
}
.eyebrow {
  font-size: 11px; letter-spacing: .22em; color: var(--brand-deep); opacity: .78;
  margin-bottom: 18px;
}
.hero-title {
  font-family: var(--serif); font-size: 62px; line-height: 1.12; margin: 0 0 18px;
  letter-spacing: .01em; font-weight: 800;
}
.hero-title span { color: var(--brand); }
.hero-sub {
  color: var(--ink-soft); font-size: 14.5px; line-height: 1.95; max-width: 520px; margin: 0 0 26px;
}
.hero-btns { display: flex; gap: 12px; }

.btn {
  border: 1px solid transparent; border-radius: 999px; cursor: pointer;
  font-size: 14.5px; padding: 11px 26px; transition: .18s; font-family: inherit;
}
.btn.solid { background: var(--brand); color: #fffdf8; box-shadow: 0 10px 22px rgba(224, 74, 32, .24); }
.btn.solid:hover { background: var(--brand-deep); }
.btn.ghost { background: transparent; border-color: var(--line-strong); color: var(--ink); }
.btn.ghost:hover { border-color: var(--brand); color: var(--brand-deep); }
.btn.dark { background: #22201c; color: #fffdf8; }
.btn.dark:hover { background: #000; }
.btn.sm { padding: 9px 18px; font-size: 13px; }

.hero-card {
  background: var(--paper); border: 1px dashed var(--line-strong); border-radius: 22px;
  padding: 22px 22px 26px; box-shadow: 0 18px 40px rgba(46, 33, 20, .06);
}
.brand-strip {
  display: flex; align-items: center; justify-content: center; gap: 10px;
  border: 1px solid var(--line); border-radius: 12px; padding: 12px 14px; margin-bottom: 20px;
  background: #fff;
}
.strip-lines { color: var(--brand); font-size: 18px; letter-spacing: -2px; }
.strip-name { font-family: var(--serif); font-size: 17px; font-weight: 700; color: var(--brand-deep); }
.strip-name i { font-style: normal; color: var(--brand); }
.strip-div { width: 1px; height: 18px; background: var(--line-strong); }
.strip-logo { font-family: var(--serif); font-size: 17px; font-weight: 700; letter-spacing: .04em; }
.campus { font-family: var(--serif); font-size: 21px; font-weight: 700; text-align: center; margin-bottom: 8px; }
.campus-sub { text-align: center; color: var(--muted); font-size: 12.5px; line-height: 1.9; }
.campus-stats { display: flex; justify-content: space-around; margin-top: 22px; }
.campus-stats .num { font-family: var(--serif); font-size: 27px; color: var(--brand); font-weight: 700; text-align: center; }
.campus-stats .cap { font-size: 11.5px; color: var(--muted); text-align: center; margin-top: 2px; }

/* 三张卡 */
.entries { display: grid; grid-template-columns: repeat(3, 1fr); gap: 18px; }
.entry {
  background: var(--paper); border: 1px solid var(--line); border-radius: 20px;
  padding: 22px 22px 24px; display: flex; flex-direction: column;
}
.entry h3 { font-family: var(--serif); font-size: 21px; margin: 14px 0 10px; }
.entry p { color: var(--ink-soft); font-size: 13.5px; line-height: 1.85; flex: 1; }
.entry-btns { display: flex; gap: 10px; margin-top: 18px; flex-wrap: wrap; }
.tag {
  align-self: flex-start; font-size: 11.5px; padding: 4px 12px; border-radius: 999px;
}
.tag.orange { background: var(--brand-soft); color: var(--brand-deep); }
.tag.teal { background: #e6f1ee; color: var(--accent); }

/* 下部 */
.lower { display: grid; grid-template-columns: 1fr 1fr; gap: 18px; }
.ann { color: #5b6577; margin: 6px 0 0; font-size: 13.5px; line-height: 1.8; }

@media (max-width: 1000px) {
  .hero { grid-template-columns: 1fr; }
  .hero-title { font-size: 42px; }
  .entries, .lower { grid-template-columns: 1fr; }
}
/* responsive-3end */
@media (max-width: 600px) {
  .hero { gap: 16px; }
  .hero-title { font-size: 30px; line-height: 1.28; }
  .entries { gap: 10px; }
  .lower { gap: 10px; }
  .ann { font-size: 12.5px; }
}
</style>
