# 变更日志（CHANGELOG）

> 格式：`日期 | 模块 | 变更内容 | 提交`
> 类型前缀遵循 Conventional Commits：feat / fix / docs / style / refactor / test / chore。
> 所有功能与文档变更必须在本文件追加记录。

---

## [未发版] 2026-10-23

| 日期 | 模块 | 变更内容 | 提交 |
|---|---|---|---|
| 2026-10-23 | docs | 新增文档中心索引 `docs/README.md`，统一全部文档的导航与写作约定 | 待提交 |
| 2026-10-23 | docs | 新增架构设计说明书——分层架构、模块依赖、核心调用链、数据架构与已知风险 | 待提交 |
| 2026-10-23 | docs | 新增环境搭建与启动指南——依赖清单、端口表、Nacos 配置集、自检清单与常见问题 | 待提交 |
| 2026-10-23 | docs | 新增接口清单——扫描全部 Controller 汇总三端接口与待实现清单 | 待提交 |
| 2026-10-23 | docs | 新增部署运维手册——部署拓扑、构建产物、健康检查、发布流程与故障排查 | 待提交 |
| 2026-10-23 | docs | 新增开发规范——Java/Vue 编码规范、安全要求、分支与提交规范、评审清单 | 待提交 |
| 2026-10-23 | docs | 新增本文件并回填历史变更记录 | 待提交 |
| 2026-10-24 | build | 移除冗余 service-nacos 示例模块（父工程聚合移除 + 文档同步） | 待提交 |
| 2026-10-24 | build | 补齐 admin/behavior/crawler/login/user 应用模块可执行 jar 打包插件 | 待提交 |
| 2026-10-24 | feat | M4 人工审核工作台后端（AD-F07/F08）：新增 /api/v1/admin/review 的 list/detail/pass/reject；自动审核改为初筛后转人工(3)；通过复用发布落库(publishTime 未来置 8)、驳回置 2+理由+通知用户；WmNewsMapper 增管理端按 status 分页查询；含单测 | 待提交 |
| 2026-10-24 | feat | M4 status=8 定时自动发布：新增 WmNewsAutoPublishJob（Quartz 每分钟扫描 status=8 且发布时间已到的文章，逐篇复用 reviewSuccessSaveAll 自动发布，单篇事务+失败隔离）+ WmNewsMapper.selectScheduledPublishList + ReviewMediaArticleService.publishScheduledArticles；含单测 | 待提交 |
| 2026-11-26 | fix | 分页契约统一与列表口径修复：`/api/v1/media/material/list` 改返 PageResponseResult；admin/wemedia/app 请求层透传分页外壳，列表字段对齐后端 SNAKE_CASE（认证状态列、审核详情作者/时间、频道默认标记/创建时间、新闻创建时间、登录用户信息、关注粉丝名称/时间）；删除冗余分页类型只留一种 `PageResult` | 已提交 |
| 2026-11-27 | fix | 热榜调度修复：`computeHotArticle` 每轮重算前清理当天已写入数据（原只插不删会无限累积），新增 `ApHotArticlesMapper.deleteByCreatedTimeGreaterEqual`；新增 `ApHotArticleScheduler` 以 Spring `@Scheduled`（每 5 分钟）替代从未生效的 Quartz Job | 待提交 |

---

## [v1.0.0] 2026-10-22 — 技术栈升级与前后端重构

### feat（功能）

| 日期 | 模块 | 变更内容 | 提交 |
|---|---|---|---|
| 2026-10-22 | xftt-app | APP-F11 搜索闭环：搜索页对接 ES 关键词搜索、联想词与历史接口 | `067bf2b2` |
| 2026-10-22 | 前端三端 | 主题色统一为头条设计令牌（#ED4040）；APP 首页新增搜索胶囊顶栏与搜索页 | `ef878965` |
| 2026-10-22 | xftt-article / behavior | 补齐 APP 端频道与评论后端接口，前端行为接口对齐 behavior 服务 | `68d5eb06` |
| 2026-10-22 | xftt-app | 频道接口动态加载，详情页新增评论栏与分享栏 | `559b29f1` |
| 2026-10-22 | 前端三端 | 重构为 xftt-app（uni-app Vue3）、xftt-wemedia 与 xftt-admin（Vue3 + Element Plus） | `c4c90d4d` |
| 2026-10-22 | 后端全量 | 新增 xftt-* 微服务模块（com.xftt 包迁移后的完整代码） | `13d78655` |

### docs（文档）

| 日期 | 模块 | 变更内容 | 提交 |
|---|---|---|---|
| 2026-10-22 | docs | 需求文档补充逐页 PRD、数据埋点、性能指标与验收流程章节 | `73fce28b` |
| 2026-10-22 | docs | 需求文档补充今日头条设计规范章节——设计令牌、布局框架、详情页交互与管理端基准 | `3d5f07d6` |
| 2026-10-22 | docs | 新增需求文档——三端功能基线、接口契约、里程碑与风险清单 | `fe98d35f` |

### style（样式）

| 日期 | 模块 | 变更内容 | 提交 |
|---|---|---|---|
| 2026-10-22 | 前端三端 | 改版为今日头条风格——品牌红主题、频道栏信息流、红色 TabBar | `62e8ec46` |

### refactor / chore（重构与杂项）

| 日期 | 模块 | 变更内容 | 提交 |
|---|---|---|---|
| 2026-10-22 | 后端全量 | 删除旧 xinfei-leadnews-* 模块（已迁移至 xftt-* 与 com.xftt 包） | `18fbba27` |
| 2026-10-22 | 基础设施 | SCG 5 新前缀配置、MyCat com.xftt 包迁移与文档更新 | `a38f6902` |
| 2026-10-21 | 后端全量 | 升级至 Spring Boot 4.1.1 与 JDK 25 | `b0fbd287` |

---

## 历史

| 日期 | 模块 | 变更内容 | 提交 |
|---|---|---|---|
| 2025-12-23 | README | 项目说明更新（心飞头条原始基线） | `6b956bd6` 及更早 |

---

## 版本规划

| 版本 | 计划内容 | 状态 |
|---|---|---|
| v1.0.0 | 技术栈升级 + 包名重构 + 前端三端重构 | 已完成 |
| v1.1.0 | 自媒体发布闭环（M4）+ 搜索闭环（M5） | 进行中（M4 主链路已联调、M5 查询已通） |
| v1.2.0 | 热点计算与冷热分离（M6） | 待开发 |
| v2.0.0 | 打包部署（M8）+ 爬虫与图片服务恢复（M7） | M8 进行中（打包插件已补齐），M7 待开发 |
