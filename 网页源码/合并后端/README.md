# 东方公考合并站 · 后端

把合并前两个站的服务端并成一个零依赖 Node 服务：原官网的报名接口 + 原公考随身练的题库与 1v1 对战接口，同时托管合并后的整站页面。

## 启动

Windows 双击 `start.bat`；Linux/Mac 执行 `./start.sh`；或者手动：

```
node server.js            # 默认 8080，被占用时 PORT=8081 node server.js
```

启动后：

- 站点：http://localhost:8080
- 后台：http://localhost:8080/#/admin ，口令 `12345678`（可用环境变量 ADMIN_PASSWORD 改）
- 同一 Wi-Fi 下手机访问：终端里会打印局域网地址

## 接口

| 方法 | 路径 | 说明 | 出处 |
| --- | --- | --- | --- |
| GET | /api/health | 健康检查，前端靠它判断有没有后端 | 新增 |
| POST | /api/registration/submit | 提交报名（姓名/手机/学校年级/方向/班型/联系时间/备注） | 原官网 registration |
| GET | /api/registration/list | 报名列表，支持 keyword/classType/examDirection/page/pageSize | 原官网 registration |
| GET | /api/registration/stats | 总数、今日新增、按班型、按方向 | 原官网 registration |
| GET | /api/registration/export | 导出 CSV（带 BOM，Excel 直接开） | 原官网 registration |
| PATCH | /api/registration/status | 改跟进状态：待联系 → 已联系 → 已报名 | 新增 |
| GET | /api/questions | 50 道行测题库 | 原随身练 questions.json |
| WS | /ws | 1v1 对战房间，与随身练同一套帧协议 | 原随身练 server.js |

管理接口都要带请求头 `x-admin-password: 12345678`，不带或不对返回 403。

## 数据

报名记录写在 `data/registrations.json`，第一次提交时自动创建；删掉这个文件等于清库。

## 与线上链接的关系

线上发布的 `app_17k4ed53uwy` 是纯前端单页，浏览器里没有服务器，只能读本机缓存。把这个目录跑起来、用 `http://localhost:8080` 打开，页面会自动切到后端模式：报名直接入库、后台显示“已连接后端服务”、三个人看到同一份名单、能改跟进状态、能导出 CSV。答辩演示建议直接跑本地服务。
