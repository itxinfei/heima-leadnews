<template>
  <page-wrap title="实名认证">
    <view v-if="status === 2" class="notice notice--success">
      <text class="notice-title">已完成实名认证</text>
      <text class="notice-desc">你的账号已通过实名认证，可享受完整功能。</text>
    </view>

    <view v-else-if="status === 1" class="notice notice--warning">
      <text class="notice-title">认证审核中</text>
      <text class="notice-desc">已提交申请，请耐心等待平台审核（通常 1 个工作日内）。</text>
    </view>

    <view v-else class="form">
      <view v-if="status === 3" class="notice notice--danger">
        <text class="notice-title">上次认证已被驳回</text>
        <text class="notice-desc">请核对真实姓名与身份证号后重新提交。</text>
      </view>

      <view class="field">
        <text class="label">真实姓名</text>
        <input v-model="realName" class="input" placeholder="请输入与证件一致的真实姓名" placeholder-class="placeholder" maxlength="20" />
      </view>

      <view class="field">
        <text class="label">身份证号</text>
        <input v-model="idCard" class="input" placeholder="请输入 18 位身份证号" placeholder-class="placeholder" maxlength="18" />
      </view>

      <button class="btn" :disabled="submitting || !canSubmit" @click="submit">提交认证</button>
      <text class="tip">信息仅用于实名认证，平台严格保密。</text>
      <text v-if="errorMsg" class="error">{{ errorMsg }}</text>
    </view>
  </page-wrap>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getUserCenter, submitCertification } from '../../api/user'
import { useUserStore } from '../../store/user'
import type { UserCenter } from '../../types/api'

const userStore = useUserStore()
const status = ref<number | null>(null)
const realName = ref('')
const idCard = ref('')
const submitting = ref(false)
const errorMsg = ref('')

const ID_CARD_PATTERN = /^\d{17}[\dXx]$/

const canSubmit = computed(() => !!realName.value.trim() && ID_CARD_PATTERN.test(idCard.value.trim()) && !submitting.value)

async function load(): Promise<void> {
  if (!userStore.isAuthenticated) return
  try {
    const center: UserCenter = await getUserCenter()
    status.value = center.user?.isCertification ?? null
    if (center.user?.name) {
      realName.value = center.user.name
    }
  } catch {
    // 拉取失败时保持可编辑状态
  }
}

function onReject(message: string): void {
  errorMsg.value = message
  uni.showToast({ title: message, icon: 'none' })
}

async function submit(): Promise<void> {
  if (!canSubmit.value) {
    onReject('请填写正确的真实姓名与身份证号')
    return
  }
  submitting.value = true
  errorMsg.value = ''
  try {
    await submitCertification({ name: realName.value.trim(), idCard: idCard.value.trim() })
    uni.showToast({ title: '已提交，等待审核', icon: 'none' })
    await load()
  } catch (e) {
    const message = e instanceof Error ? e.message : '提交失败，请稍后重试'
    onReject(message)
    // 状态可能已变化（审核中/已通过），刷新一次
    await load()
  } finally {
    submitting.value = false
  }
}

onShow(load)
</script>

<style scoped>
.form {
  padding: var(--space-6);
}
.field {
  display: flex;
  align-items: center;
  min-height: 96rpx;
  margin-bottom: var(--space-3);
  padding: var(--space-2) var(--space-4);
  border-radius: var(--radius-md);
  background: var(--surface-card);
}
.label {
  width: 120rpx;
  font-size: var(--font-body);
  color: var(--text-body);
}
.input {
  flex: 1;
  font-size: var(--font-body);
  color: var(--text-title);
}
.placeholder {
  color: var(--text-placeholder);
}
.btn {
  margin-top: var(--space-6);
  height: 88rpx;
  line-height: 88rpx;
  border: none;
  border-radius: var(--radius-pill);
  background: var(--brand);
  font-size: var(--font-body);
  font-weight: 500;
  text-align: center;
  color: var(--text-inverse);
}
/* uni-app 会给 uni-button[disabled] 注入灰底默认样式，这里用 token 覆盖回主色禁用态 */
.btn[disabled] {
  background: var(--brand);
  color: var(--text-inverse);
  opacity: 0.4;
}
.tip,
.error {
  display: block;
  margin-top: var(--space-4);
  text-align: center;
  font-size: var(--font-caption);
}
.tip {
  color: var(--text-secondary);
}
.error {
  color: var(--danger);
}

/* 状态提示 */
.notice {
  margin: var(--space-6);
  padding: var(--space-4);
  border-radius: var(--radius-md);
}
.form .notice {
  margin: 0 0 var(--space-3);
}
.notice-title {
  display: block;
  font-size: var(--font-body);
  font-weight: 600;
}
.notice-desc {
  display: block;
  margin-top: var(--space-2);
  font-size: var(--font-caption);
  line-height: 1.6;
  color: var(--text-body);
}
.notice--success {
  background: var(--success-bg);
}
.notice--success .notice-title {
  color: var(--success);
}
.notice--warning {
  background: var(--warning-bg);
}
.notice--warning .notice-title {
  color: var(--warning);
}
.notice--danger {
  background: var(--danger-bg);
}
.notice--danger .notice-title {
  color: var(--danger);
}
</style>
