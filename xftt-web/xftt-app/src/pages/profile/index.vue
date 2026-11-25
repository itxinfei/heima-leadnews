<template>
  <page-wrap title="编辑资料" show-back>
    <view class="form">
      <view class="field">
        <text class="label">昵称</text>
        <input v-model="name" class="input" placeholder="请输入昵称" maxlength="20" />
      </view>

      <view class="field">
        <text class="label">头像URL</text>
        <input v-model="image" class="input" placeholder="选填，粘贴图片地址" />
      </view>

      <view class="field">
        <text class="label">性别</text>
        <view class="sex">
          <text class="option" :class="{ active: sex === 1 }" @click="sex = 1">男</text>
          <text class="option" :class="{ active: sex === 2 }" @click="sex = 2">女</text>
          <text class="option" :class="{ active: sex === 0 }" @click="sex = 0">保密</text>
        </view>
      </view>

      <button class="save" :disabled="saving || !name" @click="save">保存</button>
      <text v-if="errorMsg" class="error">{{ errorMsg }}</text>
    </view>
  </page-wrap>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getUserCenter, updateProfile } from '../../api/user'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const name = ref('')
const image = ref('')
const sex = ref(0)
const saving = ref(false)
const errorMsg = ref('')

const canSave = computed(() => !!name.value.trim() && !saving.value)

async function load(): Promise<void> {
  if (!userStore.isAuthenticated) return
  try {
    const center = await getUserCenter()
    if (center.user) {
      name.value = center.user.name || ''
      image.value = center.user.image || ''
      sex.value = center.user.sex ?? 0
    }
  } catch {
    // 拉取失败时保留可编辑状态，不阻塞保存
  }
}

async function save(): Promise<void> {
  if (!canSave.value) return
  saving.value = true
  errorMsg.value = ''
  try {
    await updateProfile({ name: name.value.trim(), image: image.value.trim(), sex: sex.value })
    userStore.updateProfile(name.value.trim(), image.value.trim() || undefined)
    uni.showToast({ title: '已保存', icon: 'none' })
    setTimeout(() => uni.navigateBack(), 400)
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '保存失败'
  } finally {
    saving.value = false
  }
}

onShow(load)
</script>

<style scoped>
.form { padding: 16px; }
.field { display: flex; align-items: center; background: #fff; border-radius: 8px; padding: 14px; margin-bottom: 12px; }
.label { width: 72px; font-size: 14px; color: #333; }
.input { flex: 1; font-size: 14px; }
.sex { display: flex; }
.option { padding: 4px 14px; border: 1px solid #ddd; border-radius: 16px; font-size: 13px; color: #666; margin-right: 10px; }
.option.active { color: #ff6b35; border-color: #ff6b35; }
.save { margin-top: 20px; background: #ED4040; color: #fff; border-radius: 22px; font-size: 15px; }
.save[disabled] { opacity: 0.5; }
.error { display: block; color: #e4393c; font-size: 12px; margin-top: 12px; text-align: center; }
</style>
