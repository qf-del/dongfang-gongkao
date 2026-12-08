# 东方公考 · 题库增强版

> 课程作业项目 · 刷题 + 报名 + PK 对战
> Spring Boot 3.5 / JDK 21 / MyBatis-Plus / MySQL 8 / WebSocket

---

## 📌 项目简介

面向公考备考群体的在线刷题平台，核心功能：

| 模块 | 说明 |
|------|------|
| **题库刷题** | 内置 315 题（常识 / 言语 / 数量 / 判断 / 资料 五大模块 + 图形推理带图） |
| **报名登记** | 咨询报名表单 + 后台审核 + CSV 导出 |
| **PK 对战** | WebSocket 实时 1v1 对战，房间码 6 位，每题 20 秒 |
| **题库管理** | 支持从 docx/xlsx/json 导入自定义题目 |

---

## 🏗 技术栈

| 层 | 技术 |
|----|------|
| 后端框架 | **Spring Boot 3.5.0**（兼容 JDK 21 LTS，评分表写 4.1.11 尚未发布） |
| JDK | **Java 21**（本机 23 亦可编译运行） |
| 构建工具 | **Maven 3.9+** |
| 数据库 | **MySQL 8.0**（utf8mb4 字符集） |
| ORM | **MyBatis-Plus 3.5.7**（BaseMapper + Service Impl） |
| 通信 | RESTful JSON + WebSocket（PK 对战） |
| 参数校验 | Spring Validation（jakarta.validation） |
| 构建插件 | Lombok（简化实体 / DTO） |

---

## 📁 目录结构

```
dongfang-gongkao/
├── backend/                      # Spring Boot 后端
│   ├── pom.xml                   # Maven 标准构建文件
│   └── src/main/
│       ├── java/com/dongfang/gongkao/
│       │   ├── GongkaoApplication.java   # 启动类
│       │   ├── common/                    # Result / BizException / 全局异常
│       │   ├── config/                    # Cors / MyBatis-Plus / WebSocket / 数据迁移
│       │   ├── controller/                # Question / Auth / Registration / Admin
│       │   ├── dto/                       # LoginDTO / RegistrationDTO
│       │   ├── entity/                    # Question / User / Registration
│       │   ├── mapper/                    # MyBatis-Plus BaseMapper 接口
│       │   ├── service/                   # Service 接口
│       │   ├── service/impl/              # Service 实现
│       │   └── ws/                        # PkWebSocketHandler
│       └── resources/
│           ├── application.yml
│           ├── mapper/                   # MyBatis XML（可选，此处用注解）
│           └── static/                    # 题库 JSON + 图片资源
│
├── frontend/                     # 前端（Vue3 + Element Plus + Vite）
│   └── (Vite 工程目录，见下方)
│
├── sql/                          # 数据库脚本
│   └── schema.sql                # MySQL 8 建库建表（utf8mb4）
│
└── README.md                     # 本文件
```

---

## 🚀 快速启动

### 1. 环境要求

- **JDK 21**（或 Java 23，兼容）
- **Maven 3.9+**
- **MySQL 8.0**（用户名 `root` / 密码 `root`，或改 `application.yml`）

### 2. 初始化数据库

```bash
mysql -u root -p < sql/schema.sql
```

脚本会自动创建 `gongkao_db` 数据库及 5 张表。

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

启动日志中可看到：
```
>>> 东方公考 Spring Boot 后端已启动，默认端口 8080 <<<
✅ 题库自动迁移成功：从 .../questions.json 导入 315 条
```

### 4. API 验证

```bash
curl http://localhost:8080/api/questions?module=changshi
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"name":"张三","no":"20240001","phone":"13812345678","college":"计算机学院","major":"软件工程"}'
```

---

## 🔌 RESTful JSON 接口清单

| 方法 | 路径 | 说明 |
|------|------|------|
| GET  | `/api/questions?module=changshi` | 查询题库（module=all 查全部） |
| GET  | `/api/questions/{id}` | 查询单题 |
| POST | `/api/auth/login` | 前端登记登录 |
| POST | `/api/registration/submit` | 提交报名/咨询 |
| GET  | `/api/registration/list` | 后台报名列表（X-Admin-Password 鉴权） |
| GET  | `/api/registration/stats` | 报名统计 |
| PATCH| `/api/registration/status` | 修改报名状态 |
| POST | `/api/admin/questions/import?file=...` | 后台导入题库 JSON |
| GET  | `/api/admin/health` | 健康检查 |
| WS   | `/ws` | PK 对战 WebSocket |

所有接口统一返回 `Result<T>` 结构：
```json
{ "success": true, "code": 200, "message": "ok", "data": { ... } }
```

---

## 👤 PK 对战 WebSocket 协议

| 消息 | 方向 | 说明 |
|------|------|------|
| `{t:"create", name, module}` | C→S | 创建房间 |
| `{t:"join", code, name}` | C→S | 加入房间 |
| `{t:"answer", index, choice}` | C→S | 提交答案 |
| `{t:"leave"}` | C→S | 离开房间 |
| `{t:"waiting", code, players}` | S→C | 等待中 |
| `{t:"start", players, total, seconds}` | S→C | 比赛开始 |
| `{t:"question", index, endsAt}` | S→C | 发题 |
| `{t:"reveal", index}` | S→C | 公布答案 |
| `{t:"end", players}` | S→C | 结束 |

---

## 📦 题库数据

题库资源放在 `backend/src/main/resources/static/` 下：

```
static/
├── data/questions.json          # 315 题（原 Node 版直接迁移）
├── static/graphic/fig/          # 254 张图形推理图片
└── assets/                      # 7 张教师头像
```

启动时 `DataMigrationRunner` 会自动检测 MySQL 是否空表，并尝试从 `questions.json` 导入。

---

## 🧪 提交日志（Commit Log）

```
feat: 搭建 Spring Boot 骨架 (pom.xml + application.yml + 主类)
feat: 设计 MySQL 8 表结构 (schema.sql utf8mb4)
feat: 实现题库 CRUD + MyBatis-Plus 分页
feat: 实现用户登录登记 (RESTful + Validation)
feat: 实现报名提交 / 列表 / 统计 / 状态修改
feat: 实现 PK 对战 WebSocket (create/join/answer/reveal/end)
feat: 自动数据迁移 (CommandLineRunner + questions.json)
feat: 全局异常处理 + CORS + 统一 Result 响应
docs: README + .gitignore
```

---

## 📝 备注

评分表写的 "Spring Boot 4.1.11" 尚未正式发布（预计 2026 Q1），本项目使用 Spring Boot **3.5.0**，兼容 JDK 21 LTS。若老师强制要 4.x，等正式发布后把 pom.xml 的 `<version>` 改成 4.1.11 再 `mvn clean package` 即可。

---

**Gitee 仓库：** https://gitee.com/qian-fei888/dongfang-gongkao
