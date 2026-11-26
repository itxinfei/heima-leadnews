# xftt-admin（心飞头条 · 管理后台）设计规范（DESIGN.md）

> 这份文件是这个项目视觉的唯一依据。AI 写页面前先读它；与本文件冲突的"设计建议"一律不改。
> 与 xftt-wemedia 同体系：颜色 / 间距 / 圆角 / 字号同名同值，两端各维护一份 token 定义。

## 1. 定位
- 端类型：运营后台（PC Web）
- 模式：Operate 任务型 + Read 阅读型（内容审核）
- 组件库：Element Plus（Vue3）
- 技术栈：Vue 3 + TS + Vite + Pinia + vue-router

## 2. 色彩
| Token | 值 | 用途 |
|---|---|---|
| `--brand` | #ED4040 | 主按钮、链接、选中、关键操作 |
| `--text-inverse` | #FFFFFF | 深底上的文字 |
| `--surface-card` | #FFFFFF | 卡片、输入面 |
| `--surface-sunken` | #F0F2F5 | 登录页深灰底 |
| `--line` | #E8E8E8 | 分割线、表格线 |

规则：全站只有一个强调色；状态色只表达状态，不当装饰；正文对比度 ≥ 4.5:1。

## 3. 字体
- 字族：`"PingFang SC", "Microsoft YaHei", system-ui, sans-serif`（写真实字族，不写字体文件名）。
- 字号阶梯：12 辅助（`--font-caption`）/ 13 紧凑（`--font-small`）/ 16 区块标题（`--font-block`）/ 20 卡片数值（`--font-title`）/ 28 关键指标（`--font-display`）。
- 字重：标题 600，正文 400；金额与编号用 `font-variant-numeric: tabular-nums`。

## 4. 间距 / 圆角
- 间距只用 4 / 8 / 12 / 16 / 24 / 32（`--space-1` 到 `--space-6`）。
- 圆角：卡片 12（`--radius-lg`）、按钮与输入 6（`--radius-md`）、标签 4（`--radius-sm`）。
- 边框宽度统一 `--border-width: 1px`。
- 动效：悬停 0.15s，缓动 `cubic-bezier(.38,0,.24,1)`。

### 结构尺寸（固定布局，与 wemedia 同值）
| Token | 值 | 用途 |
|---|---|---|
| `--header-h` | 60px | 顶栏高度 |
| `--login-card-w` | 380px | 登录卡片宽 |
| `--select-w` | 240px | 工具栏搜索/下拉宽 |
| `--cover-w` / `--cover-h` | 120px / 80px | 审核封面图 |
| `--content-max-w` | 760px | 发布页正文最大宽 |
| `--chart-h` | 360px | 统计图表高 |
| `--material-min-w` / `--material-min-h` | 160px / 200px | 素材网格最小宽/高 |
| `--material-thumb-h` | 120px | 素材缩略图高 |
| `--letter-spacing-display` | 4px | 品牌字标题字距 |

## 5. 组件规范
- 卡片：白底、radius 12、内边距 20–24，卡片内不再嵌卡片。
- 按钮：主按钮用 Element `type="primary"`；危险操作用文字按钮；删除类操作必须二次确认。
- 表格：操作列右对齐、分页右对齐；空数据走空态说明。
- 空态：一句说明 + 一个引导动作，禁止纯图标白屏。
- 反馈：成功/失败用 Message，停留 ≥ 2s；文案写清"发生了什么 + 怎么办"。

## 6. 禁用清单
渐变文字、紫蓝渐变按钮、毛玻璃、emoji 当图标、假状态徽章与闪烁小圆点、
卡片套卡片超过两层、左侧彩色竖条当强调、所有元素同一个圆角、
编造数据冒充真实、"现代化/简洁/优雅"这类空话。

## 7. 落地位置
- token 定义：`src/theme.css`（`:root`，字面量只允许出现在该文件）
- 全局入口：`src/main.ts` 引入 element css → theme.css
- 页面局部样式：各页面 scoped 样式，只允许 `var()` 取值；需要命中子组件根节点时挂 class，不用 `:deep()`
- 守卫：`stylelint.config.cjs`（新增裸值必须为 0）

## 8. 验收
```bash
npx stylelint "src/**/*.{vue,scss,css}"   # 新增裸值 0
python ~/.aiglobal/ui-kit/audit.py .      # 得分环比不下降
```
