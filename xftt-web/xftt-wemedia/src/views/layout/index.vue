<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../../store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

function handleLogout(): void {
  userStore.logout()
  router.push('/login')
}
</script>

<template>
  <el-container class="layout">
    <el-aside width="200px" class="layout-aside">
      <div class="layout-logo">心飞头条<i class="layout-logo-badge">自媒体</i></div>
      <el-menu :default-active="route.path" router>
        <el-menu-item index="/news">内容管理</el-menu-item>
        <el-menu-item index="/statistics">数据统计</el-menu-item>
        <el-menu-item index="/fans">粉丝管理</el-menu-item>
        <el-menu-item index="/channel">频道管理</el-menu-item>
        <el-menu-item index="/publish">发布文章</el-menu-item>
        <el-menu-item index="/material">素材管理</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="layout-header">
        <span>{{ userStore.name || '自媒体用户' }}</span>
        <el-button link type="danger" @click="handleLogout">退出登录</el-button>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout {
  height: 100vh;
}
.layout-aside {
  border-right: var(--border-width) solid var(--line);
  background-color: var(--surface-card);
}
.layout-logo {
  height: var(--header-h);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-2);
  font-weight: bold;
  color: var(--brand);
}
.layout-logo-badge {
  font-style: normal;
  font-size: var(--font-caption);
  font-weight: normal;
  color: var(--text-inverse);
  background-color: var(--brand);
  border-radius: var(--radius-sm);
  padding: var(--border-width) var(--space-1);
}
.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: var(--border-width) solid var(--line);
}
</style>
