<template>
  <page-wrap title="我的" :show-back="false">
    <view class="header" @click="goProfile">
      <view class="avatar">
        <image v-if="user?.image" :src="user.image" />
        <text v-else>{{ avatarText }}</text>
      </view>
      <view class="info">
        <view class="nick">{{ user?.name || '未登录' }}</view>
        <text class="phone">{{ user?.phone || '' }}</text>
        <text v-if="certText" class="badge" :class="certClass">{{ certText }}</text>
      </view>
      <text class="edit">编辑资料 ›</text>
    </view>

    <view class="stats">
      <view class="stat" @click="openList('follows')">
        <text class="num">{{ stats.follows }}</text>
        <text class="label">关注</text>
      </view>
      <view class="stat" @click="openList('fans')">
        <text class="num">{{ stats.fans }}</text>
        <text class="label">粉丝</text>
      </view>
      <view class="stat" @click="openList('collections')">
        <text class="num">{{ stats.collections }}</text>
        <text class="label">收藏</text>
      </view>
    </view>

    <view class="menu">
      <view class="item" @click="goCertification"><text>实名认证</text><text class="arrow">›</text></view>
      <view class="item" @click="goSearch"><text>搜索历史</text><text class="arrow">›</text></view>
      <view class="item" @click="clearHistory"><text>清除缓存</text><text class="arrow">›</text></view>
      <view class="item" @click="logout"><text>退出登录</text><text class="arrow">›</text></view>
    </view>
  </page-wrap>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '../../store/user'
import { getUserCenter } from '../../api/user'
import type { UserCenter } from '../../types/api'

const userStore = useUserStore()

interface Profile {
  id?: string
  name?: string
  image?: string | null
  phone?: string
  sex?: number
  isCertification?: number
}

const user = ref<Profile | null>(null)
const stats = ref({ follows: 0, fans: 0, collections: 0 })

const avatarText = computed(() => (user.value?.name ? user.value.name.slice(0, 1) : '用'))

/** 认证状态文案：2 已认证 / 1 审核中 / 3 未通过 */
const certText = computed(() => {
  switch (user.value?.isCertification) {
    case 1:
      return '审核中'
    case 2:
      return '已认证'
    case 3:
      return '未通过'
    default:
      return ''
  }
})
const certClass = computed(() => {
  if (user.value?.isCertification === 3) return 'badge-danger'
  return ''
})

async function load(): Promise<void> {
  if (!userStore.isAuthenticated) return
  try {
    const center: UserCenter = await getUserCenter()
    user.value = center.user || null
    stats.value = {
      follows: center.follows ?? 0,
      fans: center.fans ?? 0,
      collections: center.collections ?? 0,
    }
    // 同步本地用户信息，保证头部昵称/头像实时
    if (center.user) {
      userStore.updateProfile(center.user.name, center.user.image || '')
    }
  } catch {
    user.value = null
  }
}

function goProfile(): void {
  if (!userStore.isAuthenticated) {
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  uni.navigateTo({ url: '/pages/profile/index' })
}

function goCertification(): void {
  if (!userStore.isAuthenticated) {
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  uni.navigateTo({ url: '/pages/certification/index' })
}

function openList(type: 'follows' | 'fans' | 'collections'): void {
  uni.navigateTo({ url: `/pages/user-list/index?type=${type}` })
}

function goSearch(): void {
  uni.navigateTo({ url: '/pages/search/index' })
}

function clearHistory(): void {
  // 键名必须与写入方一致：搜索页 HISTORY_KEY、已读标记 STORAGE_KEY
  uni.removeStorageSync('xftt-search-history')
  uni.removeStorageSync('read-articles')
  uni.showToast({ title: '已清除', icon: 'none' })
}

function logout(): void {
  userStore.logout()
  uni.reLaunch({ url: '/pages/login/index' })
}

// 页面每次显示时刷新（从资料编辑返回后立即生效）
onShow(() => {
  if (!userStore.isAuthenticated) {
    user.value = null
    return
  }
  load()
})
</script>

<style scoped>
.header { display: flex; align-items: center; background: #ED4040; padding: 28px 16px 22px; }
.avatar { width: 56px; height: 56px; border-radius: 28px; overflow: hidden; background: rgba(255, 255, 255, 0.3); display: flex; align-items: center; justify-content: center; margin-right: 14px; }
.avatar image { width: 100%; height: 100%; }
.avatar text { color: #fff; font-size: 16px; }
.info { flex: 1; display: flex; flex-direction: column; }
.nick { color: #fff; font-size: 18px; font-weight: 600; }
.phone { color: rgba(255, 255, 255, 0.85); font-size: 12px; margin-top: 4px; }
.badge { color: #fff; font-size: 10px; border: 1px solid rgba(255, 255, 255, 0.7); border-radius: 8px; padding: 1px 6px; margin-top: 6px; align-self: flex-start; }
.badge-danger { color: #fff; border-color: #f56c6c; background: #f56c6c; }
.edit { color: #fff; font-size: 12px; }

.stats { display: flex; background: #fff; margin: 12px; border-radius: 8px; padding: 14px 0; }
.stat { flex: 1; text-align: center; }
.num { display: block; font-size: 18px; font-weight: 600; color: #222; }
.label { display: block; font-size: 12px; color: #999; margin-top: 4px; }

.menu { background: #fff; margin: 0 12px; border-radius: 8px; }
.item { display: flex; justify-content: space-between; padding: 14px; font-size: 14px; color: #222; border-bottom: 1px solid #f5f5f5; }
.arrow { color: #bbb; }
</style>
