/**
 * 样式存量基线守卫（规则 7.7）—— 由 ~/.aiglobal/ui-kit/init.ps1 生成
 *
 * stylelint 违规按「文件 + 规则 + 该行声明文本」生成指纹：
 *   基线内放行、新增即失败；同时盯内联 style= 与直写表格标签的数量只降不升。
 *
 * 用法：
 *   npm run ui:check               检查（有新增就退出码 1）
 *   npm run ui:baseline            首次生成 / 清完一页后下调基线
 *
 * 注意：基线是债务清单，不是许可证。清掉一页才允许下调一次，
 *       不要用它把新写的裸值洗成存量。
 */
import { spawnSync } from 'node:child_process';
import { readFileSync, writeFileSync, existsSync, readdirSync, statSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const BASELINE_FILE = path.join(ROOT, 'ui-style-baseline.json');
const GLOB = 'src/**/*.{vue,less,css}';
// .scss 单独跑一轮：stylelint 14 起不内置 scss 解析，需要 postcss-scss。
// 用 --custom-syntax 在命令行覆盖，就不必改各项目已有的守卫配置（有的项目自带配置，不该由我们动）。
const SCSS_GLOB = 'src/**/*.scss';
const GUARD_CONFIGS = ['stylelint.ui-guard.mjs', 'stylelint.ui-guard.cjs', 'stylelint.ui-guard.js'];
const PROJECT_CONFIGS = [
  'stylelint.config.mjs',
  'stylelint.config.cjs',
  'stylelint.config.js',
  '.stylelintrc.mjs',
  '.stylelintrc.cjs',
  '.stylelintrc.js',
  '.stylelintrc.json',
  '.stylelintrc.yaml',
  '.stylelintrc.yml',
];
const SKIP_DIRS = new Set(['node_modules', 'dist', '.git', 'unpackage']);
// 第三方目录：uni_modules 是 uni-app 市场插件源码，改不了也不该算项目债务
const SKIP_PATHS = ['src/uni_modules/'];
const UPDATE = process.argv.includes('--update-baseline') || process.argv.includes('--update');

const toPosix = (p) => p.split(path.sep).join('/');

/** stylelint 16+ 的 bin 是 bin/stylelint.mjs，13 是 bin/stylelint.js —— 以 package.json 的 bin 字段为准 */
function resolveStylelint() {
  const pkgFile = path.join(ROOT, 'node_modules', 'stylelint', 'package.json');
  if (!existsSync(pkgFile)) return null;
  try {
    const pkg = JSON.parse(readFileSync(pkgFile, 'utf8'));
    const bin = typeof pkg.bin === 'string' ? pkg.bin : pkg.bin && pkg.bin.stylelint;
    if (!bin) return null;
    const major = Number(String(pkg.version || '0').split('.')[0]) || 0;
    return { bin: path.join(ROOT, 'node_modules', 'stylelint', bin), major };
  } catch {
    return null;
  }
}

/** 守卫配置独立成文件，不改项目自己的 stylelint 配置；三种扩展名按 stylelint 版本选 */
function resolveGuardConfig() {
  for (const name of GUARD_CONFIGS) {
    const p = path.join(ROOT, name);
    if (existsSync(p)) return p;
  }
  return null;
}

/**
 * 项目已经自带 token 守卫时不再生成第二份配置，直接复用它。
 * 只认项目根的标准配置位置；命中即返回，交给 stylelint 自己解析。
 */
function resolveProjectConfig() {
  for (const name of PROJECT_CONFIGS) {
    const p = path.join(ROOT, name);
    if (existsSync(p)) return p;
  }
  return null;
}

/** 递归收集 src 下的指定扩展名文件 */
function walkExt(dir, exts, out = []) {
  if (!existsSync(dir)) return out;
  for (const name of readdirSync(dir)) {
    if (SKIP_DIRS.has(name)) continue;
    const full = path.join(dir, name);
    const st = statSync(full);
    if (st.isDirectory()) walkExt(full, exts, out);
    else if (exts.includes(path.extname(name).toLowerCase())) out.push(full);
  }
  return out;
}

/** 递归收集 src 下的 .vue，用于统计内联 style 与表格标签 */
function walkVue(dir, out = []) {
  return walkExt(dir, ['.vue'], out);
}

/** 统计模板里的内联 style（含 :style / v-bind:style）与直写表格标签 */
function collectMetrics() {
  const metrics = {
    inlineStyle: { files: 0, occurrences: 0 },
    tableTags: { files: 0, occurrences: 0 },
  };
  for (const file of walkVue(path.join(ROOT, 'src'))) {
    const code = readFileSync(file, 'utf8');
    const inline = (code.match(/(?:^|\s)(?::|v-bind:)?style\s*=\s*["']/g) || []).length;
    const tables = (code.match(/<(?:el-table|t-table|a-table)[\s>]/g) || []).length;
    if (inline > 0) {
      metrics.inlineStyle.files += 1;
      metrics.inlineStyle.occurrences += inline;
    }
    if (tables > 0) {
      metrics.tableTags.files += 1;
      metrics.tableTags.occurrences += tables;
    }
  }
  return metrics;
}

/** 从 stdout/stderr 里挑出 stylelint 的 JSON 结果（两代版本输出流不同，还可能混进警告文本） */
function pickResults(stdout, stderr) {
  for (const text of [stdout, stderr]) {
    if (!text) continue;
    const start = text.indexOf('[');
    const end = text.lastIndexOf(']');
    if (start === -1 || end <= start) continue;
    try {
      return JSON.parse(text.slice(start, end + 1));
    } catch {
      /* 换下一个流 */
    }
  }
  return null;
}

/** 跑一次 stylelint，返回解析后的 JSON 结果 */
function runStylelint(sl, cfg, glob, extraArgs) {
  // 走 CLI 而不是 Node API：package.json 为 type=module 时，Node API 里加载 CJS 配置会踩作用域问题
  // stylelint 16/18 把 formatter 结果写到 stderr，13 写到 stdout —— 两个流都收，谁有 JSON 用谁
  const run = spawnSync(process.execPath, [sl.bin, glob, '--formatter', 'json', '--config', cfg, ...extraArgs], {
    cwd: ROOT,
    encoding: 'utf8',
    maxBuffer: 64 * 1024 * 1024,
  });
  if (run.error) throw run.error;
  const results = pickResults(run.stdout || '', run.stderr || '');
  if (!results) {
    console.error(`stylelint 没有返回可解析的 JSON（退出码 ${run.status}，glob ${glob}）`);
    console.error((run.stderr || run.stdout || '').slice(0, 800));
    process.exit(2);
  }
  return results;
}

/** 跑 stylelint，产出「指纹 -> 次数」以及每个指纹的一个位置样本 */
function collectViolations() {
  const sl = resolveStylelint();
  if (!sl || !existsSync(sl.bin)) {
    console.error('找不到 stylelint：先在本项目执行 npm install（或 npm i -D stylelint）。');
    process.exit(2);
  }
  const guardCfg = resolveGuardConfig() || resolveProjectConfig();
  if (!guardCfg) {
    console.error(
      `找不到守卫配置：既没有 ${GUARD_CONFIGS.join(' / ')}，项目根也没有 stylelint.config.* / .stylelintrc.*。\n` +
        '先跑 ~/.aiglobal/ui-kit/init.ps1 生成守卫配置。'
    );
    process.exit(2);
  }

  const passes = [{ glob: GLOB, args: [] }];
  const scssFiles = walkExt(path.join(ROOT, 'src'), ['.scss']);
  if (scssFiles.length > 0) {
    if (sl.major >= 14) {
      // 14+ 不内置 scss 解析；缺了就必须报错，不能静默跳过——跳过等于给假 PASS
      if (!existsSync(path.join(ROOT, 'node_modules', 'postcss-scss'))) {
        console.error(
          `发现 ${scssFiles.length} 个 .scss，但没装 postcss-scss，无法解析。\n` +
            '先执行：npm i -D postcss-scss（pnpm/yarn 同理），再重跑 npm run ui:check。'
        );
        process.exit(2);
      }
      passes.push({ glob: SCSS_GLOB, args: ['--custom-syntax', 'postcss-scss'] });
    } else {
      // stylelint 13 自带 scss 解析，也没有 --custom-syntax 选项
      passes.push({ glob: SCSS_GLOB, args: [] });
    }
  }

  const counts = new Map();
  const sample = new Map();
  const lineCache = new Map();

  for (const pass of passes) {
    for (const result of runStylelint(sl, guardCfg, pass.glob, pass.args)) {
      if (!result.source) continue;
      const rel = toPosix(path.relative(ROOT, result.source));
      if (SKIP_PATHS.some((p) => rel.startsWith(p))) continue;
      for (const w of result.warnings || []) {
        let lines = lineCache.get(result.source);
        if (!lines) {
          lines = readFileSync(result.source, 'utf8').split(/\r?\n/);
          lineCache.set(result.source, lines);
        }
        const decl = (lines[w.line - 1] || '').trim();
        const fp = `${rel}|${w.rule}|${decl}`;
        counts.set(fp, (counts.get(fp) || 0) + 1);
        if (!sample.has(fp)) sample.set(fp, { file: rel, line: w.line, rule: w.rule, decl });
      }
    }
  }
  return { counts, sample };
}

function loadBaseline() {
  if (!existsSync(BASELINE_FILE)) return null;
  try {
    return JSON.parse(readFileSync(BASELINE_FILE, 'utf8'));
  } catch (e) {
    console.error(`基线文件解析失败：${BASELINE_FILE}\n${e.message}`);
    process.exit(2);
  }
}

function writeBaseline(counts, metrics) {
  const obj = {
    note: '样式存量基线（7.7）。基线内放行，新增即失败；清一页下调一次，不要用它洗新违规。',
    fingerprint: '文件|规则|该行声明文本',
    generatedAt: new Date().toISOString(),
    total: [...counts.values()].reduce((a, b) => a + b, 0),
    metrics,
    counts: Object.fromEntries([...counts.entries()].sort(([a], [b]) => (a < b ? -1 : 1))),
  };
  writeFileSync(BASELINE_FILE, JSON.stringify(obj, null, 2) + '\n', 'utf8');
  return obj;
}

const fmtMetric = (cur, base) =>
  `${cur.files} 文件 ${cur.occurrences} 处` + (base ? `（基线 ${base.files}/${base.occurrences}）` : '（基线未记录）');

function main() {
  const { counts, sample } = collectViolations();
  const metrics = collectMetrics();
  const currentTotal = [...counts.values()].reduce((a, b) => a + b, 0);
  const baseline = loadBaseline();

  if (!baseline || UPDATE) {
    const obj = writeBaseline(counts, metrics);
    console.log(`已写入基线：${path.basename(BASELINE_FILE)}`);
    console.log(`  样式违规 ${obj.total} 处（${new Set([...counts.keys()].map((k) => k.split('|')[0])).size} 个文件）`);
    console.log(`  内联 style=：${fmtMetric(metrics.inlineStyle)}`);
    console.log(`  表格标签直写：${fmtMetric(metrics.tableTags)}`);
    if (UPDATE && baseline) {
      console.log('  提醒：基线只应在清掉一页后下调；把新违规写进基线等于放弃守卫。');
    }
    return;
  }

  const baseCounts = baseline.counts || {};
  const newOnes = [];
  for (const [fp, cur] of counts) {
    const base = baseCounts[fp] || 0;
    if (cur > base) newOnes.push({ ...sample.get(fp), extra: cur - base });
  }
  const removed = Object.entries(baseCounts).reduce((n, [fp, base]) => {
    const cur = counts.get(fp) || 0;
    return n + Math.max(0, base - cur);
  }, 0);

  const metricFails = [];
  for (const key of ['inlineStyle', 'tableTags']) {
    const cur = metrics[key];
    const base = (baseline.metrics || {})[key];
    if (!base) continue;
    if (cur.occurrences > base.occurrences) {
      metricFails.push(`${key} 增加了 ${cur.occurrences - base.occurrences} 处`);
    }
  }

  console.log(`样式守卫：基线 ${baseline.total} 处 / 当前 ${currentTotal} 处`);
  console.log(`  新增 ${newOnes.length} 处，可下调 ${removed} 处`);
  console.log(`  内联 style=：${fmtMetric(metrics.inlineStyle, (baseline.metrics || {}).inlineStyle)}`);
  console.log(`  表格标签直写：${fmtMetric(metrics.tableTags, (baseline.metrics || {}).tableTags)}`);

  if (newOnes.length === 0 && metricFails.length === 0) {
    console.log('  PASS');
    return;
  }

  if (newOnes.length) {
    console.log(`\n新增违规 ${newOnes.length} 处（必须修掉）：`);
    for (const v of newOnes.slice(0, 50)) {
      console.log(`  ${v.file}:${v.line}  ${v.decl}  [${v.rule}]${v.extra > 1 ? ` ×${v.extra}` : ''}`);
    }
    if (newOnes.length > 50) console.log(`  …还有 ${newOnes.length - 50} 处`);
  }
  for (const msg of metricFails) console.log(`\n指标上升：${msg}（只降不升）`);

  process.exit(1);
}

main();
