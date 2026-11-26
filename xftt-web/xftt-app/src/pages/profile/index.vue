<template>
  <page-wrap title="编辑资料">
    <view class="form">
      <view class="field">
        <text class="label">昵称</text>
        <input v-model="name" class="input" placeholder="请输入昵称" placeholder-class="placeholder" maxlength="20" />
      </view>

      <view class="field">
        <text class="label">头像URL</text>
        <input v-model="image" class="input" placeholder="选填，粘贴图片地址" placeholder-class="placeholder" />
      </view>

      <view class="field">
        <text class="label">性别</text>
        <view class="sex">
          <text
            v-for="opt in sexOptions"
            :key="opt.value"
            class="option"
            :class="{ 'option--active': sex === opt.value }"
            hover-class="cell--hover"
            @click="sex = opt.value"
          >{{ opt.label }}</text>
        </view>
      </view>

      <button class="btn" :disabled="saving || !name" @click="save">保存</button>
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

const sexOptions = [
  { label: '男', value: 1 },
  { label: '女', value: 2 },
  { label: '保密', value: 0 },
]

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
.sex {
  display: flex;
  gap: var(--space-3);
}
.option {
  height: 56rpx;
  padding-left: var(--space-4);
  padding-right: var(--space-4);
  border-width: 2rpx;
  border-style: solid;
  border-color: var(--line);
  border-radius: var(--radius-pill);
  font-size: var(--font-caption);
  line-height: 52rpx;
  text-align: center;
  color: var(--text-secondary);
}
.option--active {
  border-color: var(--brand);
  background: var(--surface-brand);
  color: var(--brand);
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
.error {
  display: block;
  margin-top: var(--space-4);
  text-align: center;
  font-size: var(--font-caption);
  color: var(--danger);
}
</style>
