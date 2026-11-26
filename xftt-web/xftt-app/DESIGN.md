# xftt-app 设计规范（心飞头条 C 端）

> **本文件是 UI 唯一真源**：色彩/间距/圆角/字号/状态/组件参数只在这里定义一次；token 值见 `src/tokens.css`。页面代码只允许 `var(--*)` 引用，不允许写字面量，也不允许另建一套口径。
> 方向=品类标准 canon。目标感：科技感 + 简约、纯色、无渐变、无装饰性阴影。
> 维护要求：改规范先改本文件与 `tokens.css` 两处，再改页面；禁止页面私自调色/调距。

## 1. 项目身份

- **端形态**：移动 App（iOS/Android 原生包 + H5），uni-app 3 编译；非桌面后台
- **屏幕宽度**：设计稿宽 750rpx = 设备屏宽
- **主流设备**：375pt（iPhone 14）、320pt（iPhone SE，小屏）、428pt（大屏）
- **栅格**：页边距 `--space-6`；卡片内边距 `--space-3`/`--space-4`；模块间距 `--space-6`；列表行高 112rpx
- **断点**：≤360pt 缩小封面高度与频道行高；≥414pt 仅放大卡片留白；不使用媒体查询切换布局
- **安全区**：自定义导航由 `page-wrap` 统一占位状态栏；底部固定操作条必须加 `padding-bottom: env(safe-area-inset-bottom)`
- **滚动**：页面纵向滚动，禁止横向滚动；频道条是唯一允许横向滑动的区域

## 2. 字体排版

- **字族**：`system-ui, -apple-system, "PingFang SC", "Helvetica Neue", Arial, sans-serif`
- **字号阶梯**：5 档，见第 4 节 token 速查
- **标题样式**：
  - 一级标题（详情标题）：`--font-strong` / 600 / 行高 1.4
  - 二级标题（区块标题）：`--font-title` / 600 / 行高 1.4
  - 卡片标题：`--font-title` / 600 / 行高 1.45，最多 2 行
  - 正文：`--font-body` / 400 / 行高 1.7
  - 辅助信息（来源/时间/计数）：`--font-caption` / 400 / 行高 1.5
- **字重**：正文 400；按钮与强调 500；标题 600；全站只用这三档
- **换行与截断**：单行省略用 `ellipsis`；多行省略最多 2 行（`-webkit-line-clamp: 2`）；长数字不换行

## 3. 色彩

**主色** `--brand #f74346` —— 品牌红。历史遗留 `#ED4040`、`#ff6b35` 全部废弃，新代码禁止再出现。

**中性色**
| 用途 | token | 值 |
| --- | --- | --- |
| 标题/重要文字 | `--text-title` | #1a1a1a |
| 正文 | `--text-body` | #4e5969 |
| 辅助/说明 | `--text-secondary` | #86909c |
| 占位/禁用 | `--text-placeholder` | #a9aeb8 |
| 页面底色 | `--surface-page` | #f7f7f7 |
| 卡片底 | `--surface-card` | #ffffff |
| 输入框/占位底 | `--surface-muted` | #f2f3f5 |
| 分隔线 | `--line` | #e5e6eb |

**功能色**
| 语义 | 前景 | 底色 | 场景 |
| --- | --- | --- | --- |
| 成功 | `--success` #07c160 | `--success-bg` | 实名通过、提交成功 |
| 警告 | `--warning` #ff9500 | `--warning-bg` | 审核中、待补充资料 |
| 危险 | `--danger` #de3026 | `--danger-bg` | 审核失败、删除、未实名提示 |
| 进行中 | `--brand` | `--brand-subtle` | 频道选中、按钮按下 |

**色底规则**：浅底场景必须"浅底 + 深一档文字"配对（如 `--warning-bg` 配 `--warning`），不允许只给底色不给文字色。
**深色模式**：本阶段不支持，不预留 token。

## 4. token 速查（含值）

```css
/* 品牌 */   --brand:#f74346;  --brand-dark:#d93a3d;  --brand-subtle:#fff1f0;
/* 文字 */   --text-title:#1a1a1a; --text-body:#4e5969; --text-secondary:#86909c;
             --text-placeholder:#a9aeb8; --text-inverse:#ffffff;
/* 面 */     --surface-page:#f7f7f7; --surface-card:#ffffff; --surface-muted:#f2f3f5;
/* 线 */     --line:#e5e6eb; --line-strong:#c9cdd4;
/* 语义 */   --success:#07c160; --success-bg:#e8f7ee;
             --warning:#ff9500; --warning-bg:#fff4e5;
             --danger:#de3026;  --danger-bg:#fdecea;
/* 间距 */   --space-1:4rpx; --space-2:8rpx; --space-3:12rpx; --space-4:16rpx;
             --space-5:20rpx; --space-6:24rpx; --space-8:32rpx; --space-10:40rpx;
/* 圆角 */   --radius-sm:8rpx; --radius-md:12rpx; --radius-lg:16rpx; --radius-pill:999rpx;
/* 字号 */   --font-caption:22rpx; --font-body:28rpx; --font-title:32rpx;
             --font-strong:36rpx; --font-display:48rpx;
/* 字重 */   --weight-regular:400; --weight-medium:500; --weight-semibold:600;
/* 其他 */   --shadow-pop:0 -8rpx 24rpx rgba(0,0,0,.08);  --mask:rgba(0,0,0,.45);
```

> 改这里必须同步 `src/tokens.css`；两者不一致即视为违规。

## 5. 组件与状态要点

### 5.1 导航容器（page-wrap）
- 高度：状态栏 + 44px；标题 `--font-title`/600 居中，最多 1 行省略
- 返回按钮：热区 44×44px（≥88rpx），左对齐 `--space-3`；线性箭头图标（禁 emoji/文字箭头）
- tabBar 页不显示返回；第一页点返回回 `pages/index/index`

### 5.2 按钮
| 类型 | 高度 | 圆角 | 字色/底色 | 说明 |
| --- | --- | --- | --- | --- |
| 主按钮 | 88rpx | `--radius-pill` | `--text-inverse` / `--brand` | 登录、保存、提交、发送 |
| 次要按钮 | 72rpx | `--radius-pill` | `--text-inverse` / `--surface-muted` | 取消 |
| 文字按钮 | — | — | `--text-secondary` | 清除历史、取消回复 |
- 禁用态：`opacity: 0.4`；按下态：`opacity: 0.6`
- 主操作热区 ≥ 88rpx；小尺寸胶囊按钮视觉可 44rpx，但热区用 `::before` 外扩到 88rpx

### 5.3 输入框
- 高度 72–80rpx；底色 `--surface-muted`；圆角 `--radius-md`（搜索框 `--radius-pill`）
- 占位符 `--text-placeholder`；字号 `--font-body`；无边框，靠底色区分
- 下划线式输入（登录页）用 `--line` 1px 底线，聚焦时换 `--line-strong`（本期不做动效）

### 5.4 卡片（文章卡）
- 三种版式：单图右图 96×64px（半径 `--radius-sm`）、大图 16:9（半径 `--radius-md`）、三图等分
- 卡片内边距 `--space-3`；卡与卡之间用 1px `--line` 分隔，不用投影
- 已读：标题降为 `--text-secondary` 且去掉 600 字重（APP-F22）
- 元信息（来源 · 时间 · 互动数）一行 `--font-caption` / `--text-secondary`

### 5.5 列表行（用户/关注/收藏）
- 行高 112rpx；头像 80rpx 圆形；主信息 `--font-title`，次信息 `--font-caption`
- 收藏行右侧封面 190×130rpx，圆角 `--radius-sm`

### 5.6 频道 chips
- 胶囊：高 56rpx、左右 `--space-4`、圆角 `--radius-pill`
- 未选：`--text-body` 无底；选中：`--brand` + 600 字重（首页）或 `--brand-subtle` 底 + `--brand`（搜索标签）
- 排行前三的序号用 `--brand`，其余 `--text-placeholder`

### 5.7 状态
- **空态**：居中，图标（线性）+ 主文案 `--font-body`/title + 副文案 `--caption`/secondary，需要时给主按钮
- **加载态**：页面级用骨架/居中文案 `--text-placeholder`；按钮内联 loading 转圈
- **错误态**：文案 `--danger` 或 secondary + 「重试」文字按钮
- **超长文本**：标题/昵称 2 行截断；URL、文件名破折号截断，不撑破布局
- **超多数据**：列表上拉分页（每页 10 条）；频道条横滑；搜索结果超过 1 屏正常滚动

### 5.8 半屏弹层（分享）
- 遮罩 `--mask`；面板顶圆角 `--radius-lg`；标题 `--font-body`/secondary
- 入口格 20% 宽；图标用线性 SVG/自绘，禁用 emoji 方块
- 底部「取消」为主按钮样式，下沿留 `env(safe-area-inset-bottom)`

## 6. 禁止清单

- 渐变（文字/背景/按钮）、毛玻璃、彩色投影
- emoji 当图标；假状态徽章；左侧彩色竖条当强调
- 卡片套卡片超过两层；所有元素同一个圆角
- 裸色值、裸间距/圆角/阴影（stylelint `declaration-strict-value` 守卫，迁移期 warning，清零后切 error）
- `!important`、`:deep()` 穿透
- 单位混用：新代码长度一律 rpx；宽度百分比的适配场景除外
- 遗留色 `#ED4040` / `#ff6b35` / `#C6342F` 继续扩散
- 同一动作多个名字（全站统一「保存」「发送」「取消」「重试」）
- 「以上就是…」式总结文案进界面

## 7. 验收

- 每屏五态齐全：空态 / 加载态 / 错误态 / 超长文本 / 超多数据
- `npx vue-tsc --noEmit` + `npm run build:h5` 通过
- `npx stylelint "src/**/*.{vue,less}"`：本次新增违规为 0
- 截图自查：桌面与手机宽度各一张，核对标题层级、留白节奏、主色位置
