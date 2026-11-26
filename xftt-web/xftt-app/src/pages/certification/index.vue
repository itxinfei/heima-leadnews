<template>
  <page-wrap title="实名认证" show-back>
    <view v-if="status === 2" class="notice success">
      <text class="title">已完成实名认证</text>
      <text class="desc">你的账号已通过实名认证，可享受完整功能。</text>
    </view>

    <view v-else-if="status === 1" class="notice warning">
      <text class="title">认证审核中</text>
      <text class="desc">已提交申请，请耐心等待平台审核（通常 1 个工作日内）。</text>
    </view>

    <view v-else class="form">
      <view v-if="status === 3" class="notice danger">
        <text class="title">上次认证已被驳回</text>
        <text class="desc">请核对真实姓名与身份证号后重新提交。</text>
      </view>

      <view class="field">
        <text class="label">真实姓名</text>
        <input v-model="realName" class="input" placeholder="请输入与证件一致的真实姓名" maxlength="20" />
      </view>

      <view class="field">
        <text class="label">身份证号</text>
        <input v-model="idCard" class="input" placeholder="请输入 18 位身份证号" maxlength="18" />
      </view>

      <button class="submit" :disabled="submitting || !canSubmit" @click="submit">提交认证</button>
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
.form { padding: 16px; }
.field { display: flex; align-items: center; background: #fff; border-radius: 8px; padding: 14px; margin-bottom: 12px; }
.label { width: 76px; font-size: 14px; color: #333; }
.input { flex: 1; font-size: 14px; }
.submit { margin-top: 20px; background: #ED4040; color: #fff; border-radius: 22px; font-size: 15px; }
.submit[disabled] { opacity: 0.5; }
.tip { display: block; color: #999; font-size: 12px; margin-top: 12px; text-align: center; }
.error { display: block; color: #e4393c; font-size: 12px; margin-top: 12px; text-align: center; }
.notice { margin: 16px; border-radius: 8px; padding: 16px; }
.notice .title { display: block; font-size: 15px; font-weight: 600; }
.notice .desc { display: block; font-size: 12px; margin-top: 6px; line-height: 1.6; }
.notice.success { background: #f0f9eb; }
.notice.success .title { color: #67c23a; }
.notice.success .desc { color: #85ce61; }
.notice.warning { background: #fdf6ec; }
.notice.warning .title { color: #e6a23c; }
.notice.warning .desc { color: #c8913d; }
.notice.danger { background: #fef0f0; margin: 0 0 12px; }
.notice.danger .title { color: #f56c6c; }
.notice.danger .desc { color: #c45656; }
</style>
