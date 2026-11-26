/**
 * UI 守卫层 —— 由 ~/.aiglobal/ui-kit/init.ps1 生成
 * 让 DESIGN.md 里的 token 变成"写了就报错"。迁移期用 warning，改完切 error。
 * 放行：src/style 是 token 定义处，允许字面量。
 */
module.exports = {
  defaultSeverity: "error",
  extends: ["stylelint-config-prettier"],
  // 工程内只有 .vue（内部 scss/css），无独立 .less；stylelint-less 与本项目 stylelint@14 不兼容，故不加载
  customSyntax: "postcss-html",
  plugins: ["stylelint-declaration-strict-value"],
  rules: {
    "scale-unlimited/declaration-strict-value": [
      [
        "/color$/", "background", "fill", "stroke", "box-shadow", "border-radius",
        "padding", "padding-top", "padding-right", "padding-bottom", "padding-left",
        "margin", "margin-top", "margin-right", "margin-bottom", "margin-left",
        "gap", "row-gap", "column-gap"
      ],
      {
        ignoreValues: ["transparent", "currentColor", "inherit", "none", "auto", "unset", "initial", "0", "0px", "100%", "50%"],
        severity: "warning",
        message: "禁止裸值：颜色用 var(--brand)，间距用 var(--space-N)，圆角用 var(--radius-N)"
      }
    ],
    "declaration-no-important": [true, {
      severity: "warning",
      message: "不要用 !important：优先 var(--td-*) / var(--el-*) 覆盖或换用组件插槽"
    }]
  },
  ignoreFiles: ["src/style/**", "node_modules/**", "dist/**", "**/*.min.css"]
};