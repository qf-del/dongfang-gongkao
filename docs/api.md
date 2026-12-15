# 接口文档 —— 东方公考 · 杨林校区

后端基地址：`http://localhost:8080`，前端开发时代理由 Vite 处理，直接请求 `/api/**`。

## 0. 通用约定

所有接口返回统一结构：

```json
{ "code": 0, "message": "success", "data": null }
```

| code | 含义 |
| --- | --- |
| 0 | 成功 |
| 400 | 参数校验/业务规则不通过 |
| 401 | 未登录、token 无效或已过期 |
| 403 | 已登录但无权限（如学员访问管理端） |
| 500 | 服务端异常 |

需要登录的接口统一在请求头携带：

```
Authorization: Bearer <token>
```

分页接口统一参数：`pageNum`（从 1 开始）、`pageSize`；返回：

```json
{ "total": 42, "pageNum": 1, "pageSize": 10, "list": [] }
```

---

## 1. 认证模块

### 1.1 发送邮箱验证码

`POST /api/auth/send-code`

```json
{ "email": "student@dongfang.com", "scene": "LOGIN" }
```

* `scene`：`LOGIN`（默认）或 `REGISTER`
* 同一邮箱同一场景 60 秒内只允许发送一次；验证码 5 分钟有效、一次性使用
* 响应 `data`：`{ "expireIn": 300, "mode": "smtp|console", "demoCode": "123456" }`
  * `mode=console` 表示未配置 SMTP，验证码只输出到后端控制台（`demoCode` 仅在该模式下返回）

### 1.2 发送短信验证码

`POST /api/auth/send-sms-code`

```json
{ "phone": "13900001111", "scene": "LOGIN" }
```

* 同一手机号 60 秒内只允许发送一次；验证码 5 分钟有效、一次性使用
* 响应 `data`：`{ "expireIn": 300, "mode": "aliyun-sms|demo", "demoCode": "123456" }`
  * `mode=demo` 表示未配置阿里云短信（`app.sms.*`），验证码只打印到后端日志并在该模式下回显
  * 配置好后端 `app.sms.enabled/access-key-id/access-key-secret/sign-name/template-code` 即走阿里云短信 OpenAPI（REST 直接签名，未引入 SDK）

### 1.3 手机号验证码登录（手机号首次登录自动创建学员）

`POST /api/auth/login/phone`

```json
{ "phone": "13900001111", "code": "123456", "nickname": "可选昵称" }
```

* 响应 `data` 与邮箱登录一致；手机号用户在 `sys_user.email` 中占位为 `<手机号>@sms.dongfang.com`

### 1.4 验证码登录（未注册自动创建学员）

`POST /api/auth/login/email`

```json
{ "email": "newuser@qq.com", "code": "123456", "nickname": "可选昵称" }
```

响应 `data`：

```json
{ "token": "eyJ...", "userId": 3, "email": "newuser@qq.com", "nickname": "newuser", "role": "STUDENT", "expireIn": 86400 }
```

### 1.5 账号密码登录

`POST /api/auth/login/password`

```json
{ "email": "admin@dongfang.com", "password": "Admin@123" }
```

### 1.6 注册

`POST /api/auth/register`

```json
{ "email": "a@b.com", "nickname": "钱飞", "phone": "18388566649", "password": "123456", "code": "654321" }
```

### 1.7 当前登录用户

`GET /api/auth/me` → `{ "id": 1, "email": "...", "nickname": "...", "role": "ADMIN" }`

### 1.8 修改资料

`PUT /api/auth/profile`，body：`{ "nickname": "新昵称", "phone": "18388566649" }`

---

## 2. 公开模块（无需登录）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/public/health` | 健康检查，返回 `"UP"` |
| GET | `/api/public/announcements` | 最近 5 条公告 |

---

## 3. 刷题模块（需登录）

### 3.1 随机组卷

`GET /api/practice/questions?category=数量关系&difficulty=2&limit=5`

* `category` 可选：言语理解 / 数量关系 / 判断推理 / 资料分析 / 常识判断
* `difficulty` 可选：1 简单 / 2 中等 / 3 困难
* `limit` 默认 5，服务端限制 1~50

返回题目数组（含选项、答案、解析——判题在服务端，前端不依赖答案字段做判断）。

### 3.2 提交答案

`POST /api/practice/answer`

```json
{ "questionId": 1, "chosen": "A", "costMs": 3200 }
```

响应 `data`：`{ "correct": true, "answer": "A", "analysis": "..." }`

同时落库 `practice_record`，用于错题本与统计。

### 3.3 我的错题本（分页）

`GET /api/practice/wrong-book?pageNum=1&pageSize=10`

口径：该用户答错过、且此后没有答对过的题目（答对后自动移出）。

### 3.4 我的学习统计

`GET /api/practice/stats`

```json
{
  "total": 12, "correct": 9, "wrong": 3, "accuracy": 75.0, "wrongBookCount": 2,
  "byCategory": [{ "name": "数量关系", "total": 4, "correct": 3 }],
  "trend7Days": [{ "name": "12-14", "total": 5, "correct": 4 }]
}
```

---

## 4. 报名模块（需登录）

### 4.1 提交报名

`POST /api/registrations`

```json
{
  "realName": "钱飞", "studentNo": "20240001", "college": "信息工程学院",
  "major": "计算机科学与技术", "grade": "2024级", "className": "计科3班",
  "phone": "18388566649", "targetPost": "国考", "remark": "目标成都岗位"
}
```

规则：
* 学号全库唯一；他人占用直接拒绝
* 本人已「待审核」→ 拒绝重复提交；已「已通过」→ 拒绝重复提交
* 「已驳回」可重新提交，会生成新的流水

### 4.2 我的报名

`GET /api/registrations/my`

### 4.3 审核流转流水

`GET /api/registrations/{id}/audit`

```json
[{ "id": 1, "registrationId": 1, "fromStatus": "PENDING", "toStatus": "APPROVED",
   "operator": "系统管理员", "remark": "资料齐全，通过", "createdAt": "2026-12-15T11:05:06" }]
```

---

## 5. 管理端（需 ADMIN 角色，全部挂在 `/api/admin/**`）

### 5.1 数据看板

`GET /api/admin/stats/dashboard`

```json
{
  "studentCount": 3,
  "summary": { "registrationTotal": 1, "pending": 0, "approved": 1, "rejected": 0, "questionCount": 15 },
  "statusPie": [{ "name": "待审核", "value": 0 }, { "name": "已通过", "value": 1 }],
  "collegeBar": [{ "name": "信息工程学院", "value": 1 }],
  "registrationTrend": [{ "name": "12-14", "value": 0 }],
  "categoryPie": [{ "name": "言语理解", "value": 3 }],
  "practice": { "totalAnswer": 2, "accuracy": 50.0, "activeUsers": 1 }
}
```

### 5.2 报名分页检索

`GET /api/admin/registrations?keyword=钱&status=PENDING&college=信息工程学院&targetPost=国考&pageNum=1&pageSize=10`

* `keyword` 同时匹配姓名 / 学号 / 手机号
* 全部条件可任意组合

### 5.3 审核（状态机）

`POST /api/admin/registrations/{id}/review`

```json
{ "status": "APPROVED", "remark": "资料齐全，通过" }
```

* 允许流转：`PENDING → APPROVED / REJECTED`；`REJECTED → PENDING`
* 其他情况返回 `400`，如「当前状态（APPROVED）不允许流转到 REJECTED」
* 使用 `WHERE id=? AND status=?` 乐观校验，并发下不会重复审核

### 5.4 学院下拉

`GET /api/admin/registrations/colleges`

### 5.5 Excel 导出

`GET /api/admin/registrations/export?status=APPROVED`

返回 `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`，文件名 `东方公考报名名单.xlsx`，13 列（序号/姓名/学号/学院/专业/年级/班级/手机号/意向岗位/状态/审核意见/审核人/提交时间）。

### 5.6 学员分页检索

`GET /api/admin/users?keyword=qq&role=STUDENT&pageNum=1&pageSize=10`

### 5.7 题库管理

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/questions?keyword=&category=&difficulty=&pageNum=&pageSize=` | 分页检索 |
| POST | `/api/admin/questions` | 新增（body 为题目对象） |
| PUT | `/api/admin/questions/{id}` | 修改 |
| DELETE | `/api/admin/questions/{id}` | 删除 |

题目对象字段：`category, difficulty, stem, optionA~optionD, answer(A-D), analysis, status(1/0)`

### 5.8 发布公告

`POST /api/admin/announcements`

```json
{ "title": "本周六模考", "content": "3 号教学楼 302" }
```

发布人自动取当前登录管理员昵称。
