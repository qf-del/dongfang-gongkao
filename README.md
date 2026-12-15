# 东方公考 · 杨林校区 —— 公务员考试报名与刷题系统

> 《JavaEE 企业级开发》期末考试（考查课）A 卷 · 独立项目开发
>
> 学生：钱飞　|　学院：信息工程学院　|　专业：计算机科学与技术　|　班级：2024 级计科 3 班

---

## 一、项目简介

面向滇池学院杨林校区备考公务员的学生，提供 **考试报名登记 → 管理员审核 → 行测刷题训练 → 错题复习 → 数据看板** 的完整业务闭环。

系统原本是一个 Node.js 单体页面，本次按课程要求整体重构为 **Spring Boot 4 + Vue 3 前后端分离架构**，接口全部为 RESTful JSON，数据落 MySQL 8。

### 核心业务主流程

```
学员注册/登录  →  提交报名（待审核）  →  管理员审核（通过 / 驳回，带流转留痕）
        ↓                                          ↓
   随机组卷刷题  →  判题入库  →  错题本 & 正确率统计  →  管理端数据看板
```

关键设计：报名状态采用**显式状态机**（`PENDING → APPROVED / REJECTED`），非法流转（如已通过再驳回）由服务端直接拒绝，每次变更写入 `registration_audit` 流水表，形成可追溯的审核档案。

---

## 二、技术栈

| 层次 | 选型 |
| --- | --- |
| 后端框架 | **Spring Boot 4.1.3**（Spring Framework 7）、Java **21 (LTS)** |
| 构建 | **Maven 3.9.9**（`mvn clean package` 一键出可执行 jar） |
| 持久层 | **MyBatis 4.1.0 starter**（注解 + 动态 SQL）、HikariCP |
| 数据库 | **MySQL 8.0**，utf8mb4，提供完整 `sql/init.sql` |
| 认证授权 | **JWT（jjwt 0.12.6）+ HandlerInterceptor**，接口级 RBAC 校验 |
| 邮件 | spring-boot-starter-mail（QQ 邮箱 SMTP/SSL），未配置时自动降级为控制台验证码 |
| 报表 | Apache POI 5.3.0（Excel 导出） |
| 前端 | **Vue 3.5 + Vite 5 + Element Plus 2.8 + Axios + Vue Router 4 + ECharts 5** |
| 部署 | Dockerfile + docker-compose（MySQL + 后端 + Nginx） |

> 关于版本：试卷要求 `Spring Boot 4.1.11`，Maven 中央仓库 4.1 线实际最高发布版为 `4.1.3`，本项目使用 4.1.3，属同一 4.1.x 版本线，其余要求（Java 21 / MySQL 8 / Maven / 前后端分离）完全一致。

---

## 三、目录结构

```
dongfang-gongkao-javaee/
├── backend/                         # Spring Boot 后端
│   ├── src/main/java/com/dongfang/gongkao/
│   │   ├── DongfangGongkaoApplication.java
│   │   ├── common/                  # 统一响应、分页、异常处理
│   │   ├── config/                  # 跨域 + 拦截器注册
│   │   ├── security/                # JWT、密码摘要、认证拦截器、登录上下文
│   │   ├── entity/                  # 7 张表对应实体
│   │   ├── mapper/                  # MyBatis Mapper（注解 + 动态 SQL）
│   │   ├── dto/                     # 请求/响应对象
│   │   ├── service/                 # 业务层（认证/报名/题库/刷题/看板/邮件）
│   │   └── controller/              # RESTful 接口层
│   ├── src/main/resources/application.yml
│   └── src/test/java/.../JwtUtilTest.java
├── frontend/                        # Vue 3 前端
│   ├── src/api/                     # axios 封装 + 接口定义
│   ├── src/router/                  # 路由 + 登录/角色守卫
│   ├── src/components/EChart.vue    # ECharts 通用封装
│   ├── src/views/                   # 学员端页面
│   ├── src/views/admin/             # 管理端页面
│   └── vite.config.js               # /api 代理配置
├── sql/init.sql                     # 数据库初始化脚本（建库 + 建表 + 种子数据）
├── docs/
│   ├── api.md                       # 接口文档
│   └── prompt-log.md                # Vibe Coding 过程档案
├── docker-compose.yml
├── Dockerfile
├── nginx.conf
├── RULES.md
└── README.md
```

---

## 四、数据库初始化

```bash
# 1. 登录 MySQL（8.0+）
mysql -u root -p

# 2. 执行初始化脚本（会自动建库、建表、写入种子数据）
source sql/init.sql;
# 或命令行：mysql -u root -p < sql/init.sql
```

脚本会创建数据库 `dongfang_gongkao`（utf8mb4）与 7 张表：

| 表名 | 说明 |
| --- | --- |
| `sys_user` | 用户（学员 / 管理员），邮箱为登录账号 |
| `email_code` | 邮箱验证码（5 分钟有效，60 秒频控，一次性使用） |
| `registration` | 报名登记（学号唯一、状态机字段） |
| `registration_audit` | 报名审核流水 |
| `question` | 题库（5 大模块、3 档难度、答案解析） |
| `practice_record` | 刷题记录（判题、耗时） |
| `announcement` | 站内公告 |

> 如果使用非 root 账号，请在脚本执行后为业务账号授权，见 `application.yml` 中的 `DB_USER / DB_PASSWORD`。

---

## 五、启动方式

### 1. 后端（默认 8080）

```bash
cd backend
mvn clean package                 # 编译 + 跑单元测试 + 打可执行 jar
java -jar target/gongkao-backend.jar
```

可用环境变量覆盖配置：

```bash
SERVER_PORT=8090 \
DB_HOST=localhost DB_PORT=3306 DB_NAME=dongfang_gongkao \
DB_USER=gongkao DB_PASSWORD=Gongkao@2026 \
JWT_SECRET=换成你自己的长随机串 \
MAIL_HOST=smtp.qq.com MAIL_PORT=465 MAIL_USER=你的QQ邮箱 MAIL_PASSWORD=授权码 \
java -jar target/gongkao-backend.jar
```

* 健康检查：`GET http://localhost:8080/api/public/health`
* **未配置 `MAIL_HOST` 时**，验证码不会真的发邮件，而是打印到后端控制台，并在接口返回里带 `demoCode`（方便答辩现场演示，无需联网收信）。

### 2. 前端（默认 5173）

```bash
cd frontend
npm install
npm run dev                       # 开发模式，/api 由 Vite 代理到 127.0.0.1:8080
```

后端不在 8080 时：

```bash
VITE_API_TARGET=http://127.0.0.1:8090 npm run dev
```

生产构建与本地预览：

```bash
npm run build                     # 产出 dist/
npm run preview                   # 预览 dist，同样带 /api 代理
```

### 3. Docker 一键部署（可选）

```bash
docker compose up -d --build      # MySQL 8 + 后端 + Nginx，访问 http://localhost:8081
```

---

## 六、默认测试账号

| 角色 | 账号（邮箱） | 密码 | 可见功能 |
| --- | --- | --- | --- |
| 管理员 | `admin@dongfang.com` | `Admin@123` | 数据看板、报名审核、学员管理、题库管理 |
| 学员 | `student@dongfang.com` | `Student@123` | 刷题、错题本、学习数据、考试报名 |

> 也支持**邮箱验证码登录**：任意邮箱获取验证码即可登录，首次登录自动创建学员账号。
> 密码在库中以 `SHA2(CONCAT('dongfang-gongkao', 明文), 256)` 存储，与 `init.sql` 初始化数据一致。

---

## 七、接口一览（详见 `docs/api.md`）

| 模块 | 方法 | 路径 | 说明 |
| --- | --- | --- | --- |
| 认证 | POST | `/api/auth/send-code` | 发送邮箱验证码 |
| 认证 | POST | `/api/auth/login/email` | 验证码登录（自动注册） |
| 认证 | POST | `/api/auth/login/password` | 账号密码登录 |
| 认证 | POST | `/api/auth/register` | 注册 |
| 认证 | GET | `/api/auth/me` | 当前用户 |
| 公开 | GET | `/api/public/announcements` | 公告列表 |
| 刷题 | GET | `/api/practice/questions` | 随机组卷 |
| 刷题 | POST | `/api/practice/answer` | 提交答案判题 |
| 刷题 | GET | `/api/practice/wrong-book` | 错题本（分页） |
| 刷题 | GET | `/api/practice/stats` | 个人学习统计 |
| 报名 | POST | `/api/registrations` | 提交报名 |
| 报名 | GET | `/api/registrations/my` | 我的报名 |
| 报名 | GET | `/api/registrations/{id}/audit` | 审核流转流水 |
| 管理 | GET | `/api/admin/stats/dashboard` | 数据看板聚合 |
| 管理 | GET | `/api/admin/registrations` | 报名分页 + 多条件筛选 |
| 管理 | POST | `/api/admin/registrations/{id}/review` | 审核（状态机） |
| 管理 | GET | `/api/admin/registrations/export` | Excel 导出 |
| 管理 | GET | `/api/admin/users` | 学员分页检索 |
| 管理 | GET/POST/PUT/DELETE | `/api/admin/questions` | 题库维护 |

统一响应格式：

```json
{ "code": 0, "message": "success", "data": { } }
```

`code = 0` 成功；`401` 未登录/过期；`403` 越权；`400` 业务校验失败。

---

## 八、与试卷评分点的对应关系

### 基础 80 分

| 考核项 | 本项目落点 |
| --- | --- |
| 工程结构与 Maven（5 分） | `backend/` `frontend/` `sql/` 分离；`pom.xml` 显式声明 version 属性；controller/service/mapper/entity/dto/config 分层；`mvn clean package` 可直接出 jar |
| README 与 Git 日志（10 分） | 本文件 + `.gitignore`（过滤 target/node_modules/dist）+ 远程仓库分阶段真实提交 |
| 核心功能与业务闭环（25 分） | 注册登录 → 报名 → 审核状态机 → 刷题判题 → 错题本 → 统计，多表联动（`registration` + `registration_audit` + `sys_user`） |
| 前端页面与交互（10 分） | Vue 3 + Element Plus，表单校验、分页、筛选、图表、消息提示齐备 |
| 现场演示与答辩（15 分） | 见下方「九、答辩演示脚本」 |
| 纸质实验报告（15 分） | 按学院模板撰写，截图取自本系统各页面 |

### 进阶加分项（7 项均已完成，封顶 20 分）

| 加分方向 | 实现 |
| --- | --- |
| ① RBAC 多角色权限 | JWT 载荷携带 `role`，`AuthInterceptor` 拦截 `/api/admin/**` 校验 ADMIN；前端路由守卫 `meta.admin` 二次拦截；接口级防越权（学员直接请求管理端接口返回 403） |
| ② 高级多条件搜索 + 后端分页 | 报名/学员/题库三处均支持关键字模糊 + 状态/学院/岗位/难度组合筛选，`LIMIT offset,size` 真实分页并与 Element Plus 分页器联动 |
| ③ 数据导出 | Apache POI 导出 Excel（按当前筛选条件全量导出，含中文表头、列宽、表头样式） |
| ④ 数据可视化看板 | ECharts 四图联动：报名状态环形图、近 7 天趋势折线、各学院横向柱图、题库模块玫瑰图；学员端另有正确率雷达图 |
| ⑤ 特色业务创新 | 报名**状态机** + 审核流水留痕 + 站内公告；验证码 60 秒频控、5 分钟过期、一次性消费 |
| ⑥ 容器化部署 | `Dockerfile`（多阶段构建）+ `docker-compose.yml`（MySQL 8 + 后端 + Nginx 反代） |
| ⑦ AI 工程过程档案 + 自动化测试 | `RULES.md`（AI 协作规则）、`docs/prompt-log.md`（提示词与排错记录）、`docs/api.md`（接口文档）、`JwtUtilTest` 4 个单元测试类用例 |

---

## 九、答辩演示脚本（约 6 分钟）

1. **启动**：`java -jar target/gongkao-backend.jar` + `npm run dev`，打开 `http://localhost:5173`。
2. **学员视角**：邮箱验证码登录（演示模式验证码直接显示）→ 提交报名 → 状态显示「待审核」。
3. **刷题**：选模块抽 5 题 → 答对 1.2 秒自动跳题、答错停留手动下一题 → 演示错题本与学习数据雷达图。
4. **管理视角**：换管理员登录 → 数据看板四图 → 报名审核通过（演示非法二次审核被拒）→ 导出 Excel → 题库新增一道题。
5. **讲工程**：展示 `git log --oneline --graph` 的分阶段提交、`pom.xml` 版本管理、目录分层、`JwtUtilTest` 测试结果。

---

## 十、已知限制与后续计划

* 验证码默认走控制台降级模式，接入真实 SMTP 只需配 4 个环境变量（已支持 QQ 邮箱 465/SSL）。
* PK 实时对战（WebSocket）未纳入本版范围，后续可用 Spring WebSocket 独立实现房间机制。
* 密码摘要使用固定盐 SHA-256，生产环境建议替换为 BCrypt。
* 前端 ECharts 全量引入导致首包偏大，可改为按需引入。

---

## 十一、线上部署（加分项：公网可访问）

本项目已实际部署到一台公网服务器，**任何人打开链接即可填写报名表，无需注册登录**。

| 项目 | 内容 |
| --- | --- |
| 服务器 | 阿里云轻量应用服务器，2 核 1G，Alibaba Cloud Linux 3 |
| 公网地址 | `http://8.137.213.6/` |
| 免登录报名表 | `http://8.137.213.6/apply` |
| 管理后台口令 | `20242122129`（报名审核 + 导出 Excel 在「报名审核」页） |
| 运行形态 | 3 个容器：`nginx`（前端静态 + /api 反代）、`eclipse-temurin:21-jre`（Spring Boot jar）、`mysql:8.0` |

部署要点（对应 `docker-compose.prod.yml`）：

1. **小内存机器不在服务器上构建**：Maven / Node 构建在本地完成，只上传 `app.jar`、`dist/`、`init.sql`、`nginx.conf`，服务器只负责运行，避免 1G 内存构建时 OOM。
2. **MySQL 按小内存调参**：`--innodb-buffer-pool-size=64M`、关闭 performance_schema、连接数 50；后端 JVM `-Xmx256m`。
3. **swap 兜底**：除系统自带 1G 外另加 2G `/swapfile2`，防止峰值内存把 MySQL 杀掉。
4. **题库**：315 题（判断推理 265、常识判断 17、数量关系 11、言语理解 11、资料分析 11），通过 `import-questions.sql` 导入。
5. `restart: unless-stopped`：服务器重启或进程退出后容器自动拉起，链接长期有效。

重新部署（换机器时）：

```bash
# 本地
mvn -B clean package -DskipTests
cd frontend && npm run build && cd ..
scp backend/target/gongkao-backend.jar root@<IP>:/root/gongkao/app.jar
scp sql/init.sql nginx.conf docker-compose.prod.yml root@<IP>:/root/gongkao/
tar czf - -C frontend/dist . | ssh root@<IP> "mkdir -p /root/gongkao/dist && tar xzf - -C /root/gongkao/dist"
# 服务器
cd /root/gongkao && docker compose -f docker-compose.prod.yml up -d
```
### 登录方式（三选一）

| 方式 | 说明 |
| --- | --- |
| 手机号 + 短信验证码 | 手机号首次登录自动建号；未配置阿里云短信时为演示模式，验证码直接显示在页面上 |
| 邮箱 + 验证码 | 未配置 SMTP 时为演示模式；配置 `MAIL_HOST/MAIL_USER/MAIL_PASSWORD` 后真实发信 |
| 管理口令 | 只有管理员入口用，口令 `20242122129` |

接入真实短信：在 `application.yml`（或环境变量）里配置 `app.sms.enabled=true`、`app.sms.access-key-id`、`app.sms.access-key-secret`、`app.sms.sign-name`、`app.sms.template-code`，即通过阿里云短信 OpenAPI（REST 直接签名，未引入 SDK）发送；短信表为 `sms_code`。

> 注意：替换服务器上的 `dist/` 后需要 `docker compose up -d --force-recreate frontend`，
> 因为 bind mount 绑定的是旧目录 inode，只替换内容不重建容器会导致 nginx 读到空目录（页面 500）。