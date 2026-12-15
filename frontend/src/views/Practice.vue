<template>
  <div class="drill-wrap">
    <div class="drill-top">
      <div class="drill-bar">
        <div>
          <h2>公考随身练</h2>
          <p class="mini">行测五大模块 · 30 题模考 · 错题本 · AI 陪练</p>
        </div>
        <div class="drill-tools">
          <button class="btn btn-ghost btn-sm" type="button" aria-label="缩小" @click="zoom(-10)">A−</button>
          <span class="zoom-val">{{ zoomVal }}%</span>
          <button class="btn btn-ghost btn-sm" type="button" aria-label="放大" @click="zoom(10)">A+</button>
          <button class="btn btn-ghost btn-sm" type="button" @click="resetZoom">还原</button>
          <router-link class="btn btn-main btn-sm" to="/registration"><span>我要报名</span></router-link>
        </div>
      </div>
    </div>
    <div class="drill-stage">
      <div class="drill-holder" :style="{ zoom: zoomVal / 100 }">
        <iframe src="/drill.html" title="公考随身练 · 刷题"></iframe>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'

const KEY = 'dy_drill_zoom'
const scale = ref(100)
const clamp = (v) => Math.min(160, Math.max(70, v))
const zoomVal = computed(() => scale.value)

const save = () => { try { localStorage.setItem(KEY, String(scale.value)) } catch (e) {} }
const zoom = (d) => { scale.value = clamp(scale.value + d); save() }
const resetZoom = () => { scale.value = 100; save() }

onMounted(() => {
  const v = Number(localStorage.getItem(KEY) || 100)
  if (!Number.isNaN(v)) scale.value = clamp(v)
})
</script>

<style scoped>
.drill-wrap { margin: -28px -24px -48px; background: #eef2f7; display: flex; flex-direction: column; min-height: calc(100vh - 66px); }
.drill-top { background: var(--paper); border-bottom: 1px solid var(--line); }
.drill-bar { display: flex; align-items: center; justify-content: space-between; gap: 14px; padding: 11px 24px; max-width: 1160px; margin: 0 auto; }
.drill-bar h2 { margin: 0; font-size: 19px; line-height: 1.3; font-family: var(--serif); }
.drill-bar .mini { margin: 3px 0 0; font-size: 12.5px; color: var(--muted); }
.drill-tools { display: flex; align-items: center; gap: 6px; flex-wrap: wrap; }
.btn {
  display: inline-flex; align-items: center; justify-content: center; gap: 8px; border-radius: 999px;
  border: 1px solid transparent; font-weight: 500; transition: .2s; white-space: nowrap; background: none; cursor: pointer;
}
.drill-tools .btn { padding: 6px 12px; font-size: 12.5px; }
.btn-main { background: var(--brand); color: #fffdf8; box-shadow: 0 10px 22px rgba(224, 74, 32, .2); }
.btn-main:hover { background: var(--brand-deep); }
.btn-ghost { background: var(--paper); color: var(--ink); border-color: var(--line-strong); }
.btn-ghost:hover { border-color: var(--brand); color: var(--brand-deep); }
.zoom-val { font-size: 12.5px; color: var(--muted); min-width: 42px; text-align: center; font-variant-numeric: tabular-nums; }
.drill-stage { flex: 1; overflow: auto; background: #eef2f7; }
.drill-holder { width: 100%; }
.drill-holder iframe { width: 100%; height: calc(100vh - 140px); min-height: 620px; border: 0; display: block; background: #fff; }
@media (max-width: 900px) {
  .drill-wrap { margin: -18px -14px -32px; min-height: calc(100vh - 108px); }
  .drill-bar { padding: 9px 16px; }
  .drill-bar h2 { font-size: 16px; }
  .drill-bar .mini { display: none; }
  .drill-tools .btn { padding: 6px 10px; font-size: 12px; }
  .drill-holder iframe { height: calc(100vh - 190px); min-height: 560px; }
}
</style>
