<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../../api/user'
import { useUserStore } from '../../store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const isLoading = ref(false)
const form = reactive({ name: '', password: '' })

async function handleSubmit(): Promise<void> {
  if (!form.name || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  isLoading.value = true
  try {
    const result = await login({ name: form.name, password: form.password })
    userStore.applyLogin(result.token, result.user?.name || form.name)
    // 守卫携带的 redirect 优先回跳，避免开放重定向只取站内路径
    const redirect = typeof route.query.redirect === 'string' && route.query.redirect.startsWith('/') ? route.query.redirect : '/'
    router.push(redirect)
  } finally {
    isLoading.value = false
  }
}
</script>

<template>
  <div class="login">
    <el-card class="login-card">
      <div class="login-logo">心飞头条</div>
      <h2 class="login-title">自媒体管理端登录</h2>
      <el-form label-width="0">
        <el-form-item>
          <el-input v-model="form.name" placeholder="用户名" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" show-password @keyup.enter="handleSubmit" />
        </el-form-item>
        <el-button type="primary" class="login-btn" :loading="isLoading" @click="handleSubmit">登录</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.login {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--surface-sunken);
}
.login-card {
  width: var(--login-card-w);
}
.login-logo {
  text-align: center;
  font-size: var(--font-display);
  font-weight: bold;
  color: var(--text-inverse);
  background-color: var(--brand);
  border-radius: var(--radius-md);
  padding: var(--space-2) 0;
  letter-spacing: var(--letter-spacing-display);
}
.login-title {
  text-align: center;
  margin: var(--space-5) 0;
}
.login-btn {
  width: 100%;
}
</style>
