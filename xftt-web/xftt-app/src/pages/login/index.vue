<script setup lang="ts">
import { reactive, ref } from 'vue'
import { login } from '../../api/user'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const isLoading = ref(false)
const form = reactive({
  mobile: '',
  password: '',
})

async function handleSubmit(): Promise<void> {
  if (!form.mobile || !form.password) {
    uni.showToast({ title: '请输入手机号和密码', icon: 'none' })
    return
  }
  isLoading.value = true
  try {
    const result = await login({ phone: form.mobile, password: form.password })
    userStore.applyLogin(result.token, result.user?.id, result.user?.name)
    uni.switchTab({ url: '/pages/index/index' })
  } catch {
    // 失败提示由 request 统一弹出，这里只兜底防止未处理拒绝
  } finally {
    isLoading.value = false
  }
}
</script>

<template>
  <page-wrap title="登录">
    <view class="login">
      <!-- 品牌区 -->
      <view class="brand">
        <view class="logo">心飞头条</view>
        <text class="slogan">信息创造价值</text>
      </view>
      <view class="form">
        <view class="field">
          <input
            v-model="form.mobile"
            class="field-input"
            type="number"
            placeholder="请输入手机号"
            placeholder-class="placeholder"
          />
        </view>
        <view class="field">
          <input
            v-model="form.password"
            class="field-input"
            password
            placeholder="请输入密码"
            placeholder-class="placeholder"
          />
        </view>
        <button class="btn" :disabled="isLoading" @tap="handleSubmit">
          {{ isLoading ? '登录中...' : '登录' }}
        </button>
        <text class="tip">登录即代表同意《用户协议》和《隐私政策》</text>
      </view>
    </view>
  </page-wrap>
</template>

<style lang="scss" scoped>
.login {
  min-height: 100vh;
  background-color: var(--surface-card);
}

/* 品牌区 */
.brand {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: var(--space-10);
  padding-bottom: var(--space-10);
}
.logo {
  padding: var(--space-4) var(--space-8);
  border-radius: var(--radius-md);
  background-color: var(--brand);
  font-size: var(--font-display);
  font-weight: 600;
  letter-spacing: 6rpx;
  color: var(--surface-card);
}
.slogan {
  margin-top: var(--space-8);
  font-size: var(--font-caption);
  letter-spacing: 4rpx;
  color: var(--text-secondary);
}

/* 表单 */
.form {
  width: 100%;
  margin: 0 auto;
  padding-left: var(--space-10);
  padding-right: var(--space-10);
}
.field {
  display: flex;
  align-items: center;
  height: 100rpx;
  margin-bottom: var(--space-8);
  border-bottom-width: 2rpx;
  border-bottom-style: solid;
  border-bottom-color: var(--line);
}
.field-input {
  flex: 1;
  font-size: var(--font-body);
  color: var(--text-title);
}
.placeholder {
  color: var(--text-secondary);
}
.btn {
  margin-top: var(--space-6);
  height: 96rpx;
  line-height: 96rpx;
  border: none;
  border-radius: var(--radius-pill);
  background-color: var(--brand);
  font-size: var(--font-title);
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
.tip {
  display: block;
  margin-top: var(--space-8);
  text-align: center;
  font-size: var(--font-caption);
  color: var(--text-secondary);
}
</style>
