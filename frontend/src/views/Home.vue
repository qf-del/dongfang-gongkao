<template>
  <div class="page">
    <section class="hero">
      <div class="container hero-grid">
        <div>
          <span class="eyebrow">ORIENTAL CIVIL SERVICE · YANGLIN CAMPUS</span>
          <h1>先把名报了<br><em>再把题刷了</em></h1>
          <p class="lead">东方公考杨林校区这一页就够用：报名表在站内填，班型、课表、老师在下面；报完名顺手点「刷题」，五大模块、模考、错题本都在里面，不用再装 App、也不用跳别的网站。</p>
          <div class="hero-actions">
            <router-link class="btn btn-main" to="/registration"><span>填报名表</span></router-link>
            <router-link class="btn btn-ghost" to="/practice"><span>去刷题</span></router-link>
          </div>
        </div>
        <aside class="seal-card">
          <div class="seal-logo"><img src="/logo.png" alt="东方公考 点师成金" width="230" height="29" /></div>
          <h3>滇院 · 杨林校区</h3>
          <p>滇池学院杨林校区学生活动中心<br />东方公考办公室</p>
          <div class="seal-stat">
            <div><span>14</span><small>年本土办学</small></div>
            <div><span>5</span><small>大刷题模块</small></div>
            <div><span>50</span><small>道内置题库</small></div>
          </div>
        </aside>
      </div>
    </section>

    <section class="entry">
      <div class="container entry-grid">
        <router-link class="card entry-card" to="/registration">
          <span class="tag">校内备考 · 免费试听</span>
          <h3>东方公考报名</h3>
          <p>姓名、手机号、方向、班型六项填完即提交，我们按你留的时间联系你确认试听。</p>
          <div class="acts">
            <span class="btn btn-main btn-sm"><span>去填报名表</span></span>
            <span class="btn btn-ghost btn-sm"><span>看班型收费</span></span>
          </div>
        </router-link>
        <router-link class="card entry-card" to="/practice">
          <span class="tag alt">随身练 · 免安装</span>
          <h3>公考随身练 · 刷题</h3>
          <p>行测五大模块专项、30 题全真模考、错题本与收藏、学习统计，还有 1v1 对战与 AI 陪练。</p>
          <div class="acts">
            <span class="btn btn-dark btn-sm"><span>开始刷题</span></span>
            <span class="btn btn-ghost btn-sm"><span>模拟考试</span></span>
          </div>
        </router-link>
        <router-link class="card entry-card" to="/my-stats">
          <span class="tag" style="background:#e9f0e6;color:#31563f">AI 诊断 · 本机运行</span>
          <h3>AI 学习诊断</h3>
          <p>五个模块的正确率填进去，按提分空间排一条两周计划；题干照片先查清不清楚；报考条件提前筛一遍。</p>
          <div class="acts">
            <span class="btn btn-dark btn-sm"><span>去做诊断</span></span>
          </div>
        </router-link>
      </div>
    </section>

    <section class="section">
      <div class="container">
        <div class="sec-head">
          <div><span class="eyebrow">WHAT YOU GET</span><h2>报名与刷题，一条路走完</h2></div>
          <p>两件事都在这个站里，顶部导航或首页卡片直接切换，不跳外站。</p>
        </div>
        <div class="grid3">
          <div class="feature"><span class="idx">01 / 报名</span><h4>站内填表</h4><p>姓名、手机、学校年级、考试方向、班型、联系时间，六项提交即可。</p></div>
          <div class="feature"><span class="idx">02 / 报名</span><h4>班型摆在明面</h4><p>七档长期班+冲刺价的覆盖范围、有效期、收费、赠课一次看全。</p></div>
          <div class="feature"><span class="idx">03 / 报名</span><h4>校内授课</h4><p>真也课堂在教学楼内，晚课加周末，不用往返市区。</p></div>
          <div class="feature"><span class="idx">04 / 刷题</span><h4>五大模块</h4><p>常识、言语、数量、判断、资料，每块 10 题，按模块刷薄弱项。</p></div>
          <div class="feature"><span class="idx">05 / 刷题</span><h4>模考与错题本</h4><p>30 题全真模考计时判定，错题自动入库，可重刷、可收藏。</p></div>
          <div class="feature"><span class="idx">06 / 刷题</span><h4>对战与 AI 陪练</h4><p>同局两台设备输房间号 1v1；没对手就用 AI 陪练单机开打。</p></div>
        </div>
      </div>
    </section>

    <section class="section tight">
      <div class="container">
        <div class="card contact-card">
          <div>
            <h3 style="margin:0 0 10px;font-size:18px">咨询与报名联系</h3>
            <div class="contacts">
              <div class="contact-row" v-for="c in contacts" :key="c.n">
                <b>{{ c.n }}</b>
                <a :href="'tel:' + c.tel">{{ c.tel }}</a>
                <button type="button" @click="copyWx(c.wx, c.n)">微信 {{ c.wx }}</button>
              </div>
            </div>
            <p class="mini" style="margin:10px 0 0">地址：滇池学院杨林校区学生活动中心东方公考办公室</p>
          </div>
          <div style="display:flex;gap:10px;flex-wrap:wrap">
            <router-link class="btn btn-main btn-sm" to="/registration"><span>填报名表</span></router-link>
          </div>
        </div>
      </div>
    </section>

    <section class="section tight">
      <div class="container grid2">
        <div class="card">
          <h3 class="blk-title">我的备考数据</h3>
          <p class="mini">来自后端统计接口 /api/practice/stats</p>
          <div class="stat-grid">
            <div class="stat-box"><div class="label">累计答题</div><div class="value">{{ stats.total || 0 }}</div></div>
            <div class="stat-box green"><div class="label">正确率</div><div class="value">{{ stats.accuracy || 0 }}%</div></div>
            <div class="stat-box orange"><div class="label">错题待复习</div><div class="value">{{ stats.wrongBookCount || 0 }}</div></div>
            <div class="stat-box purple"><div class="label">在线题量</div><div class="value">{{ summary.questionCount || 0 }}</div></div>
          </div>
        </div>
        <div class="card">
          <h3 class="blk-title">站内公告</h3>
          <p class="mini">来自后端接口 /api/public/announcements</p>
          <el-empty v-if="!announcements.length" description="暂无公告" :image-size="60" />
          <div v-else class="ann-list">
            <div v-for="a in announcements" :key="a.id" class="ann-item">
              <b>{{ a.title }}</b>
              <span class="mini">{{ fmt(a.createdAt) }}</span>
              <p>{{ a.content }}</p>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { practiceApi, publicApi } from '../api'

const stats = ref({})
const summary = ref({})
const announcements = ref([])
const fmt = (v) => (v ? String(v).replace('T', ' ').slice(0, 16) : '')

onMounted(async () => {
  try { announcements.value = (await publicApi.announcements()).data || [] } catch (e) { announcements.value = [] }
  try { summary.value = (await publicApi.summary()).data || {} } catch (e) { summary.value = {} }
  try { stats.value = (await practiceApi.stats()).data || {} } catch (e) { stats.value = {} }
})

const contacts = [
  { n: '康耳总', tel: '18987857175', wx: 'kccydk' },
  { n: '钱不飞', tel: '18388566649', wx: 'wxid_659yorut6elg22' },
  { n: '吴民土', tel: '15288616575', wx: 'ABC262758922' }
]

const copyWx = async (wx, who) => {
  try {
    await navigator.clipboard.writeText(wx)
    ElMessage.success('已复制' + who + '的微信：' + wx)
  } catch (e) {
    const t = document.createElement('textarea')
    t.value = wx
    t.style.position = 'fixed'
    t.style.opacity = '0'
    document.body.appendChild(t)
    t.select()
    try { document.execCommand('copy'); ElMessage.success('已复制' + who + '的微信：' + wx) } catch (err) { ElMessage.warning('请手动添加微信：' + wx) }
    document.body.removeChild(t)
  }
}
</script>

<style scoped>
.page { margin: -28px -24px -48px; }
.container { width: 100%; max-width: 1160px; margin: 0 auto; padding: 0 24px; }
.mini { font-size: 12.5px; color: var(--muted); line-height: 1.7; }
.eyebrow { font-size: 11.5px; letter-spacing: .22em; color: var(--brand-deep); font-weight: 500; text-transform: uppercase; }

.btn {
  display: inline-flex; align-items: center; justify-content: center; gap: 8px; padding: 11px 20px;
  border-radius: 999px; border: 1px solid transparent; font-size: 14.5px; font-weight: 500;
  transition: .2s; white-space: nowrap; background: none; cursor: pointer;
}
.btn-main { background: var(--brand); color: #fffdf8; box-shadow: 0 10px 22px rgba(224, 74, 32, .24); }
.btn-main:hover { background: var(--brand-deep); transform: translateY(-1px); }
.btn-ghost { background: var(--paper); color: var(--ink); border-color: var(--line-strong); }
.btn-ghost:hover { border-color: var(--brand); color: var(--brand-deep); }
.btn-dark { background: var(--ink); color: #fffdf8; }
.btn-dark:hover { background: #2b2620; }
.btn-sm { padding: 8px 15px; font-size: 13.5px; }

.hero { padding: 58px 0 30px; }
.hero-grid { display: grid; grid-template-columns: 1.1fr .9fr; gap: 46px; align-items: center; }
.hero h1 { font-size: clamp(31px, 4.4vw, 50px); line-height: 1.25; margin: 14px 0 0; font-weight: 900; letter-spacing: -.01em; }
.hero h1 em { font-style: normal; color: var(--brand); }
.hero p.lead { margin: 18px 0 0; font-size: 16.5px; color: var(--ink-soft); max-width: 520px; }
.hero-actions { display: flex; gap: 12px; margin-top: 26px; flex-wrap: wrap; }

.seal-card { background: var(--paper); border: 1px solid var(--line); border-radius: 26px; padding: 24px; box-shadow: var(--shadow); position: relative; }
.seal-card:before { content: ""; position: absolute; inset: 10px; border: 1px dashed var(--line-strong); border-radius: 20px; pointer-events: none; }
.seal-logo { background: #fffdf8; border: 1px solid var(--line); border-radius: 12px; padding: 13px 16px; margin: 2px 0 14px; position: relative; z-index: 1; }
.seal-logo img { max-width: 230px; margin: 0 auto; object-fit: contain; display: block; }
.seal-card h3 { margin: 0; text-align: center; font-size: 18px; position: relative; z-index: 1; font-family: var(--serif); }
.seal-card p { margin: 6px 0 0; text-align: center; font-size: 13px; color: var(--muted); position: relative; z-index: 1; }
.seal-stat { display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px; margin-top: 18px; text-align: center; position: relative; z-index: 1; }
.seal-stat div span { display: block; font-family: var(--serif); font-size: 19px; font-weight: 700; color: var(--brand-deep); }
.seal-stat div small { display: block; font-size: 11.5px; color: var(--muted); margin-top: 2px; }

.entry { padding: 12px 0 4px; }
.entry-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 18px; }
.card { background: var(--paper); border: 1px solid var(--line); border-radius: var(--radius); padding: 26px; box-shadow: var(--shadow-sm); transition: .22s; }
.card:hover { transform: translateY(-3px); box-shadow: var(--shadow); border-color: var(--line-strong); }
.entry-card { display: flex; flex-direction: column; min-height: 224px; }
.entry-card .tag { display: inline-flex; align-items: center; gap: 6px; align-self: flex-start; padding: 5px 11px; border-radius: 999px; font-size: 12px; font-weight: 500; background: var(--brand-soft); color: var(--brand-deep); }
.entry-card .tag.alt { background: #e6f1ef; color: #0d5a51; }
.entry-card h3 { margin: 14px 0 6px; font-size: 24px; font-family: var(--serif); }
.entry-card p { margin: 0; color: var(--ink-soft); font-size: 14px; max-width: 430px; }
.entry-card .acts { display: flex; gap: 10px; margin-top: auto; padding-top: 20px; flex-wrap: wrap; }

.section { padding: 50px 0; }
.section.tight { padding: 32px 0; }
.sec-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 20px; margin-bottom: 24px; flex-wrap: wrap; }
.sec-head h2 { margin: 6px 0 0; font-size: clamp(23px, 2.9vw, 31px); font-family: var(--serif); }
.sec-head p { margin: 0; color: var(--muted); font-size: 14px; max-width: 520px; }
.grid3 { display: grid; grid-template-columns: repeat(3, 1fr); gap: 18px; }
.feature { background: var(--paper); border: 1px solid var(--line); border-radius: var(--radius-sm); padding: 19px; }
.feature h4 { margin: 0 0 6px; font-size: 15.5px; }
.feature p { margin: 0; font-size: 13.5px; color: var(--ink-soft); }
.feature .idx { font-family: var(--serif); font-size: 12.5px; color: var(--brand); letter-spacing: .08em; margin-bottom: 6px; display: block; }

.contact-card { display: flex; align-items: center; gap: 20px; flex-wrap: wrap; justify-content: space-between; }
.contacts { display: flex; flex-direction: column; gap: 7px; }
.contact-row { display: flex; align-items: center; gap: 7px; flex-wrap: wrap; font-size: 12.5px; line-height: 1.5; color: var(--ink-soft); }
.contact-row b { font-weight: 600; color: var(--ink); flex: 0 0 auto; min-width: 48px; }
.contact-row a { color: var(--brand-deep); font-variant-numeric: tabular-nums; }
.contact-row button { background: none; border: 1px dashed var(--line-strong); border-radius: 999px; padding: 2px 9px; font-size: 11.5px; color: var(--muted); transition: .15s; cursor: pointer; }
.contact-row button:hover { border-color: var(--brand); color: var(--brand-deep); }

.grid2 { display: grid; grid-template-columns: 1fr 1fr; gap: 18px; }
.blk-title { margin: 0 0 4px; font-size: 18px; font-family: var(--serif); }
.stat-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 10px; margin-top: 14px; }
.stat-box { border-radius: 12px; padding: 13px 14px; background: linear-gradient(135deg, #e04a20, #f07b4e); color: #fffdf8; }
.stat-box.green { background: linear-gradient(135deg, #0f6b60, #2f9488); }
.stat-box.orange { background: linear-gradient(135deg, #b8791f, #dfa04a); }
.stat-box.purple { background: linear-gradient(135deg, #6f4b8c, #9a76b5); }
.stat-box .label { font-size: 12px; opacity: .92; }
.stat-box .value { font-family: var(--serif); font-size: 21px; font-weight: 700; margin-top: 4px; }
.ann-list { display: flex; flex-direction: column; gap: 10px; margin-top: 12px; }
.ann-item { border-bottom: 1px dashed var(--line); padding-bottom: 9px; }
.ann-item p { margin: 4px 0 0; font-size: 13.5px; color: var(--ink-soft); line-height: 1.75; }

@media (max-width: 960px) {
  .hero-grid { grid-template-columns: 1fr; gap: 28px; }
  .hero { padding: 36px 0 24px; }
  .grid3 { grid-template-columns: 1fr; }
  .grid2 { grid-template-columns: 1fr; }
}
@media (max-width: 900px) {
  .page { margin: -18px -14px -32px; }
  .container { padding: 0 16px; }
}
@media (max-width: 860px) {
  .entry-grid { grid-template-columns: 1fr; }
}
@media (max-width: 600px) {
  .hero { padding: 26px 0 18px; }
  .hero h1 { font-size: 31px; }
  .hero p.lead { font-size: 14.5px; }
  .hero-actions .btn { flex: 1; justify-content: center; }
  .seal-card { padding: 18px; border-radius: 20px; }
  .section { padding: 32px 0; }
  .section.tight { padding: 20px 0; }
  .card, .entry-card { padding: 18px; }
  .entry-card h3 { font-size: 20px; }
}
</style>
