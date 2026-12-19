<template>
  <div class="app">
    <div class="phone">
      <div class="splash">
        <img src="../assets/brand-icon.svg" alt="东方公考" class="logo" />
        <h1>东方公考</h1>
        <p class="sub">杨林校区 · 公考备考助手</p>
        <p class="slogan">先把名报了，再把题刷了</p>
      </div>

      <div class="actions">
        <a class="btn" :href="logged ? '/home' : '/login'">
          {{ logged ? '进入系统' : '登录 / 注册' }}
        </a>
        <a class="btn-ghost" href="/apply">游客直接报名</a>
      </div>

      <div class="foot">
        <p>手机号 / 邮箱验证码登录，首次自动注册</p>
        <p>云南大学滇池学院 ·《JavaEE 企业级开发》期末项目</p>
        <p class="ver">Spring Boot 4 · Vue 3 · MySQL 8</p>
      </div>
    </div>
  </div>
</template>

<script setup>
const logged = !!localStorage.getItem('gk_token')
</script>

<style scoped>
.app {
  min-height: 100vh; display: flex; align-items: center; justify-content: center;
  padding: 24px 16px;
  background: radial-gradient(circle at 20% 0%, #fdf6ea 0, transparent 55%),
              radial-gradient(circle at 90% 10%, #fbe7d8 0, transparent 45%), var(--bg);
}
.phone {
  width: 100%; max-width: 420px; min-height: 640px; max-height: 88vh;
  display: flex; flex-direction: column;
  background: var(--paper); border: 1px solid var(--line);
  border-radius: 26px; box-shadow: 0 24px 60px rgba(46, 33, 20, .14);
  padding: 44px 28px 26px; overflow: hidden;
}
.splash { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; text-align: center; }
.logo { width: 88px; height: 88px; border-radius: 22px; box-shadow: 0 14px 30px rgba(190, 78, 32, .22); }
.splash h1 { font-family: var(--serif); font-size: 30px; margin: 22px 0 8px; letter-spacing: .02em; }
.sub { margin: 0; font-size: 13px; color: var(--muted); letter-spacing: .06em; }
.slogan { margin: 26px 0 0; font-family: var(--serif); font-size: 16px; color: var(--brand-deep); }

.actions { display: flex; flex-direction: column; gap: 10px; }
.btn {
  display: block; text-align: center; padding: 15px 0; border-radius: 14px;
  background: var(--brand); color: #fffdf8; font-size: 16px; font-weight: 600;
  box-shadow: 0 10px 24px rgba(190, 78, 32, .26); transition: .18s; text-decoration: none;
}
.btn:hover { transform: translateY(-1px); box-shadow: 0 14px 28px rgba(190, 78, 32, .3); }
.btn-ghost {
  display: block; text-align: center; padding: 13px 0; border-radius: 14px;
  border: 1px solid var(--line-strong); color: var(--ink-soft); font-size: 14px; text-decoration: none;
}
.btn-ghost:hover { color: var(--brand-deep); border-color: var(--brand); }

.foot { margin-top: 22px; text-align: center; }
.foot p { margin: 0; font-size: 11.5px; color: var(--muted); line-height: 1.9; }
.foot .ver { margin-top: 6px; font-size: 10.5px; letter-spacing: .08em; }

@media (max-width: 480px) {
  .app { padding: 0; background: var(--paper); }
  .phone { max-width: none; min-height: 100vh; max-height: none; border: none; border-radius: 0; box-shadow: none; padding: 56px 24px 28px; }
}
</style>
