<template>
  <div class="portal">
    <header class="ph">
      <div class="wrap ph-in">
        <div class="brand">
          <span class="mark">公</span>
          <div>
            <b>东方公考 · 杨林校区</b>
            <small>SITE MAP · 站点总入口</small>
          </div>
        </div>
        <div class="addr">8.137.213.6</div>
      </div>
    </header>

    <main class="wrap">
      <section class="intro">
        <span class="eyebrow">ORIENTAL CIVIL SERVICE · YANGLIN CAMPUS</span>
        <h1>一个页面，走完整站</h1>
        <p>云南大学滇池学院 2024 级计算机科学与技术 3 班 钱飞 ·《JavaEE 企业级开发》期末考查项目。下面是全部入口，学员与管理员分别按对应入口进入。</p>
        <div class="chips">
          <span>Spring Boot 4.1.3</span><span>Java 21</span><span>MySQL 8</span><span>Vue 3</span><span>Vite 5</span><span>Element Plus</span><span>Docker</span>
        </div>
      </section>

      <section class="grid">
        <a v-for="item in entries" :key="item.path" class="card" :class="item.tone" :href="item.path">
          <span class="idx">{{ item.idx }}</span>
          <h3>{{ item.title }}</h3>
          <p>{{ item.desc }}</p>
          <span class="go">进入 →</span>
        </a>
      </section>

      <section class="tips">
        <h2>使用说明</h2>
        <ul>
          <li>游客可直接填写报名表，不需登录；学员需用手机号或邮箱验证码登录。</li>
          <li>管理员在登录页底部「管理员登录 →」输入口令进入，可审核报名、导出 Excel、维护题库。</li>
          <li>刷题页答对自动跳下一题，答错停留可看解析；错题自动进错题本。</li>
        </ul>
      </section>
    </main>

    <footer class="pf">滇池学院杨林校区学生活动中心 东方公考办公室 · 本站仅用于课程作业演示</footer>
  </div>
</template>

<script setup>
const entries = [
  { idx: '01', title: '站点首页', desc: '品牌介绍、三大入口、课程与联系方式', path: '/home', tone: 'main' },
  { idx: '02', title: '报名表（免登录）', desc: '姓名、学号、专业、方向等一览提交，访客可填', path: '/apply', tone: 'main' },
  { idx: '03', title: '学员登录', desc: '手机号 / 邮箱验证码登录，也可用密码', path: '/login', tone: 'main' },
  { idx: '04', title: '刷题训练', desc: '五大模块随机组卷、答对自动跳题、即时判题', path: '/practice', tone: 'alt' },
  { idx: '05', title: '我的错题本', desc: '错题自动沉淀，按模块复习与重练', path: '/wrong-book', tone: 'alt' },
  { idx: '06', title: '我的学习数据', desc: '正确率趋势、模块分布、答题量统计', path: '/my-stats', tone: 'alt' },
  { idx: '07', title: '后台数据看板', desc: '报名与学习的四张 ECharts 图表', path: '/admin', tone: 'dark', admin: true },
  { idx: '08', title: '报名审核', desc: '状态流转与 Excel 导出（13 列）', path: '/admin/registrations', tone: 'dark', admin: true },
  { idx: '09', title: '题库管理', desc: '题目增删改查、模块与难度筛选', path: '/admin/questions', tone: 'dark', admin: true }
]
</script>

<style scoped>
.portal { min-height: 100vh; background: radial-gradient(circle at 8% 0%, #fdf8ee 0, transparent 46%), radial-gradient(circle at 92% 2%, #fbeade 0, transparent 40%), var(--bg); }
.wrap { width: 100%; max-width: 1080px; margin: 0 auto; padding: 0 20px; }

.ph { border-bottom: 1px solid var(--line); background: rgba(255, 253, 248, .72); backdrop-filter: blur(12px); position: sticky; top: 0; z-index: 10; }
.ph-in { display: flex; align-items: center; justify-content: space-between; height: 64px; gap: 12px; }
.brand { display: flex; align-items: center; gap: 10px; }
.mark { width: 34px; height: 34px; border-radius: 10px; display: grid; place-items: center; background: var(--brand); color: #fffdf8; font-family: var(--serif); font-size: 17px; font-weight: 700; }
.brand b { display: block; font-family: var(--serif); font-size: 17px; }
.brand small { display: block; font-size: 10.5px; letter-spacing: .12em; color: var(--muted); }
.addr { font-size: 12.5px; color: var(--muted); font-variant-numeric: tabular-nums; }

.intro { padding: 46px 0 26px; }
.eyebrow { font-size: 11.5px; letter-spacing: .22em; color: var(--brand-deep); font-weight: 500; }
.intro h1 { font-family: var(--serif); font-size: clamp(28px, 4vw, 42px); margin: 12px 0 10px; letter-spacing: -.01em; }
.intro p { margin: 0; color: var(--ink-soft); font-size: 14.5px; line-height: 1.85; max-width: 720px; }
.chips { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 16px; }
.chips span { font-size: 12px; color: var(--ink-soft); background: #faf6ec; border: 1px solid var(--line); border-radius: 999px; padding: 5px 11px; }

.grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; padding-bottom: 10px; }
.card { display: flex; flex-direction: column; background: var(--paper); border: 1px solid var(--line); border-radius: var(--radius); padding: 20px; box-shadow: var(--shadow-sm); transition: .2s; }
.card:hover { transform: translateY(-3px); box-shadow: var(--shadow); border-color: var(--line-strong); }
.card .idx { font-family: var(--serif); font-size: 12.5px; color: var(--brand); letter-spacing: .08em; }
.card h3 { font-family: var(--serif); font-size: 19px; margin: 10px 0 6px; }
.card p { margin: 0; font-size: 13px; color: var(--ink-soft); line-height: 1.75; flex: 1; }
.card .go { margin-top: 12px; font-size: 12.5px; color: var(--brand-deep); }
.card.alt .idx { color: var(--accent); }
.card.alt .go { color: var(--accent); }
.card.dark { background: #fffaf3; }
.card.dark .idx { color: #8a5a12; }

.tips { margin: 32px 0 20px; background: var(--paper); border: 1px solid var(--line); border-radius: var(--radius); padding: 22px 24px; }
.tips h2 { font-family: var(--serif); font-size: 18px; margin: 0 0 10px; }
.tips ul { margin: 0; padding-left: 18px; color: var(--ink-soft); font-size: 13.5px; line-height: 1.95; }

.pf { text-align: center; color: var(--muted); font-size: 12px; padding: 24px 20px 34px; }

@media (max-width: 900px) { .grid { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 600px) {
  .grid { grid-template-columns: 1fr; gap: 12px; }
  .intro { padding: 28px 0 18px; }
  .intro h1 { font-size: 28px; }
  .addr { display: none; }
  .card { padding: 16px; }
  .tips { padding: 16px; }
}
</style>
