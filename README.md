# 七洛管理系统轻量框架（qiluo）

七洛（qiluo）是一个轻量级管理系统框架：保留 RBAC 权限模型、动态菜单路由、操作/登录日志、字典与参数配置、文件上传与对象存储等核心能力，不含代码生成、定时任务、部门岗位、数据权限、多数据源、服务器监控等重型模块，适合作为中小型管理系统的精简起点。

- 后端：Spring Boot 3.5 + Maven 多模块，包名 `com.qiluo`，统一接口协议（`AjaxResult` / `TableDataInfo` / 动态路由 `RouterVo`）
- 前端：`qiluo-ui` 单页应用（Vue 3.5 + TypeScript + Naive UI），接口统一走 `/dev-api` 代理前缀
- 扩展能力：通知公告（Markdown 渲染 + 已读跟踪）、首页概览与数据大屏、可配置保留期的数据清理、多形态验证码、分层限流、多主题配色

> 仓库根目录放置 `README.md`、`LICENSE` 与截图资源 `assets/`；项目源码与 Maven 工程位于 `qiluo/` 目录。

## 界面预览

| 登录页 | 首页概览 |
| --- | --- |
| ![登录页](assets/screenshots/01-login.png) | ![首页概览](assets/screenshots/02-dashboard.png) |
| 数据大屏 | 用户管理 |
| ![数据大屏](assets/screenshots/03-screen.png) | ![用户管理](assets/screenshots/04-user.png) |

## 技术栈

| 端 | 技术 |
| --- | --- |
| 后端 | Spring Boot 3.5.8 · JDK 17 · MyBatis（mybatis-spring-boot-starter + PageHelper 分页）· HikariCP · Redis（Spring Data Redis + Lettuce） |
| 安全 | Spring Security + JWT（jjwt）· tianai-captcha 1.5.2 多形态验证码 · XSS 过滤 / 参数校验 |
| 存储 | MySQL 5.7 / 8.0 · AWS S3 SDK v2（对象存储，兼容本地磁盘 / 阿里云 OSS / 腾讯云 COS / MinIO） |
| 文档导出 | Apache POI 4.1.2（`@Excel` + `ExcelUtil` 导入导出） |
| 前端 | Vue 3.5 · Vite · TypeScript · Naive UI · Pinia · Vue Router · ECharts · Axios |

## 模块结构

以下模块均位于 `qiluo/` 工程目录下。

| 模块 | 职责 |
| --- | --- |
| `qiluo-common` | 通用层：常量、异常、注解、工具类、统一响应与分页封装、Excel / 文件上传工具、数据清理 SPI（`CleanupHandler`） |
| `qiluo-framework` | 框架层：Spring Security 认证鉴权、JWT 过滤器、多形态验证码资源注册、AOP 操作日志与限流、对象存储客户端（SPI + S3/本地实现）、Redis 配置 |
| `qiluo-system` | 系统业务层：用户 / 角色 / 菜单 / 字典 / 参数 / 日志 / 文件 / 存储配置 / 通知公告 / 数据清理 / 限流的 domain + mapper + service |
| `qiluo-admin` | Web 入口：启动类 `QiluoApplication`、全部 Controller、`application.yml`、日志配置、验证码背景图资源 |
| `qiluo-ui` | 前端应用：动态路由 + Naive UI 按需引入，登录 / 首页 / 数据大屏 / 系统管理 / 系统监控 / 配置中心页面 |

后端依赖方向：`qiluo-admin → qiluo-framework → qiluo-system → qiluo-common`。

## 快速开始

前置环境：JDK 17、Maven 3.9+、Node.js `^22.18.0 || >=24.12.0`、MySQL 5.7 / 8.0、Redis。

1. **建库导库**：创建 MySQL 数据库（默认库名 `qiluo`），执行 `qiluo/sql/qiluo.sql` 一条脚本完成全部建表与初始化数据（RBAC、通知公告、数据清理、数据大屏等均已内置，无需其他脚本）。

2. **配置数据库 / Redis / 密钥**：`qiluo/qiluo-admin/src/main/resources/application.yml` 使用环境变量占位（`main` 分支不含真实凭证），启动前按需设置；也可直接修改该文件中的占位值：

   | 环境变量 | 说明 | 默认值 |
   | --- | --- | --- |
   | `QILUO_DB_HOST` / `QILUO_DB_PORT` / `QILUO_DB_NAME` | MySQL 主机 / 端口 / 库名 | `localhost` / `3306` / `qiluo` |
   | `QILUO_DB_USERNAME` / `QILUO_DB_PASSWORD` | MySQL 用户名 / 密码 | 空（需配置） |
   | `QILUO_REDIS_HOST` / `QILUO_REDIS_PORT` | Redis 主机 / 端口 | `localhost` / `6379` |
   | `QILUO_REDIS_PASSWORD` | Redis 密码 | 空 |
   | `QILUO_TOKEN_SECRET` | JWT HS512 密钥，建议使用足够长的随机串 | 空（需配置） |
   | `QILUO_UPLOAD_PATH` | 本地存储上传目录 | `./uploadPath` |

   ```bash
   # Linux / macOS 示例（Git Bash 同理）
   export QILUO_DB_USERNAME=qiluo
   export QILUO_DB_PASSWORD=your_db_password
   export QILUO_TOKEN_SECRET="$(openssl rand -base64 64 | tr -d '\n')"
   ```

3. **后端打包运行**：进入 `qiluo/` 目录执行 `mvn package`，产物为 `qiluo-admin/target/qiluo-admin.jar`，运行：

   ```bash
   cd qiluo
   mvn package
   java -jar qiluo-admin/target/qiluo-admin.jar
   ```

   默认端口 `8080`（也可在 IDE 中直接启动 `QiluoApplication`）。

4. **前端启动**：进入 `qiluo/qiluo-ui` 目录执行：

   ```bash
   cd qiluo/qiluo-ui
   npm i
   npm run dev
   ```

   访问 `http://localhost:5173`。开发环境 `.env.development` 中 `VITE_APP_BASE_API=/dev-api`，由 Vite 代理到 `http://localhost:8080` 并去掉前缀。

5. **前端生产构建**：`npm run build`（先 `vue-tsc` 类型检查再 Vite 构建），产物在 `qiluo/qiluo-ui/dist`。

## 默认账号

| 账号 | 密码 | 说明 |
| --- | --- | --- |
| admin | admin123 | 超级管理员 |

> 首次部署后请立即修改默认密码，并在生产环境替换 `QILUO_TOKEN_SECRET` 等密钥配置。

## 核心能力

- **动态 RBAC**：`sys_menu` 为唯一事实源，同一棵菜单树同时驱动前端动态路由与后端方法级鉴权；后端接口通过 `@PreAuthorize("@ss.hasPermi('system:user:list')")` 声明权限字符，前端按钮通过 `v-hasPermi` 控制显隐。
- **通知公告**：`/system/notice` CRUD（Markdown 内容），首页公告展示与已读跟踪（`sys_notice_read` 表），公告内容经 marked + DOMPurify 渲染。
- **首页概览与数据大屏**：首页提供欢迎横幅、通知公告、文件存储概览（`/dashboard/home`、`/dashboard/notices`）；数据大屏提供登录趋势 / 操作分布 / 在线数 / 库表体量等运营级统计（菜单「系统管理 → 数据大屏」，权限 `system:screen:list`）。
- **数据清理**：`CleanupHandler` SPI 扩展点 + Spring 原生每日 04:00 定时清理（`CleanupSchedule`）；各清理项保留天数存 `sys_config`，键为 `sys.cleanup.<key>`，值为 0 表示停用，「系统监控 → 数据清理」页面可查看与修改。
- **分层限流**：`@RateLimiter` 注解 + Redis Lua 固定窗口计数，配合限流过滤器实现角色 / IP 维度限流、验证码阈值与封禁策略（「配置中心 → 访问限流」页面可维护）。
- **多形态验证码**：支持滑块 `SLIDER`、旋转 `ROTATE`、滑动还原 `CONCAT`、文字点选 `WORD_IMAGE_CLICK`，由 `sys.account.captchaTypes` 配置（单值固定或逗号分隔随机混用，缺省回落 `SLIDER`）。
- **多主题配色**：谷歌风 / 极简 / 极客 / 小清新四套预设 + 自定义主色派生，纯前端持久化（localStorage `ql-settings`），页面颜色统一消费 `--ql-*` CSS 变量。
- **站点动态配置**：站点名称 / 标题、开放注册开关、验证码开关等存 `sys_config`，经匿名接口 `GET /site/config` 下发；注册接口 `POST /register` 匿名可访问，默认关闭（`sys.account.registerEnabled=false`），开启后注册仅写入用户表，角色由管理员分配。
- **Excel 导入导出**：基于 Apache POI 4.1.2 的 `@Excel` 注解 + `ExcelUtil`，用户 / 角色 / 日志等列表页支持导出。

## 对象存储与文件上传

- 存储配置预置于 `sys_oss_config` 表的 4 行记录：`local`（默认，本地磁盘模式）、`aliyun`、`tencent`、`minio`
- `local` 模式开箱即用：文件落盘目录取 `QILUO_UPLOAD_PATH`（`qiluo/qiluo-admin/src/main/resources/application.yml` 中 `qiluo.profile`，默认 `./uploadPath`），经 `/profile/upload/**` 静态映射访问
- 使用云存储 / MinIO：在「系统管理 → 存储配置」中填写 `endpoint`、`access_key`、`secret_key`、`bucketName`，再将该配置设为默认；`secret_key` 列表回显为掩码 `******`，编辑时保持掩码不会覆盖真实密钥
- `sys_file` 表只保存相对 key 与文件类型等元数据，不落完整 URL；访问地址按「当前默认存储」动态签发——云存储为预签名 URL（有时效），本地存储为 `/profile/upload/` 静态路径
- 生产环境应通过环境变量或外部配置注入云存储密钥，避免明文密钥入库与提交到仓库

## 验证码

登录页使用 tianai-captcha（1.5.2）多形态验证码，后端接口 `GET /captcha/generate` 与 `POST /captcha/check`：

- 类型由 `sys_config` 的 `sys.account.captchaTypes` 控制（单值固定，逗号分隔随机混用，缺省回落 `SLIDER`）
- 背景图位于 `qiluo/qiluo-admin/src/main/resources/captcha/bg`（`bg1.jpg` ~ `bg6.jpg`），由 `CaptchaResourceConfiguration` 注册进资源库；滑块模板 / 字体使用 tianai 内置资源
- 前端为自绘组件 `qiluo/qiluo-ui/src/utils/captcha/CaptchaPanel.vue`（调度器），按后端下发的 `captcha.type` 分发 `DragCaptchaBody.vue`（拖拽类）与 `WordClickCaptchaBody.vue`（文字点选）

## 扩展指引：部门 / 岗位回填

`sys_user.dept_id` 字段已预留（可空、含 `idx_dept_id` 索引），前后端均不做强依赖。如需恢复部门 / 岗位能力，可参考同类管理框架的 dept / post 设计，按 qiluo 的模块边界加回：

1. 后端在 `qiluo/qiluo-system` 补充 dept / post 的 domain、mapper、service（如需补建 `sys_dept` / `sys_post` 表），在 `qiluo/qiluo-admin` 加对应 Controller
2. 前端在 `qiluo/qiluo-ui` 增加页面与 `src/api/system.ts` 接口封装
3. 追加菜单与权限字符的 `sys_menu` SQL（权限字符命名沿用 `system:dept:*` 风格即可）

## 相对参考框架的差异

**已移除（勿回填）：**

- 代码生成（gen 模块与 `gen_*` 表）
- 定时任务（quartz 模块与 `sys_job` 表；新增定时任务使用 Spring 原生 `@Scheduled`）
- 部门 / 岗位（dept / post 模块与 `sys_dept`、`sys_post` 表；`sys_user.dept_id` 仅预留字段）
- 数据权限（`@DataScope` 注解、data_scope 过滤与部门树关联列）
- 多数据源（Druid / dynamic-datasource，改用 Spring Boot 默认 HikariCP 单数据源）
- 服务器监控（Server / oshi；监控菜单仅保留缓存监控 `monitor/cache` 与在线用户 `monitor/online`）
- AI 对话（原 `qiluo-ai` 模块与 `ai_*` 三表，含 SSE 流式链路）

**已回补 / 新增：**

- 通知公告：`/system/notice` CRUD（Markdown 内容）+ 首页公告展示与已读跟踪（`sys_notice_read` 表，`/dashboard/notices*` 登录即可访问）
- 数据大屏：ECharts 可视化页面（`GET /dashboard/screen`）
- 数据清理：`CleanupHandler` SPI 扩展点 + 每日 04:00 定时清理（保留天数存 `sys_config`，键 `sys.cleanup.<key>`）
- 分层限流：`@RateLimiter` + 角色 / IP 维度限流策略与限流日志
- 多形态验证码：SLIDER / ROTATE / CONCAT / WORD_IMAGE_CLICK
- 多主题配色：四预设 + 自定义主色派生，纯前端持久化

**配置开关控制（默认关闭）：**

- 开放注册：`POST /register` 匿名接口 + 登录页注册入口，由参数 `sys.account.registerEnabled`（true / false）控制；注册仅插 `sys_user` 单表不挂角色，角色由管理员后续分配
- 站点名称 / 浏览器标题：参数 `sys.site.name`、`sys.site.title`，经匿名接口 `GET /site/config` 下发，登录页 / 侧边栏 / 标签页标题动态渲染

**保留：**

- POI 4.1.2：`@Excel` 注解 + `ExcelUtil` 的 Excel 导入导出能力完整保留，用户 / 角色 / 日志等列表页仍可导出
- 文件按钮级权限：文件查询 / 上传 / 下载 / 删除（`system:file:query|upload|download|remove`），通用端点 `/common/upload|download` 同样纳入 `system:file:*` 权限控制

## 分支说明

- `main`：开源发布主分支，仅该分支会推送至远程仓库；已移除本地凭证等敏感配置
- `dev`：本地开发分支，保留本地运行配置，不推送至远程

## 许可证

本项目基于 [MIT License](LICENSE) 开源，Copyright (c) 2026 [nyx-1037/qiluo](https://github.com/nyx-1037/qiluo)。
