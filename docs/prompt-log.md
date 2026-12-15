# prompt-log.md —— Vibe Coding 过程档案

记录本项目在 AI 辅助下完成的每个模块：目标 → 提示词要点 → AI 产出 → 人工修改 → 踩坑结论。
格式固定，便于答辩时逐条回溯「这段代码为什么这么写」。

---

## 阶段 0：需求拆解与架构定调

**目标**：把原 Node.js 单体页面（报名 + 刷题 + 邮箱验证码 + 管理后台）改造成试卷要求的 Spring Boot 4 + Vue 3 前后端分离项目。

**提示词要点**
> 按《JavaEE 企业级开发》期末试卷 A 卷的要求，把现有 Node 版「东方公考」重构为 Spring Boot 4.1.x + Java 21 + Maven + MySQL 8 + 前后端分离（Vue 3）项目；需要 controller/service/mapper/entity/dto/config 分层，含 README、sql 初始化脚本、单元测试，并覆盖 7 个加分项。

**AI 产出**：技术栈清单、目录结构草案、接口清单、评分点对照表。

**人工修改**：确认保留原业务三条主线（邮箱验证码登录、报名审核、刷题），砍掉 WebSocket PK 对战以免范围失控。

**结论**：先把「表结构 + 接口清单」定死，再写代码，避免边写边改模型。

---

## 阶段 1：数据库设计

**目标**：7 张表覆盖全部业务，状态字段可枚举、可审计。

**提示词要点**
> 设计 MySQL 8 建表脚本：用户、邮箱验证码、报名、报名审核流水、题库、刷题记录、公告；utf8mb4；报名的学号唯一；审核要有 from_status/to_status 流水；给出便于演示的种子数据（至少 15 道行测题）。

**AI 产出**：`sql/init.sql`，含建库、7 张表、2 个账号、2 条公告、15 道题。

**人工修改**：
- 补充 `idx_status_created`、`idx_category_diff` 等查询索引。
- 初始密码统一用 `SHA2(CONCAT('dongfang-gongkao', 明文), 256)`，与后端 `PasswordUtil` 保持同一算法，避免「脚本里的密码登录不上」。
- 题目答案/解析逐题核对（数量关系、资料分析的口算复核过一遍）。

**踩坑结论**：脚本里一旦用了随机盐，后端就复现不了摘要；固定盐 + 同一算法是最好调试的方案（生产应换 BCrypt，已写进 README 已知限制）。

---

## 阶段 2：后端骨架与统一规范

**目标**：先跑通「能启动 + 统一响应 + 全局异常」，再写业务。

**提示词要点**
> Spring Boot 4.1.3 骨架，统一响应 ApiResponse、分页 PageResult、业务异常 BusinessException 与 @RestControllerAdvice 全局处理，参数校验失败要取出第一条字段错误信息返回。

**踩坑 1：Spring Boot 4 默认 Jackson 3**
在拦截器里注入 `com.fasterxml.jackson.databind.ObjectMapper` 编译直接报「package does not exist」。
**处理**：拦截器不再依赖具体序列化实现，手工拼最小 JSON（`{"code":401,"message":"..."}`）。这也让拦截器阶段不依赖 MVC 消息转换器，更稳。

**踩坑 2：端口被占**
本机 8080 被别的服务占用，启动报 `Port 8080 was already in use`。
**处理**：`application.yml` 改为 `${SERVER_PORT:8080}`，本地用 `SERVER_PORT=8090` 启动，README 里写清覆盖方式。

**结论**：Boot 4 与 Boot 3 的第三方生态有差异，遇到「找不到符号」先怀疑依赖代际，而不是代码写错。

---

## 阶段 3：JWT 认证与 RBAC

**目标**：验证码登录 / 密码登录 / 注册三条入口，统一签发 JWT；管理端接口做角色校验。

**提示词要点**
> 用 jjwt 0.12.6 签发 HS512 token，载荷带 sub=用户 id、email、nickname、role；写 HandlerInterceptor 解析 Bearer token 写入 ThreadLocal，`/api/admin/**` 额外校验 ADMIN；`afterCompletion` 必须清理 ThreadLocal。

**AI 产出**：`JwtUtil`、`AuthContext`、`AuthInterceptor`、`WebConfig`。

**人工修改**：
- 排除白名单（send-code、login/*、register、/api/public/**、/error），否则登录接口自己就被拦。
- `reject()` 统一返回 HTTP 200 + 业务 code，避免前端 axios 走 error 分支拿不到 message。
- 单元测试补「篡改 token」「过期 token」两例。

**踩坑结论**：`token + "x"` 这种尾部追加并不会让 jjwt 报错（尾部字符被忽略），必须真正篡改 payload 才能验证签名校验生效——测试用例本身也要写对。

---

## 阶段 4：报名状态机与审核留痕

**目标**：让「审核」成为可解释的业务能力，而不是一个 UPDATE。

**提示词要点**
> 报名的状态流转限定为 PENDING→APPROVED/REJECTED、REJECTED→PENDING；非法流转抛业务异常；每次变更写 registration_audit；UPDATE 带 `AND status = 原状态` 做乐观校验，返回 0 行说明被别人改过。

**人工修改**：把允许流转关系抽成 `Map<String, Set<String>> ALLOWED` 常量，controller 只负责取参数。

**验证**：审核通过与「已通过再驳回」两种情况都实测，后者返回 `当前状态（APPROVED）不允许流转到 REJECTED`。

**结论**：状态机写成「表驱动 + 乐观 SQL」两行代码，比一堆 if-else 更容易在答辩时讲清楚。

---

## 阶段 5：题库、刷题与统计

**目标**：抽题 → 判题 → 落库 → 错题本 → 正确率趋势。

**提示词要点**
> 随机抽题用 `ORDER BY RAND() LIMIT ?`（数据量小可接受，大数据量应改随机 id 方案）；错题本口径为「答错过且此后没答对」；统计要返回各模块正确率和近 7 天趋势，SQL 用日期序列左连接补零，避免前端补零。

**踩坑：Map 返回的字段是下划线**
`pageWrongBook` 一开始返回 `List<Map>`，前端拿到的是 `option_a`、`created_at`，页面全是 undefined。
**处理**：改为返回 `Question` 实体（`map-underscore-to-camel-case` 生效）；审核流水的 Map 查询改为显式 `AS fromStatus` 别名。

**结论**：MyBatis 的驼峰映射只对实体生效，对 Map 不生效——这是个很容易在答辩被问到的点。

---

## 阶段 6：Excel 导出与数据看板

**目标**：管理端导出报名名单；看板四图。

**提示词要点**
> POI 导出 xlsx，13 列表头加粗 + 灰底 + 列宽；`Content-Disposition` 用 `filename*=UTF-8''` 编码中文文件名；看板接口一次性聚合指标，前端只负责画图。

**人工修改**：导出走「按当前筛选条件全量」，不是只导当前页——这是教务场景的实际需求。

---

## 阶段 7：前端工程

**目标**：Vue 3 + Vite + Element Plus，登录、刷题、错题本、我的数据、报名、管理四页。

**提示词要点**
> axios 统一实例：请求带 token、响应拦截统一弹 message、401 清 token 跳登录；路由守卫做登录与 admin 二次校验；ECharts 封装成组件，option 变化自动重绘、窗口变化自适应。

**人工修改**：
- 刷题页的「答对自动下一题」用 `setTimeout` + `onBeforeUnmount` 清理定时器，防止组件卸载后仍然跳题。
- 选项配色改为用 `picked` 记录用户选择，避免依赖 DOM 类名判断。

**踩坑结论**：前端「拿到数据但显示 undefined」几乎都是字段命名问题，先打印一条原始数据再改模板。

---

## 阶段 8：测试与交付

**目标**：跑得起来 + 有测试 + 有文档 + 可容器化。

**AI 产出**：`JwtUtilTest`（4 个用例）、`Dockerfile`、`docker-compose.yml`、`nginx.conf`、本文档。

**验证记录**
- `mvn clean package` → 测试 4/4 通过，产物 `target/gongkao-backend.jar`（49MB）
- 接口实测：健康检查、验证码登录（console 模式）、学员抽题/答题/错题本/统计、管理员看板/分页/审核/非法流转拒绝/Excel 导出（3920 字节，文件类型 Microsoft OOXML）
- 越权实测：学员 token 访问 `/api/admin/users` → `403 无权限访问管理端接口`
- 前端 `npm run build` 成功，`npm run preview` 静态托管 + `/api` 代理可正常登录
