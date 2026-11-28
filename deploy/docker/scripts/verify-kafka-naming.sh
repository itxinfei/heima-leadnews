#!/usr/bin/env bash
# Kafka 命名口径回归校验（口径定义见 docs/中间件部署方案.md §11.25）
#
# 用法:
#   VM_PASS=<虚拟机ssh密码> bash deploy/docker/scripts/verify-kafka-naming.sh [环境后缀] [VM地址] [SSH用户]
# 例:
#   VM_PASS=123456 bash deploy/docker/scripts/verify-kafka-naming.sh test 192.168.20.88 itxinfei
#
# 校验四项:
#   1) maven 渲染产物 xftt-common/target/classes/kafka.properties 的 group/topic 格式
#   2) nacos 9 个服务配置集不得再声明 kafka.group（否则会覆盖 classpath 渲染结果）
#   3) VM 上不得存在旧前缀 kafka.topic.*，且 5 个统一命名的业务 topic 必须存在
#   4) VM 消费组不得含未解析占位符 ${，且 article 的两个组必须存在
#
# 退出码: 0 全部通过；1 有 FAIL。

set -u

ENV_SUFFIX="${1:-test}"
VM_HOST="${2:-192.168.20.88}"
VM_USER="${3:-itxinfei}"

# 脚本位于 <仓库>/deploy/docker/scripts/，回退三层到仓库根
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
RENDERED="$ROOT_DIR/xftt-common/target/classes/kafka.properties"
NACOS_HOST="192.168.20.88:8848"
NACOS_NAMESPACE="xftt"
NACOS_SERVICES="login article behavior user media admin crawler images migration"

PASS=0
FAIL=0

ok() { echo "  [PASS] $1"; PASS=$((PASS + 1)); }
bad() { echo "  [FAIL] $1"; FAIL=$((FAIL + 1)); }

check() { if [ "$1" -eq 0 ]; then ok "$2"; else bad "$2"; fi; }

if ! command -v sshpass >/dev/null 2>&1; then
  echo "缺少 sshpass（Git Bash/scoop 自带）；请改用等效 SSH 免密方式" >&2
  exit 1
fi
if [ -z "${VM_PASS:-}" ]; then
  echo "请先导出 VM_PASS 环境变量（脚本不保存密码）" >&2
  exit 1
fi

echo "== 1. maven 渲染产物 (${RENDERED#$ROOT_DIR/}) =="
if [ ! -f "$RENDERED" ]; then
  bad "未找到渲染产物，请先执行 mvn package（或先构建 xftt-common）"
else
  grep -q "^kafka\.group=xftt\.${ENV_SUFFIX}\.\${spring\.application\.name}$" "$RENDERED"
  check $? "kafka.group = xftt.${ENV_SUFFIX}.\${spring.application.name}（profile=${ENV_SUFFIX}）"
  for key in submit-article-auth article-audit-success article-incr-handle hot-article article-update-bus; do
    # 值必须落在统一前缀下：xftt.topic.<业务>.<env>
    grep -Eq "^kafka\.topic\.${key}=xftt\.topic\..*\.${ENV_SUFFIX}$" "$RENDERED"
    check $? "kafka.topic.${key} 为 xftt.topic.*.${ENV_SUFFIX}"
  done
  if grep -q "^kafka\.topic\.admin-test=" "$RENDERED"; then
    bad "仍存在自引用死行 kafka.topic.admin-test"
  else
    ok "无自引用死行 kafka.topic.admin-test"
  fi
fi

echo "== 2. nacos 配置集 =="
TOKEN="$(curl -s -m 10 -X POST "http://${NACOS_HOST}/nacos/v1/auth/login" \
  --data-urlencode "username=${NACOS_AUTH_USER:-xftt}" \
  --data-urlencode "password=${NACOS_AUTH_PASSWORD:-123456}" \
  | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p')"
if [ -z "$TOKEN" ]; then
  bad "nacos 登录失败（${NACOS_HOST}）"
else
  for svc in $NACOS_SERVICES; do
    CONTENT="$(curl -s -m 10 "http://${NACOS_HOST}/nacos/v3/admin/cs/config?dataId=xftt-${svc}.properties&groupName=DEFAULT_GROUP&namespaceId=${NACOS_NAMESPACE}&content=&accessToken=${TOKEN}")"
    if echo "$CONTENT" | grep -q '"code":10000'; then
      bad "xftt-${svc}.properties 读取失败：$(echo "$CONTENT" | head -c 120)"
      continue
    fi
    if echo "$CONTENT" | grep -q "kafka\.group="; then
      bad "xftt-${svc}.properties 仍声明 kafka.group（会覆盖 classpath 渲染值）"
    else
      ok "xftt-${svc}.properties 未声明 kafka.group"
    fi
  done
fi

echo "== 3/4. VM broker 侧（${VM_HOST}）=="
# 远端命令封装：整串单参数传递，避开 Git Bash/MSYS 对远端 /opt/... 路径的本地转换
# （多参数形式会被转成 D:/Program Files/Git/opt/...，docker exec 直接报 OCI 错误）
vm_exec() {
  SSHPASS="$VM_PASS" MSYS_NO_PATHCONV=1 sshpass -e ssh \
    -o StrictHostKeyChecking=no -o ConnectTimeout=10 \
    "${VM_USER}@${VM_HOST}" "$1" 2>/dev/null
}

TOPICS="$(vm_exec "docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list")"
if [ -z "$TOPICS" ]; then
  bad "无法连接 VM 或读取 topic 列表"
else
  if echo "$TOPICS" | grep -q "^kafka\.topic\."; then
    bad "存在旧前缀 topic：$(echo "$TOPICS" | grep '^kafka\.topic\.' | tr '\n' ' ')"
  else
    ok "无旧前缀 kafka.topic.*"
  fi
  for name in \
    "xftt.topic.submit.article.auth.sigle.${ENV_SUFFIX}" \
    "xftt.topic.article.audit.success.sigle.${ENV_SUFFIX}" \
    "xftt.topic.article.incr.handle.sigle.${ENV_SUFFIX}" \
    "xftt.topic.hot.article.sigle.${ENV_SUFFIX}" \
    "xftt.topic.app.article.update.bus.${ENV_SUFFIX}"; do
    if echo "$TOPICS" | grep -qx "$name"; then
      ok "topic 存在: $name"
    else
      bad "topic 缺失: $name"
    fi
  done
fi

# 注意：不能用 GROUPS 做变量名——它是 bash 内建数组（当前用户组 ID），同名赋值会被污染成数字
GROUP_LIST="$(vm_exec "docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --list")"
# 防御：ssh/容器异常时可能回一行 PID 或空串，不当作“组不存在”处理
if [ -z "$GROUP_LIST" ] || echo "$GROUP_LIST" | grep -Eq '^[0-9]+$'; then
  bad "无法读取消费组列表（原始输出: [$GROUP_LIST]）"
else
  if echo "$GROUP_LIST" | grep -q '\${'; then
    bad "存在含未解析占位符的消费组：$(echo "$GROUP_LIST" | grep '\${' | tr '\n' ' ')"
  else
    ok "消费组无 \${...} 字面量"
  fi
  for g in "xftt.${ENV_SUFFIX}.xftt-article" "xftt.${ENV_SUFFIX}.xftt-article_stream_aid"; do
    if echo "$GROUP_LIST" | grep -qx "$g"; then
      ok "消费组存在: $g"
    else
      bad "消费组缺失: $g（article 需运行中）"
    fi
  done
fi

echo
echo "结果: PASS=${PASS} FAIL=${FAIL}"
[ "$FAIL" -eq 0 ] || exit 1
