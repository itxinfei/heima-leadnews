# 前端技术栈定版与升级台账（xftt-web）

> 全局定版真源：`D:\MyCode\部署手册-中间件与数据.md` §2.2（2026-12-02 冻结，npm registry 逐项实测）
> 本文件记录：本项目当前版本 -> 基线差距 -> 升级进度。做一半失忆时先读这份。
> xftt-admin 与 xftt-wemedia 同版演进，两份台账同步维护。

## 一、定版基线（全系列 Vue 3 前端唯一口径）

| 组件 | 定版 | 组件 | 定版 |
| --- | --- | --- | --- |
| vue | **3.5.46** | vue-router | **5.6.0** |
| vite | **8.4.1** | @vitejs/plugin-vue | **6.1.1** |
| pinia | **4.1.0** | typescript | **6.0.3** |
| vue-tsc | **3.3.14** | @types/node | **26.6.11** |
| element-plus | **2.14.9**（基线） | eslint | **10.16.0** |
| stylelint | **18.2.0** | sass | **1.108.2** |

## 二、本项目当前版本 -> 基线差距（2026-12-03 实测升级后）

- [x] vue ^3.5.12 -> **^3.5.46**（RuoYi 血统，npm build 验证）
- [x] vue-router ^4.4.5 -> **^5.6.0**（跨大版本，peer 实测满足）
- [x] pinia ^2.2.6 -> **^4.1.0**（2->4 跨大版本）
- [x] element-plus ^2.8.6 -> **^2.14.9**
- [x] @vitejs/plugin-vue ^5.1.4 -> **^6.1.1**（5->6 需 vite 7+，已同步 vite 8）
- [x] typescript ^5.6.3 -> **^6.0.3**（tsconfig 同步 ignoreDeprecations: 6.0）
- [x] vite ^5.4.10 -> **^8.4.1**（跨 3 个大版本）
- [x] vue-tsc ^2.1.10 -> **^3.3.14**（2->3 跨大版本）
- [x] stylelint ^14.16.1 -> **^18.2.0**（跨大版本：stylelint-config-prettier 9.0.5 peer 封顶 <15 不可用，依赖与配置 extends 一并移除——该包已停更、stylelint 18 不再需要它关格式冲突；postcss-html ^0.36.0 -> **^2.0.1**、stylelint-declaration-strict-value ^1.10.11 -> **^1.13.0**（peer ≥16 ≤18 实测兼容）；`lint:style` 实测 0 violation）
- [x] eslint / sass：实测本应用均无该依赖，台账该项不适用

## 三、升级铁律

1. 一次一队，改完 npm build 验证再进下一队
2. vue-tsc 3 时代 build 必须含 `vue-tsc --noEmit` 类型检查（本项目 scripts 待核）
3. RuoYi 血统 pinia 2->4 注意 store 写法兼容（defineStore setup 风格不变）
