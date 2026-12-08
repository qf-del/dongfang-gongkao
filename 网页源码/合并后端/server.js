/**
 * 公考随身练 —— 零依赖静态服务 + 1v1 实时 PK 服务
 * 启动：node server.js   （默认 http://localhost:8080）
 */
const http = require("http");
const fs = require("fs");
const path = require("path");
const crypto = require("crypto");
const zlib = require("zlib");
const os = require("os");

/* ================= 手机验证码 ================= */
let PHONE_CODE = new Map(); // phone -> { code, expireAt }
const PHONE_CODE_TTL_MS = 5 * 60 * 1000; // 5 分钟
const PHONE_CODE_COOLDOWN_MS = 60 * 1000; // 60 秒发送间隔
const PHONE_CODE_LAST = new Map(); // phone -> lastSendAt

function genPhoneCode() {
  let c = "";
  for (let i = 0; i < 6; i++) c += Math.floor(Math.random() * 10);
  return c;
}

function setPhoneCode(phone, code) {
  const now = Date.now();
  for (const [k, v] of PHONE_CODE) if (v.expireAt <= now) PHONE_CODE.delete(k);
  PHONE_CODE.set(phone, { code, expireAt: now + PHONE_CODE_TTL_MS });
  PHONE_CODE_LAST.set(phone, now);
}

function verifyPhoneCode(phone, input) {
  const entry = PHONE_CODE.get(phone);
  if (!entry || entry.expireAt <= Date.now()) return false;
  return entry.code === String(input).trim();
}

function invalidatePhoneCode(phone) {
  PHONE_CODE.delete(phone);
  PHONE_CODE_LAST.delete(phone);
}

/* ================= 短信发送服务 =================
 * 生产环境使用：设置以下 4 个环境变量即自动切换为真实阿里云短信：
 *   ALIYUN_ACCESS_KEY_ID=你的AK
 *   ALIYUN_ACCESS_KEY_SECRET=你的SK
 *   ALIYUN_SMS_SIGN_NAME=东方公考（签名，需审核）
 *   ALIYUN_SMS_TEMPLATE_CODE=SMS_123456789（模板 ID，需审核）
 * 无配置时自动降级为演示模式，code 打印到后端 console。
 *
 * Node 运行时需安装阿里云 SDK：npm install @alicloud/dysmsapi20170525 --no-save
 * （server.js 零依赖可先跑通；期末演示环境保留为演示模式也没问题）
 */
const SMS_CONFIG = {
  accessKeyId: process.env.ALIYUN_ACCESS_KEY_ID || "",
  accessKeySecret: process.env.ALIYUN_ACCESS_KEY_SECRET || "",
  signName: process.env.ALIYUN_SMS_SIGN_NAME || "东方公考",
  templateCode: process.env.ALIYUN_SMS_TEMPLATE_CODE || "SMS_000000000"
};
const SMS_MODE = !!(SMS_CONFIG.accessKeyId && SMS_CONFIG.accessKeySecret);

async function sendSms(phone, code) {
  // —— 真实模式 ——
  if (SMS_MODE) {
    try {
      // 动态加载阿里云 SDK（避免默认依赖）
      let Dysmsapi20170525, OpenApi, Util;
      try {
        Dysmsapi20170525 = require("@alicloud/dysmsapi20170525");
        OpenApi = require("@alicloud/openapi-client");
        Util = require("@alicloud/tea-util");
      } catch (e) {
        throw new Error("阿里云 SDK 未安装，请先 npm install @alicloud/dysmsapi20170525");
      }
      const config = new OpenApi.Config({
        accessKeyId: SMS_CONFIG.accessKeyId,
        accessKeySecret: SMS_CONFIG.accessKeySecret,
        endpoint: "dysmsapi.aliyuncs.com"
      });
      const client = new Dysmsapi20170525.default(config);
      const request = new Dysmsapi20170525.SendSmsRequest({
        phoneNumbers: phone,
        signName: SMS_CONFIG.signName,
        templateCode: SMS_CONFIG.templateCode,
        templateParam: JSON.stringify({ code: code })
      });
      const resp = await client.sendSmsWithOptions(request, new Util.RuntimeOptions({}));
      if (resp.body && resp.body.code === "OK") {
        console.log("✅ [阿里云短信] phone=" + phone + " code=" + code + " bizId=" + resp.body.bizId);
        return { ok: true, mock: false };
      } else {
        throw new Error((resp.body && resp.body.message) || "阿里云返回错误码");
      }
    } catch (e) {
      console.warn("⚠️  阿里云短信发送失败：" + e.message);
      throw e; // 让外层 .catch 自动降级
    }
  }

  // —— 演示模式（默认）——
  console.log("📩 [演示短信] 手机号=" + phone + "  验证码=" + code + "  5 分钟内有效");
  return { ok: true, mock: true };
}

/* ================= 邮箱验证码服务 =================
 * 设置以下环境变量即切换为真实邮件发送（QQ 邮箱 / 163 邮箱均可）：
 *   SMTP_HOST=smtp.qq.com
 *   SMTP_PORT=465
 *   SMTP_USER=你的邮箱@qq.com
 *   SMTP_PASS=邮箱授权码（QQ 邮箱设置里生成的 16 位授权码，不是登录密码）
 * 无配置时自动降级为演示模式，验证码直接显示在登录框下方。
 */
const EMAIL_CONFIG = {
  host: process.env.SMTP_HOST || "",
  port: Number(process.env.SMTP_PORT) || 465,
  user: process.env.SMTP_USER || "",
  pass: process.env.SMTP_PASS || "",
  fromName: process.env.SMTP_FROM_NAME || "东方公考 · 杨林校区"
};
const EMAIL_MODE = !!(EMAIL_CONFIG.host && EMAIL_CONFIG.user && EMAIL_CONFIG.pass);

function b64(s) {
  return Buffer.from(String(s), "utf8").toString("base64");
}

// 零依赖 SMTP 客户端（SSL 465），返回 Promise
function smtpSend(to, subject, text) {
  const tls = require("tls");
  const os = require("os");
  return new Promise(function (resolve, reject) {
    let settled = false;
    const sock = tls.connect({ host: EMAIL_CONFIG.host, port: EMAIL_CONFIG.port, servername: EMAIL_CONFIG.host });
    let step = 0;
    let buf = "";
    function fail(e) {
      if (settled) return;
      settled = true;
      try { sock.destroy(); } catch (_) {}
      reject(e);
    }
    function done() {
      if (settled) return;
      settled = true;
      try { sock.end(); } catch (_) {}
      resolve({ ok: true });
    }
    function send(line) { sock.write(line + "\r\n"); }

    sock.setTimeout(20000, function () { fail(new Error("SMTP 连接超时")); });
    sock.on("error", fail);

    const mail = [
      "From: =?UTF-8?B?" + b64(EMAIL_CONFIG.fromName) + "?= <" + EMAIL_CONFIG.user + ">",
      "To: <" + to + ">",
      "Subject: =?UTF-8?B?" + b64(subject) + "?=",
      "MIME-Version: 1.0",
      "Content-Type: text/plain; charset=UTF-8",
      "Content-Transfer-Encoding: base64",
      "",
      b64(text).replace(/(.{76})/g, "$1\r\n"),
      ""
    ].join("\r\n");

    sock.on("data", function (d) {
      buf += d.toString("utf8");
      let i;
      while ((i = buf.indexOf("\r\n")) >= 0) {
        const line = buf.slice(0, i);
        buf = buf.slice(i + 2);
        if (/^\d{3}-/.test(line)) continue; // 多行响应，等最后一行
        const code = line.slice(0, 3);
        if (step === 0 && code === "220") { step = 1; send("EHLO " + (os.hostname() || "localhost")); continue; }
        if (step === 1 && code === "250") { step = 2; send("AUTH LOGIN"); continue; }
        if (step === 2 && code === "334") { step = 3; send(b64(EMAIL_CONFIG.user)); continue; }
        if (step === 3 && code === "334") { step = 4; send(b64(EMAIL_CONFIG.pass)); continue; }
        if (step === 4 && code === "235") { step = 5; send("MAIL FROM:<" + EMAIL_CONFIG.user + ">"); continue; }
        if (step === 5 && code === "250") { step = 6; send("RCPT TO:<" + to + ">"); continue; }
        if (step === 6 && code === "250") { step = 7; send("DATA"); continue; }
        if (step === 7 && code === "354") { step = 8; sock.write(mail + "\r\n.\r\n"); continue; }
        if (step === 8 && code === "250") { step = 9; send("QUIT"); return done(); }
        if (code === "535" || code === "530") return fail(new Error("邮箱认证失败，请检查授权码是否正确"));
        if (/^[45]/.test(code)) return fail(new Error("SMTP 错误: " + line));
      }
    });
  });
}

async function sendEmailCode(to, code) {
  if (!EMAIL_MODE) {
    console.log("📩 [演示邮件] 收件人=" + to + "  验证码=" + code + "  5 分钟内有效");
    return { ok: true, mock: true };
  }
  await smtpSend(to, "【东方公考】登录验证码", "您的登录验证码是：" + code + "，5 分钟内有效。如非本人操作请忽略本邮件。");
  console.log("✅ [真实邮件] 已发送到 " + to + "  验证码=" + code);
  return { ok: true, mock: false };
}

const PORT = Number(process.env.PORT) || 8080;
const ADMIN_PASSWORD_ENV_HINT = true;
const PUBLIC_DIR = path.join(__dirname, "public");
const DATA_FILE = path.join(PUBLIC_DIR, "data", "questions.json");
const QUESTIONS = JSON.parse(fs.readFileSync(DATA_FILE, "utf8"));
const MODULE_KEYS = ["all", "changshi", "yanyu", "shuliang", "panduan", "ziliao"];
const PER_ROOM = 5;
const SECONDS = 20;
const MIME = {
  ".html": "text/html; charset=utf-8",
  ".css": "text/css; charset=utf-8",
  ".js": "application/javascript; charset=utf-8",
  ".json": "application/json; charset=utf-8",
  ".svg": "image/svg+xml",
  ".png": "image/png",
  ".jpg": "image/jpeg",
  ".ico": "image/x-icon"
};


/* ================= 合并后端：报名 API（原官网 registration + view 模块口径） ================= */
const ADMIN_PASSWORD = process.env.ADMIN_PASSWORD || "12345678";
const REG_DIR = path.join(__dirname, "data");
const REG_FILE = path.join(REG_DIR, "registrations.json");

function loadRegs() {
  try {
    const raw = JSON.parse(fs.readFileSync(REG_FILE, "utf8"));
    if (Array.isArray(raw)) return { seq: raw.length, items: raw };
    return { seq: raw.seq || 0, items: raw.items || [] };
  } catch (e) {
    return { seq: 0, items: [] };
  }
}
function saveRegs(db) {
  try {
    if (!fs.existsSync(REG_DIR)) fs.mkdirSync(REG_DIR, { recursive: true });
    fs.writeFileSync(REG_FILE, JSON.stringify(db, null, 2), "utf8");
  } catch (e) {
    console.error("写入报名库失败", e.message);
  }
}
/* ================= 登录用户库（同报名库同款 JSON 存储） ================= */
const USER_FILE = path.join(REG_DIR, "users.json");
function loadUsers() {
  try {
    const raw = JSON.parse(fs.readFileSync(USER_FILE, "utf8"));
    if (Array.isArray(raw)) return { items: raw };
    return { items: raw.items || [] };
  } catch (e) {
    return { items: [] };
  }
}
function saveUsers(db) {
  try {
    if (!fs.existsSync(REG_DIR)) fs.mkdirSync(REG_DIR, { recursive: true });
    fs.writeFileSync(USER_FILE, JSON.stringify(db, null, 2), "utf8");
  } catch (e) {
    console.error("写入用户库失败", e.message);
  }
}
/* ================= 刷题记录云存储（按账号 key 归档，跨设备同步） ================= */
const PRACTICE_FILE = path.join(REG_DIR, "practice.json");
function loadPractice() {
  try {
    const raw = JSON.parse(fs.readFileSync(PRACTICE_FILE, "utf8"));
    return raw && typeof raw === "object" ? raw : {};
  } catch (e) {
    return {};
  }
}
function savePractice(db) {
  try {
    if (!fs.existsSync(REG_DIR)) fs.mkdirSync(REG_DIR, { recursive: true });
    fs.writeFileSync(PRACTICE_FILE, JSON.stringify(db), "utf8");
  } catch (e) {
    console.error("写入刷题记录失败", e.message);
  }
}
// 合并两份记录：题号取较大做题次数、最新答案，收藏取并集
function mergePractice(oldS, newS) {
  const a = oldS || {};
  const b = newS || {};
  const out = Object.assign({}, a, b);
  const rec = Object.assign({}, a.records || {});
  const nb = b.records || {};
  Object.keys(nb).forEach(function (id) {
    const x = rec[id];
    const y = nb[id];
    if (!x) { rec[id] = y; return; }
    rec[id] = {
      a: Math.max(x.a || 0, y.a || 0),
      c: Math.max(x.c || 0, y.c || 0),
      last: (y.at || 0) >= (x.at || 0) ? y.last : x.last,
      at: Math.max(x.at || 0, y.at || 0)
    };
  });
  out.records = rec;
  const favSet = new Set([].concat(a.favs || [], b.favs || []));
  out.favs = Array.from(favSet);
  return out;
}
function readBody(req, cb) {
  let buf = "";
  req.on("data", (c) => {
    buf += c;
    if (buf.length > 512 * 1024) req.destroy();
  });
  req.on("end", () => {
    try {
      cb(null, buf ? JSON.parse(buf) : {});
    } catch (e) {
      cb(e);
    }
  });
}
function json(res, code, obj) {
  const body = JSON.stringify(obj);
  res.writeHead(code, {
    "Content-Type": "application/json; charset=utf-8",
    "Cache-Control": "no-store",
    "Access-Control-Allow-Origin": "*",
    "Access-Control-Allow-Headers": "Content-Type, X-Admin-Password",
    "Access-Control-Allow-Methods": "GET, POST, PATCH, OPTIONS"
  });
  res.end(body);
}
function isAdmin(req) {
  return String(req.headers["x-admin-password"] || "") === ADMIN_PASSWORD;
}
function csvCell(v) {
  return '"' + String(v == null ? "" : v).replace(/"/g, '""') + '"';
}
function fmtTime(t) {
  try {
    return new Date(t).toLocaleString("zh-CN", { timeZone: "Asia/Shanghai", hour12: false });
  } catch (e) {
    return t || "";
  }
}

function handleApi(req, res) {
  const u = new URL(req.url, "http://localhost");
  const p = u.pathname;
  if (!p.startsWith("/api/")) return false;

  if (req.method === "OPTIONS") {
    res.writeHead(204, {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Headers": "Content-Type, X-Admin-Password",
      "Access-Control-Allow-Methods": "GET, POST, PATCH, OPTIONS"
    });
    return res.end(), true;
  }

  if (p === "/api/health") {
    json(res, 200, { ok: true, service: "东方公考合并站后端", admin: !!ADMIN_PASSWORD, phoneLogin: true, time: new Date().toISOString() });
    return true;
  }

  /* ========= 发送短信验证码 ========= */
  if (p === "/api/auth/send-code" && req.method === "POST") {
    readBody(req, (err, body) => {
      if (err) return json(res, 400, { success: false, message: "数据格式不对" });
      const phone = String(body.phone || "").replace(/\s/g, "");
      if (!/^1[3-9]\d{9}$/.test(phone)) return json(res, 400, { success: false, message: "请输入正确的手机号" });

      // 60 秒冷却
      const last = PHONE_CODE_LAST.get(phone) || 0;
      const now = Date.now();
      const remain = Math.ceil((last + PHONE_CODE_COOLDOWN_MS - now) / 1000);
      if (remain > 0) return json(res, 429, { success: false, message: "请 " + remain + " 秒后再发", cooldown: remain });

      const code = genPhoneCode();
      setPhoneCode(phone, code);

      // 发送短信：优先走真实云服务商，无配置则降级为演示模式
      sendSms(phone, code).then(function (result) {
        // 成功（不管真实还是演示）
        if (result.mock) {
          // 演示模式：不把 code 返回给前端（让它更像真实），但前端可通过 status=demo 知道是演示
          json(res, 200, {
            success: true,
            message: "验证码已发送，请注意查收手机短信",
            expireIn: Math.floor(PHONE_CODE_TTL_MS / 1000),
            mode: "demo",
            code: code  // 仅演示模式返回，方便前端展示"验证码已发送"
          });
        } else {
          // 真实模式
          json(res, 200, {
            success: true,
            message: "验证码已发送，请注意查收手机短信",
            expireIn: Math.floor(PHONE_CODE_TTL_MS / 1000),
            mode: "prod"
            // 真实模式下不返回 code
          });
        }
      }).catch(function (err) {
        // 真实服务失败 → 自动降级为演示模式，保证业务不中断
        console.warn("⚠️  真实短信发送失败，降级为演示模式：" + (err && err.message ? err.message : err));
        json(res, 200, {
          success: true,
          message: "验证码已发送（短信网关暂不可用，已切换演示模式）",
          expireIn: Math.floor(PHONE_CODE_TTL_MS / 1000),
          mode: "demo-fallback",
          code: code
        });
      });
    });
    return true;
  }

  /* ========= 发送邮箱验证码（真实邮件优先，无配置降级演示） ========= */
  if (p === "/api/auth/send-email" && req.method === "POST") {
    readBody(req, (err, body) => {
      if (err) return json(res, 400, { success: false, message: "数据格式不对" });
      const email = String(body.email || "").trim().toLowerCase();
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(email)) return json(res, 400, { success: false, message: "请输入正确的邮箱地址" });

      const key = "email:" + email;
      const last = PHONE_CODE_LAST.get(key) || 0;
      const now = Date.now();
      const remain = Math.ceil((last + PHONE_CODE_COOLDOWN_MS - now) / 1000);
      if (remain > 0) return json(res, 429, { success: false, message: "请 " + remain + " 秒后再发", cooldown: remain });

      const code = genPhoneCode();
      setPhoneCode(key, code);

      sendEmailCode(email, code).then(function (result) {
        json(res, 200, {
          success: true,
          message: result.mock ? "验证码已生成（未配置邮箱，当前为演示模式）" : "验证码已发送，请查收邮箱",
          expireIn: Math.floor(PHONE_CODE_TTL_MS / 1000),
          mode: result.mock ? "demo" : "prod",
          code: result.mock ? code : undefined
        });
      }).catch(function (e) {
        console.warn("⚠️  邮件发送失败，降级为演示模式：" + (e && e.message ? e.message : e));
        json(res, 200, {
          success: true,
          message: "邮件发送失败，已切换演示模式",
          expireIn: Math.floor(PHONE_CODE_TTL_MS / 1000),
          mode: "demo-fallback",
          code: code
        });
      });
    });
    return true;
  }

  /* ========= 邮箱 + 验证码登录 ========= */
  if (p === "/api/auth/login-email" && req.method === "POST") {
    readBody(req, (err, body) => {
      if (err) return json(res, 400, { success: false, message: "数据格式不对" });
      const email = String(body.email || "").trim().toLowerCase();
      const code = String(body.code || "").trim();
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(email)) return json(res, 400, { success: false, message: "请输入正确的邮箱地址" });
      if (!/^\d{4,6}$/.test(code)) return json(res, 400, { success: false, message: "请输入验证码" });

      const key = "email:" + email;
      if (!verifyPhoneCode(key, code)) {
        invalidatePhoneCode(key);
        return json(res, 400, { success: false, message: "验证码错误或已过期，请重新发送" });
      }
      invalidatePhoneCode(key);

      const db = loadUsers();
      const now = new Date().toISOString();
      let item = db.items.find((x) => x.email === email);
      const isNew = !item;
      if (item) {
        item.lastAt = now;
        item.count = (item.count || 1) + 1;
      } else {
        item = {
          id: "U" + String(db.items.length + 1).padStart(4, "0"),
          email, phone: "", name: "",
          firstAt: now, lastAt: now, count: 1
        };
        db.items.unshift(item);
      }
      saveUsers(db);
      json(res, 200, {
        success: true,
        message: "登录成功",
        data: { id: item.id, name: item.name || "", email, phone: item.phone || "", isNew }
      });
    });
    return true;
  }

  /* ========= 刷题记录：按账号读取 ========= */
  if (p === "/api/practice/get" && req.method === "GET") {
    const key = String(u.searchParams.get("key") || "").trim().toLowerCase();
    if (!key) { json(res, 400, { success: false, message: "缺少账号标识" }); return true; }
    const db = loadPractice();
    json(res, 200, { success: true, data: db[key] || null });
    return true;
  }

  /* ========= 刷题记录：保存并合并 ========= */
  if (p === "/api/practice/save" && req.method === "POST") {
    readBody(req, (err, body) => {
      if (err) return json(res, 400, { success: false, message: "数据格式不对" });
      const key = String(body.key || "").trim().toLowerCase();
      const state = body.state && typeof body.state === "object" ? body.state : null;
      if (!key) return json(res, 400, { success: false, message: "缺少账号标识" });
      if (!state) return json(res, 400, { success: false, message: "缺少记录数据" });
      const db = loadPractice();
      db[key] = mergePractice(db[key], state);
      savePractice(db);
      json(res, 200, { success: true, message: "已保存", data: db[key] });
    });
    return true;
  }

  if (p === "/api/questions") {
    const bank = mergedBank();
    json(res, 200, { success: true, total: bank.length, data: bank });
    return true;
  }

  if (p.startsWith("/api/questions/")) {
    const r = handleQuestionApi(req, res, u);
    if (r !== null) return r;
  }

  /* --- 登录：手机号 + 短信验证码 --- */
  if (p === "/api/auth/login" && req.method === "POST") {
    readBody(req, (err, body) => {
      if (err) return json(res, 400, { success: false, message: "数据格式不对" });
      const phone = String(body.phone || "").replace(/\s/g, "");
      const code = String(body.code || "").trim();
      // 可选附加资料（首次登录可选填）
      const name = String(body.name || "").trim();
      const no = String(body.no || "").replace(/\s/g, "");
      const college = String(body.college || "").trim();
      const major = String(body.major || "").trim();
      const grade = String(body.grade || "").trim();
      const cls = String(body.cls || "").trim();

      if (!/^1[3-9]\d{9}$/.test(phone)) return json(res, 400, { success: false, message: "请输入正确的手机号" });
      if (!/^\d{4,6}$/.test(code)) return json(res, 400, { success: false, message: "请输入验证码" });
      if (!verifyPhoneCode(phone, code)) {
        invalidatePhoneCode(phone);
        return json(res, 400, { success: false, message: "验证码错误或已过期，请重新发送" });
      }
      // 校验通过，立即作废一次性使用
      invalidatePhoneCode(phone);

      const db = loadUsers();
      const now = new Date().toISOString();
      let item = db.items.find((x) => x.phone === phone);
      if (item) {
        // 已存在：更新可选字段 + 次数
        const upd = { lastAt: now, count: (item.count || 1) + 1 };
        if (name) upd.name = name;
        if (no) upd.no = no;
        if (college) upd.college = college;
        if (major) upd.major = major;
        if (grade) upd.grade = grade;
        if (cls) upd.cls = cls;
        Object.assign(item, upd);
      } else {
        item = {
          id: "U" + String(db.items.length + 1).padStart(4, "0"),
          phone, name, no, college, major, grade, cls,
          firstAt: now, lastAt: now, count: 1
        };
        db.items.unshift(item);
      }
      saveUsers(db);
      json(res, 200, {
        success: true,
        message: "登录成功",
        data: { id: item.id, name: item.name || "", phone, isNew: !item.count || item.count === 1 }
      });
    });
    return true;
  }

  if (p === "/api/users/list" && req.method === "GET") {
    if (!isAdmin(req)) return json(res, 403, { success: false, message: "无权限访问" }), true;
    const items = loadUsers().items;
    const byCollege = {};
    items.forEach((x) => { byCollege[x.college] = (byCollege[x.college] || 0) + 1; });
    json(res, 200, { success: true, total: items.length, byCollege, data: items });
    return true;
  }

  if (p === "/api/registration/submit" && req.method === "POST") {
    readBody(req, (err, body) => {
      if (err) return json(res, 400, { success: false, message: "数据格式不对" });
      const name = String(body.name || "").trim();
      const phone = String(body.phone || "").replace(/\s/g, "");
      const schoolGrade = String(body.schoolGrade || body.school || "").trim();
      const examDirection = String(body.examDirection || body.direction || "").trim();
      const classType = String(body.classType || "").trim();
      const contactTime = String(body.contactTime || "").trim();
      const remark = String(body.remark || body.note || "").trim().slice(0, 500);

      if (!name || name.length > 50) return json(res, 400, { success: false, message: "请填写姓名（不超过 50 字）" });
      if (!/^1[3-9]\d{9}$/.test(phone)) return json(res, 400, { success: false, message: "手机号格式不正确" });
      if (!schoolGrade || !examDirection || !classType) {
        return json(res, 400, { success: false, message: "学校年级、考试方向、班型都要填" });
      }

      const db = loadRegs();
      const now = new Date().toISOString();
      db.seq += 1;
      const item = {
        id: "R" + String(db.seq).padStart(4, "0"),
        seq: db.seq,
        name,
        phone,
        schoolGrade,
        examDirection,
        classType,
        contactTime,
        remark,
        status: "待联系",
        submittedAt: now
      };
      db.items.unshift(item);
      saveRegs(db);
      json(res, 200, { success: true, message: "报名成功", data: { id: item.id, seq: item.seq } });
    });
    return true;
  }

  if (p === "/api/registration/list" && req.method === "GET") {
    if (!isAdmin(req)) return json(res, 403, { success: false, message: "无权限访问" }), true;
    const kw = (u.searchParams.get("keyword") || "").trim();
    const classType = u.searchParams.get("classType") || "";
    const dir = u.searchParams.get("examDirection") || "";
    const page = Math.max(1, Number(u.searchParams.get("page") || 1));
    const pageSize = Math.min(200, Math.max(1, Number(u.searchParams.get("pageSize") || 50)));
    let items = loadRegs().items;
    if (kw) {
      items = items.filter((r) => [r.name, r.phone, r.schoolGrade, r.remark].join(" ").includes(kw));
    }
    if (classType) items = items.filter((r) => r.classType === classType);
    if (dir) items = items.filter((r) => r.examDirection === dir);
    const total = items.length;
    const slice = items.slice((page - 1) * pageSize, page * pageSize);
    json(res, 200, { success: true, total, page, pageSize, data: slice });
    return true;
  }

  // 我的报名（用户按手机号查询自己的提交记录，无需 admin 口令）
  if (p === "/api/registration/my" && req.method === "GET") {
    const phone = (u.searchParams.get("phone") || "").replace(/\s/g, "");
    if (!/^1[3-9]\d{9}$/.test(phone)) {
      return json(res, 400, { success: false, message: "手机号格式不正确" }), true;
    }
    const items = loadRegs().items.filter((r) => r.phone === phone);
    return json(res, 200, { success: true, total: items.length, data: items }), true;
  }

  if (p === "/api/registration/stats" && req.method === "GET") {
    if (!isAdmin(req)) return json(res, 403, { success: false, message: "无权限访问" }), true;
    const items = loadRegs().items;
    const today = new Date().toISOString().slice(0, 10);
    const byClass = {};
    const byDir = {};
    let todayCount = 0;
    items.forEach((r) => {
      byClass[r.classType] = (byClass[r.classType] || 0) + 1;
      byDir[r.examDirection] = (byDir[r.examDirection] || 0) + 1;
      if (String(r.submittedAt || "").slice(0, 10) === today) todayCount += 1;
    });
    json(res, 200, { success: true, data: { total: items.length, today: todayCount, byClass, byDirection: byDir } });
    return true;
  }

  if (p === "/api/registration/status" && req.method === "PATCH") {
    if (!isAdmin(req)) return json(res, 403, { success: false, message: "无权限访问" }), true;
    readBody(req, (err, body) => {
      if (err) return json(res, 400, { success: false, message: "数据格式不对" });
      const db = loadRegs();
      const item = db.items.find((r) => r.id === body.id || r.phone === body.phone);
      if (!item) return json(res, 404, { success: false, message: "没有这条记录" });
      item.status = String(body.status || "").slice(0, 20) || item.status;
      saveRegs(db);
      json(res, 200, { success: true, data: item });
    });
    return true;
  }

  if (p === "/api/registration/export" && req.method === "GET") {
    if (!isAdmin(req)) {
      res.writeHead(403);
      return res.end("无权限访问"), true;
    }
    const items = loadRegs().items;
    const head = ["编号", "姓名", "手机号", "学校/年级", "考试方向", "班型", "联系时间", "备注", "状态", "提交时间"];
    const rows = items.map((r) =>
      [r.id, r.name, r.phone, r.schoolGrade, r.examDirection, r.classType, r.contactTime, r.remark, r.status, fmtTime(r.submittedAt)]
        .map(csvCell)
        .join(",")
    );
    const csv = "\uFEFF" + head.map(csvCell).join(",") + "\n" + rows.join("\n");
    const day = new Date().toISOString().slice(0, 10);
    const filename = encodeURIComponent("报名记录_" + day + ".csv");
    res.writeHead(200, {
      "Content-Type": "text/csv; charset=utf-8",
      "Content-Disposition": "attachment; filename*=UTF-8''" + filename,
      "Access-Control-Allow-Origin": "*"
    });
    res.end(csv);
    return true;
  }

  json(res, 404, { success: false, message: "接口不存在" });
  return true;
}
/* ================= 报名 API 结束 ================= */

/* ================= 题库导入（文档 / 图片）================= */
const CUSTOM_FILE = path.join(__dirname, "data", "custom_questions.json");
const UPLOAD_DIR = path.join(__dirname, "public", "uploads");

function loadJSONFile(p, def) {
  try { return JSON.parse(fs.readFileSync(p, "utf8")); } catch (e) { return def; }
}
function saveJSONFile(p, data) {
  try {
    fs.mkdirSync(path.dirname(p), { recursive: true });
    fs.writeFileSync(p, JSON.stringify(data, null, 2), "utf8");
    return true;
  } catch (e) { console.error("写文件失败", p, e.message); return false; }
}
function loadCustom() {
  const raw = loadJSONFile(CUSTOM_FILE, []);
  return Array.isArray(raw) ? raw : raw.items || [];
}
function mergedBank() {
  const custom = loadCustom().map((q, i) => ({
    id: q.id || "c-" + String(i + 1).padStart(3, "0"),
    module: q.module || "changshi",
    point: q.point || "自定义",
    stem: q.stem,
    options: q.options,
    answer: q.answer,
    analysis: q.analysis || "",
    image: q.image || "",
    custom: true
  }));
  return QUESTIONS.concat(custom);
}

/* ---- 最小 zip 读取（docx / xlsx 都是 zip）---- */
function unzipEntries(buf) {
  const entries = {};
  let eocd = -1;
  for (let i = buf.length - 22; i >= 0 && i > buf.length - 66000; i--) {
    if (buf.readUInt32LE(i) === 0x06054b50) { eocd = i; break; }
  }
  if (eocd < 0) throw new Error("不是有效的 zip/docx 文件");
  const total = buf.readUInt16LE(eocd + 10);
  let off = buf.readUInt32LE(eocd + 16);
  for (let n = 0; n < total; n++) {
    if (buf.readUInt32LE(off) !== 0x02014b50) break;
    const method = buf.readUInt16LE(off + 10);
    const csize = buf.readUInt32LE(off + 20);
    const usize = buf.readUInt32LE(off + 24);
    const nameLen = buf.readUInt16LE(off + 28);
    const extraLen = buf.readUInt16LE(off + 30);
    const commentLen = buf.readUInt16LE(off + 32);
    const lho = buf.readUInt32LE(off + 42);
    const name = buf.slice(off + 46, off + 46 + nameLen).toString("utf8");
    const dataStart = lho + 30 + buf.readUInt16LE(lho + 26) + buf.readUInt16LE(lho + 28);
    const raw = buf.slice(dataStart, dataStart + csize);
    if (method === 0) entries[name] = raw;
    else if (method === 8) {
      try { entries[name] = zlib.inflateRawSync(raw); } catch (e) { entries[name] = Buffer.alloc(0); }
    }
    off += 46 + nameLen + extraLen + commentLen;
  }
  return entries;
}
function xmlText(xml) {
  return String(xml)
    .replace(/<w:tab[\s\S]*?\/>/g, "\t")
    .replace(/<w:br[\s\S]*?\/>/g, "\n")
    .replace(/<w:p\/>/g, "\n\n")
    .replace(/<\/w:p>/g, "\n")
    .replace(/<[^>]+>/g, "")
    .replace(/&lt;/g, "<").replace(/&gt;/g, ">")
    .replace(/&amp;/g, "&").replace(/&quot;/g, '"').replace(/&apos;/g, "'");
}

const OPT_RE = /^([A-Da-d])\s*[.、．)）:：]\s*(.+)$/;
const ANS_RE = /^【?\s*(?:正确答案|答案)\s*】?\s*[:：]?\s*([A-Da-d])\s*$/;
const ANA_RE = /^【?\s*解析\s*】?\s*[:：]?\s*(.*)$/;

function parseTextBank(text) {
  const out = [];
  String(text).replace(/\r/g, "").split(/\n\s*\n/).forEach((block) => {
    const lines = block.split("\n").map((s) => s.trim()).filter(Boolean);
    if (!lines.length) return;
    const stemLines = [];
    const opts = [];
    let answer = null;
    let analysis = "";
    let inAna = false;
    lines.forEach((ln) => {
      let m;
      if ((m = ln.match(ANS_RE))) { answer = m[1].toUpperCase().charCodeAt(0) - 65; inAna = false; return; }
      if (inAna) { analysis += (analysis ? "\n" : "") + ln; return; }
      if ((m = ln.match(ANA_RE))) { inAna = true; if (m[1]) analysis = m[1]; return; }
      if ((m = ln.match(OPT_RE))) { opts[m[1].toUpperCase().charCodeAt(0) - 65] = m[2].trim(); return; }
      stemLines.push(ln);
    });
    const stem = stemLines.join("\n").replace(/^\d+\s*[.、．)）]\s*/, "").trim();
    if (!stem) return;
    out.push({ stem, options: [opts[0] || "", opts[1] || "", opts[2] || "", opts[3] || ""], answer, analysis });
  });
  return out;
}

function parseDocx(buf) {
  const entries = unzipEntries(buf);
  const doc = entries["word/document.xml"];
  if (!doc) throw new Error("这个 docx 里没找到正文");
  return parseTextBank(xmlText(doc.toString("utf8")));
}

function parseXlsx(buf) {
  const entries = unzipEntries(buf);
  const shared = entries["xl/sharedStrings.xml"];
  const strings = shared
    ? (shared.toString("utf8").match(/<si[\s\S]*?<\/si>/g) || []).map((si) => xmlText(si).replace(/\n/g, " ").trim())
    : [];
  const sheet = entries["xl/worksheets/sheet1.xml"];
  if (!sheet) throw new Error("这个 xlsx 里没找到第一个工作表");
  const rows = [];
  (sheet.toString("utf8").match(/<row[\s\S]*?<\/row>/g) || []).forEach((rowXml) => {
    const cells = [];
    (rowXml.match(/<c[\s\S]*?<\/c>|<c[^>]*\/>/g) || []).forEach((c) => {
      const t = (c.match(/t="(\w+)"/) || [])[1];
      const v = (c.match(/<v>([\s\S]*?)<<\/v>/) || c.match(/<v>([\s\S]*?)<\/v>/) || [])[1];
      if (v == null) { cells.push(""); return; }
      cells.push(t === "s" ? strings[Number(v)] || "" : String(v).trim());
    });
    rows.push(cells);
  });
  const out = [];
  rows.forEach((c, i) => {
    if (!c[0]) return;
    if (i === 0 && /题干|题目|stem/i.test(c[0])) return;
    if (c.length < 4) return;
    out.push({
      stem: c[0],
      options: [c[1] || "", c[2] || "", c[3] || "", c[4] || ""],
      answer: c[5] ? c[5].toUpperCase().charCodeAt(0) - 65 : null,
      analysis: c[6] || ""
    });
  });
  return out;
}

function slugExt(name) {
  const m = String(name || "").toLowerCase().match(/\.(docx|xlsx|txt|csv|json|md|png|jpg|jpeg|webp|gif)$/);
  return m ? m[1] : "";
}

function handleQuestionApi(req, res, u) {
  const p = u.pathname;

  if (p === "/api/questions/save" && req.method === "POST") {
    if (!isAdmin(req)) { json(res, 403, { success: false, message: "无权限访问" }); return true; }
    readBody(req, (err, body) => {
      if (err) return json(res, 400, { success: false, message: "数据格式不对" });
      const items = (body && body.items) || [];
      if (!items.length) return json(res, 400, { success: false, message: "没有可保存的题目" });
      const custom = loadCustom();
      let saved = 0;
      items.forEach((q) => {
        if (!q || !q.stem || !Array.isArray(q.options) || q.options.filter((o) => String(o).trim()).length !== 4) return;
        custom.push({
          id: "c-" + String(custom.length + 1).padStart(3, "0"),
          module: q.module || "changshi",
          point: q.point || "自定义",
          stem: String(q.stem),
          options: [q.options[0], q.options[1], q.options[2], q.options[3]].map((o) => String(o)),
          answer: q.answer == null ? null : Number(q.answer),
          analysis: String(q.analysis || ""),
          image: String(q.image || ""),
          addedAt: new Date().toISOString()
        });
        saved += 1;
      });
      saveJSONFile(CUSTOM_FILE, custom);
      json(res, 200, { success: true, data: { saved, total: custom.length } });
    });
    return true;
  }

  if (p === "/api/questions/custom" && req.method === "GET") {
    if (!isAdmin(req)) { json(res, 403, { success: false, message: "无权限访问" }); return true; }
    json(res, 200, { success: true, total: loadCustom().length, data: loadCustom() });
    return true;
  }

  if (p === "/api/questions/custom" && req.method === "DELETE") {
    if (!isAdmin(req)) { json(res, 403, { success: false, message: "无权限访问" }); return true; }
    const id = u.searchParams.get("id");
    const custom = loadCustom().filter((q) => q.id !== id);
    saveJSONFile(CUSTOM_FILE, custom);
    json(res, 200, { success: true, data: { total: custom.length } });
    return true;
  }

  if (p === "/api/questions/import" && req.method === "POST") {
    if (!isAdmin(req)) { json(res, 403, { success: false, message: "无权限访问" }); return true; }
    readBody(req, (err, body) => {
      if (err) return json(res, 400, { success: false, message: "数据格式不对" });
      const name = String(body.name || "导入文件");
      const ext = slugExt(name);
      const data = String(body.data || "");
      if (!data) return json(res, 400, { success: false, message: "文件是空的" });
      try {
        if (ext === "png" || ext === "jpg" || ext === "jpeg" || ext === "webp" || ext === "gif") {
          fs.mkdirSync(UPLOAD_DIR, { recursive: true });
          const fname = "q-" + Date.now() + "-" + Math.random().toString(36).slice(2, 7) + "." + ext;
          fs.writeFileSync(path.join(UPLOAD_DIR, fname), Buffer.from(data, "base64"));
          json(res, 200, { success: true, data: { items: [], image: "uploads/" + fname, imageOnly: true } });
          return;
        }
        const buf = Buffer.from(data, "base64");
        let items = [];
        if (ext === "docx") items = parseDocx(buf);
        else if (ext === "xlsx") items = parseXlsx(buf);
        else {
          const text = buf.toString("utf8");
          if (ext === "json") {
            const raw = JSON.parse(text);
            items = (Array.isArray(raw) ? raw : []).map((q) => ({
              stem: q.stem || q.题干 || "",
              options: q.options || [q.A, q.B, q.C, q.D],
              answer: typeof q.answer === "number" ? q.answer : q.answer ? String(q.answer).toUpperCase().charCodeAt(0) - 65 : null,
              analysis: q.analysis || q.解析 || ""
            }));
          } else if (ext === "csv") {
            items = text.replace(/\r/g, "").split("\n").map((s) => s.trim()).filter(Boolean).map((ln, i) => {
              const sep = ln.indexOf("\t") > -1 ? "\t" : ",";
              const c = ln.split(sep).map((x) => x.trim().replace(/^"|"$/g, ""));
              if (i === 0 && /题干|题目|stem/i.test(ln)) return null;
              if (c.length < 5) return null;
              return { stem: c[0], options: [c[1], c[2], c[3], c[4]], answer: c[5] ? c[5].toUpperCase().charCodeAt(0) - 65 : null, analysis: c[6] || "" };
            }).filter(Boolean);
          } else items = parseTextBank(text);
        }
        json(res, 200, { success: true, data: { items, count: items.length, ext } });
      } catch (e) {
        json(res, 400, { success: false, message: "解析失败：" + (e.message || "文件格式不对") });
      }
    });
    return true;
  }

  return null;
}
/* ================= 题库导入结束 ================= */



/* ---- 打开刷题页时，把题库（内置 50 + 后台导入）注入成一份 ---- */
function injectBank(html) {
  const key = "window.__QUESTION_BANK__=";
  const i = html.indexOf(key);
  if (i < 0) return html;
  const start = i + key.length;
  const end = html.indexOf("}];", start);
  if (end < 0) return html;
  const bank = mergedBank();
  return html.slice(0, start) + JSON.stringify(bank) + html.slice(end + 2);
}

/* ---------------- 静态服务 ---------------- */
const server = http.createServer((req, res) => {
  if (handleApi(req, res)) return;
  let urlPath;
  try {
    urlPath = decodeURIComponent(String(req.url || "/").split("?")[0]);
  } catch (e) {
    res.writeHead(400);
    return res.end("Bad Request");
  }
  if (urlPath === "/") urlPath = "/index.html";
  const filePath = path.join(PUBLIC_DIR, path.normalize(urlPath).replace(/^(\.\.[/\\])+/, ""));
  if (!filePath.startsWith(PUBLIC_DIR)) {
    res.writeHead(403);
    return res.end("Forbidden");
  }
  fs.readFile(filePath, (err, data) => {
    if (err) {
      res.writeHead(404, { "Content-Type": "text/plain; charset=utf-8" });
      return res.end("Not Found");
    }
    if (urlPath === "/drill.html") {
      try { data = Buffer.from(injectBank(data.toString("utf8")), "utf8"); } catch (e) { /* 保持原样 */ }
    }
    res.writeHead(200, {
      "Content-Type": MIME[path.extname(filePath)] || "application/octet-stream",
      "Cache-Control": "no-cache"
    });
    res.end(data);
  });
});

/* ---------------- WebSocket ---------------- */
let clientSeq = 0;
const clients = new Map();
const rooms = new Map();

server.on("upgrade", (req, socket) => {
  const key = req.headers["sec-websocket-key"];
  if (!key || String(req.url).split("?")[0] !== "/ws") {
    socket.destroy();
    return;
  }
  const accept = crypto
    .createHash("sha1")
    .update(key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11")
    .digest("base64");
  socket.write(
    "HTTP/1.1 101 Switching Protocols\r\n" +
      "Upgrade: websocket\r\n" +
      "Connection: Upgrade\r\n" +
      "Sec-WebSocket-Accept: " + accept + "\r\n\r\n"
  );
  socket.setNoDelay(true);
  setupClient(socket);
});

function setupClient(socket) {
  const id = "p" + ++clientSeq;
  const client = {
    id,
    name: "考生",
    socket,
    roomCode: null,
    buffer: Buffer.alloc(0),
    closed: false
  };
  clients.set(id, client);
  wsSend(client, { t: "welcome", id });

  socket.on("data", (chunk) => {
    client.buffer = Buffer.concat([client.buffer, chunk]);
    if (client.buffer.length > 1024 * 1024) {
      socket.destroy();
      return;
    }
    parseFrames(client);
  });
  const bye = () => handleClose(client);
  socket.on("close", bye);
  socket.on("end", bye);
  socket.on("error", bye);
}

function wsSend(client, obj) {
  if (!client || client.closed) return;
  try {
    writeFrame(client.socket, JSON.stringify(obj));
  } catch (e) {
    /* ignore */
  }
}

function writeFrame(socket, text) {
  const payload = Buffer.from(text);
  let header;
  if (payload.length < 126) {
    header = Buffer.from([0x81, payload.length]);
  } else if (payload.length < 65536) {
    header = Buffer.alloc(4);
    header[0] = 0x81;
    header[1] = 126;
    header.writeUInt16BE(payload.length, 2);
  } else {
    header = Buffer.alloc(10);
    header[0] = 0x81;
    header[1] = 127;
    header.writeBigUInt64BE(BigInt(payload.length), 2);
  }
  socket.write(Buffer.concat([header, payload]));
}

function parseFrames(client) {
  const socket = client.socket;
  while (true) {
    const buf = client.buffer;
    if (buf.length < 2) return;
    const fin = (buf[0] & 0x80) !== 0;
    const opcode = buf[0] & 0x0f;
    const masked = (buf[1] & 0x80) !== 0;
    let len = buf[1] & 0x7f;
    let offset = 2;
    if (len === 126) {
      if (buf.length < 4) return;
      len = buf.readUInt16BE(2);
      offset = 4;
    } else if (len === 127) {
      if (buf.length < 10) return;
      len = Number(buf.readBigUInt64BE(2));
      offset = 10;
    }
    const maskLen = masked ? 4 : 0;
    if (buf.length < offset + maskLen + len) return;

    let payload = Buffer.from(buf.slice(offset + maskLen, offset + maskLen + len));
    if (masked) {
      const mask = buf.slice(offset, offset + 4);
      for (let i = 0; i < payload.length; i++) payload[i] ^= mask[i % 4];
    }
    client.buffer = buf.slice(offset + maskLen + len);

    if (opcode === 0x8) {
      try {
        socket.end();
      } catch (e) {
        /* ignore */
      }
      handleClose(client);
      return;
    }
    if (opcode === 0x9) {
      try {
        socket.write(Buffer.from([0x8a, 0x00]));
      } catch (e) {
        /* ignore */
      }
      continue;
    }
    if (opcode === 0x1 && fin) {
      let msg;
      try {
        msg = JSON.parse(payload.toString("utf8"));
      } catch (e) {
        continue;
      }
      try {
        handleMessage(client, msg);
      } catch (e) {
        wsSend(client, { t: "error", msg: "服务处理出错" });
      }
    }
  }
}

/* ---------------- 房间逻辑 ---------------- */
function sanitizeName(name) {
  const n = String(name || "").trim().slice(0, 10);
  return n || "考生";
}

function roomPlayers(room) {
  return room.players.map((p) => ({ id: p.id, name: p.name }));
}

function newRoomCode() {
  let code;
  do {
    code = String(Math.floor(1000 + Math.random() * 9000));
  } while (rooms.has(code));
  return code;
}

function broadcast(room, obj) {
  room.players.forEach((p) => wsSend(p, obj));
}

function createRoom(client, msg) {
  leaveRoom(client);
  client.name = sanitizeName(msg.name);
  const module = MODULE_KEYS.indexOf(msg.module) > -1 ? msg.module : "all";
  const room = {
    code: newRoomCode(),
    module,
    players: [client],
    status: "waiting",
    questions: [],
    qIndex: 0,
    answers: {},
    scores: {},
    totals: {},
    timer: null,
    revealTimer: null,
    startTimer: null,
    answeredSet: new Set()
  };
  rooms.set(room.code, room);
  client.roomCode = room.code;
  wsSend(client, { t: "waiting", code: room.code, players: roomPlayers(room), host: true });
}

function joinRoom(client, msg) {
  const code = String(msg.code || "").trim();
  const room = rooms.get(code);
  if (!room) return wsSend(client, { t: "error", msg: "房间不存在，请检查房间号" });
  if (room.status !== "waiting" || room.players.length >= 2) {
    return wsSend(client, { t: "error", msg: "房间已开始或已满" });
  }
  leaveRoom(client);
  client.name = sanitizeName(msg.name);
  client.roomCode = code;
  room.players.push(client);
  broadcast(room, { t: "room", code, players: roomPlayers(room) });
  room.startTimer = setTimeout(() => startGame(room), 900);
}

function startGame(room) {
  if (!rooms.has(room.code) || room.players.length < 2 || room.status !== "waiting") return;
  room.status = "playing";
  const pool = QUESTIONS.filter((q) => room.module === "all" || q.module === room.module);
  room.questions = shuffle(pool).slice(0, PER_ROOM);
  room.players.forEach((p) => {
    room.scores[p.id] = 0;
    room.totals[p.id] = 0;
  });
  broadcast(room, {
    t: "start",
    code: room.code,
    players: roomPlayers(room),
    total: room.questions.length,
    seconds: SECONDS
  });
  room.startTimer = setTimeout(() => askQuestion(room), 1200);
}

function askQuestion(room) {
  if (!rooms.has(room.code) || room.status !== "playing") return;
  if (room.qIndex >= room.questions.length) return endGame(room);
  const q = room.questions[room.qIndex];
  room.answers = {};
  room.answeredSet = new Set();
  room.questionStart = Date.now();
  broadcast(room, {
    t: "question",
    index: room.qIndex,
    total: room.questions.length,
    question: {
      id: q.id,
      module: q.module,
      point: q.point,
      stem: q.stem,
      options: q.options
    },
    endsAt: room.questionStart + SECONDS * 1000
  });
  clearTimeout(room.timer);
  room.timer = setTimeout(() => reveal(room), SECONDS * 1000);
}

function handleAnswer(client, msg) {
  const room = rooms.get(client.roomCode);
  if (!room || room.status !== "playing") return;
  const index = Number(msg.index);
  if (index !== room.qIndex) return;
  if (room.answers[client.id]) return;
  const choice = Number(msg.choice);
  if (!(choice >= 0 && choice <= 3)) return;
  const ms = Math.min(SECONDS * 1000, Math.max(0, Date.now() - room.questionStart));
  room.answers[client.id] = { choice, ms };
  if (room.players.every((p) => room.answers[p.id])) {
    clearTimeout(room.timer);
    room.timer = setTimeout(() => reveal(room), 260);
  }
}

function reveal(room) {
  if (!rooms.has(room.code) || room.status !== "playing") return;
  if (room.revealedIndex === room.qIndex) return;
  room.revealedIndex = room.qIndex;
  clearTimeout(room.timer);

  const q = room.questions[room.qIndex];
  const answerList = room.players.map((p) => {
    const a = room.answers[p.id];
    const correct = !!a && a.choice === q.answer;
    if (correct) room.scores[p.id] += 10;
    room.totals[p.id] += a ? a.ms : SECONDS * 1000;
    return {
      id: p.id,
      name: p.name,
      choice: a ? a.choice : null,
      correct,
      ms: a ? a.ms : SECONDS * 1000
    };
  });

  broadcast(room, {
    t: "reveal",
    index: room.qIndex,
    answer: q.answer,
    analysis: q.analysis,
    answers: answerList,
    scores: room.scores
  });

  clearTimeout(room.revealTimer);
  room.revealTimer = setTimeout(() => {
    if (!rooms.has(room.code) || room.status !== "playing") return;
    room.qIndex += 1;
    askQuestion(room);
  }, 2600);
}

function endGame(room) {
  if (!rooms.has(room.code)) return;
  room.status = "ended";
  clearTimeout(room.timer);
  clearTimeout(room.revealTimer);
  const players = room.players;
  let winnerId = null;
  if (players.length === 2) {
    const a = players[0].id;
    const b = players[1].id;
    if (room.scores[a] > room.scores[b]) winnerId = a;
    else if (room.scores[b] > room.scores[a]) winnerId = b;
    else if (room.totals[a] < room.totals[b]) winnerId = a;
    else if (room.totals[b] < room.totals[a]) winnerId = b;
    else winnerId = null;
  }
  broadcast(room, {
    t: "end",
    winnerId,
    scores: room.scores,
    totals: room.totals,
    players: roomPlayers(room)
  });
}

function leaveRoom(client) {
  const room = rooms.get(client.roomCode);
  client.roomCode = null;
  if (!room) return;
  const idx = room.players.indexOf(client);
  if (idx === -1) return;
  room.players.splice(idx, 1);
  if (room.players.length === 0) {
    clearTimeout(room.timer);
    clearTimeout(room.revealTimer);
    clearTimeout(room.startTimer);
    rooms.delete(room.code);
    return;
  }
  if (room.status === "playing" || room.status === "ended") {
    room.status = "ended";
    clearTimeout(room.timer);
    clearTimeout(room.revealTimer);
    room.players.forEach((p) => wsSend(p, { t: "peerLeft" }));
    rooms.delete(room.code);
  } else {
    broadcast(room, { t: "room", code: room.code, players: roomPlayers(room) });
  }
}

function handleClose(client) {
  if (client.closed) return;
  client.closed = true;
  leaveRoom(client);
  clients.delete(client.id);
}

function handleMessage(client, msg) {
  if (!msg || typeof msg.t !== "string") return;
  if (msg.t === "create") return createRoom(client, msg);
  if (msg.t === "join") return joinRoom(client, msg);
  if (msg.t === "answer") return handleAnswer(client, msg);
  if (msg.t === "leave") {
    leaveRoom(client);
    return;
  }
  if (msg.t === "ping") return wsSend(client, { t: "pong" });
}

function shuffle(arr) {
  const a = arr.slice();
  for (let i = a.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [a[i], a[j]] = [a[j], a[i]];
  }
  return a;
}

/* ---------------- 启动 ---------------- */
function localAddresses() {
  const out = [];
  const nets = os.networkInterfaces();
  Object.keys(nets).forEach((name) => {
    (nets[name] || []).forEach((item) => {
      if (item.family === "IPv4" && !item.internal) out.push(item.address);
    });
  });
  return out;
}

server.listen(PORT, "0.0.0.0", () => {
  console.log("");
  console.log("  公考随身练已启动");
  console.log("  本机访问：http://localhost:" + PORT);
  localAddresses().forEach((ip) => {
    console.log("  局域网：  http://" + ip + ":" + PORT + "  （手机与电脑同一 Wi-Fi 可访问）");
  });
  console.log("  题库：" + QUESTIONS.length + " 题；PK 房间：" + PER_ROOM + " 题/局，每题 " + SECONDS + " 秒");
  console.log("");
});

process.on("SIGINT", () => {
  console.log("\n已停止服务");
  process.exit(0);
});
