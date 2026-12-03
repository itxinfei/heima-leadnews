# 前端技术栈定版与升级台账（xftt-wemedia）

> 全局定版真源：`D:\MyCode\部署手册-中间件与数据.md` §2.2（2026-12-02 冻结，npm registry 逐项实测）
> 本文件记录：本项目当前版本 -> 基线差距 -> 升级进度。做一半失忆时先读这份。
> 与 xftt-admin 同版演进，两份台账同步维护。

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

- [x] vue ^3.5.12 -> **^3.5.46**（npm build 验证）
- [x] vue-router ^4.4.5 -> **^5.6.0**（跨大版本，peer 实测满足）
- [x] pinia ^2.2.6 -> **^4.1.0**（跨大版本）
- [x] element-plus ^2.8.6 -> **^2.14.9**
- [x] @vitejs/plugin-vue ^5.1.4 -> **^6.1.1**
- [x] typescript ^5.6.3 -> **^6.0.3**（tsconfig 同步 ignoreDeprecations: 6.0）
- [x] vite ^5.4.10 -> **^8.4.1**（跨 3 个大版本）
- [x] vue-tsc ^2.1.10 -> **^3.3.14**（build 脚本 `vue-tsc --noEmit && vite build` 实测通过；tsconfig 同步加 `ignoreDeprecations: 6.0`）
- [x] stylelint ^14.16.1 -> **^18.2.0**（同 admin：移除停更的 config-prettier 依赖与 extends，postcss-html -> 2.0.1、declaration-strict-value -> 1.13.0、stylelint-less ^5.0.0 保留（peer ^18 兼容）；stylelint 直跑实测 0 violation）
- [x] eslint / sass：实测本应用均无该依赖，台账该项不适用

## 三、升级铁律

1. 一次一队，改完 npm build 验证再进下一队
2. 与 xftt-admin 保持同版，任何一边升另一边必须同步
