<template>
  <page-wrap title="我的" :show-back="false">
    <view class="header" hover-class="header--hover" @click="goProfile">
      <view class="avatar">
        <image v-if="user?.image" :src="user.image" />
        <text v-else>{{ avatarText }}</text>
      </view>
      <view class="info">
        <view class="nick">{{ user?.name || '未登录' }}</view>
        <text class="phone">{{ user?.phone || '' }}</text>
        <text v-if="certText" class="badge" :class="certClass">{{ certText }}</text>
      </view>
      <view class="edit">
        <text class="edit-text">编辑资料</text>
        <app-icon class="edit-arrow" name="chevron" />
      </view>
    </view>

    <view class="stats">
      <view class="stat" hover-class="cell--hover" @click="openList('follows')">
        <text class="num">{{ stats.follows }}</text>
        <text class="label">关注</text>
      </view>
      <view class="stat" hover-class="cell--hover" @click="openList('fans')">
        <text class="num">{{ stats.fans }}</text>
        <text class="label">粉丝</text>
      </view>
      <view class="stat" hover-class="cell--hover" @click="openList('collections')">
        <text class="num">{{ stats.collections }}</text>
        <text class="label">收藏</text>
      </view>
    </view>

    <view class="menu">
      <view class="item" hover-class="cell--hover" @click="goMessage">
        <text class="item-text">消息通知</text>
        <view class="item-right">
          <text v-if="unread > 0" class="item-badge">{{ unread > 99 ? '99+' : unread }}</text>
          <app-icon class="item-arrow" name="chevron" />
        </view>
      </view>
      <view class="item" hover-class="cell--hover" @click="goCertification">
        <text class="item-text">实名认证</text>
        <app-icon class="item-arrow" name="chevron" />
      </view>
      <view class="item" hover-class="cell--hover" @click="goSearch">
        <text class="item-text">搜索历史</text>
        <app-icon class="item-arrow" name="chevron" />
      </view>
      <view class="item" hover-class="cell--hover" @click="clearHistory">
        <text class="item-text">清除缓存</text>
        <app-icon class="item-arrow" name="chevron" />
      </view>
      <view class="item item--last" hover-class="cell--hover" @click="logout">
        <text class="item-text">退出登录</text>
        <app-icon class="item-arrow" name="chevron" />
      </view>
    </view>
  </page-wrap>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { onShow, onLoad, onUnload } from '@dcloudio/uni-app'
import { useUserStore } from '../../store/user'
import { getUserCenter } from '../../api/user'
import { getUnreadCount } from '../../api/message'
import { connectMessageSocket, disconnectMessageSocket } from '../../utils/ws'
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
const unread = ref(0)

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
  if (user.value?.isCertification === 3) return 'badge--danger'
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

function goMessage(): void {
  if (!userStore.isAuthenticated) {
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  uni.navigateTo({ url: '/pages/message/index' })
}

/** 未读数：接口校准为主，推送到达时即时 +1 */
async function loadUnread(): Promise<void> {
  if (!userStore.isAuthenticated) {
    unread.value = 0
    return
  }
  try {
    const result = await getUnreadCount()
    unread.value = result.unread_count ?? 0
  } catch {
    // 拉取失败不影响页面其它区块
  }
}

function onNewMessage(): void {
  unread.value += 1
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
  uni.$off('message:new', onNewMessage)
  disconnectMessageSocket()
  uni.reLaunch({ url: '/pages/login/index' })
}

// 页面每次显示时刷新（从资料编辑返回后立即生效）
onShow(() => {
  if (!userStore.isAuthenticated) {
    user.value = null
    unread.value = 0
    return
  }
  load()
  loadUnread()
  connectMessageSocket()
})

onLoad(() => {
  uni.$on('message:new', onNewMessage)
})

onUnload(() => {
  uni.$off('message:new', onNewMessage)
  disconnectMessageSocket()
})
</script>

<style scoped>
.header {
  display: flex;
  align-items: center;
  padding: var(--space-6) var(--space-4);
  background: var(--brand);
}
.header--hover {
  opacity: 0.9;
}
.avatar {
  width: 112rpx;
  height: 112rpx;
  margin-right: var(--space-3);
  border-radius: 50%;
  overflow: hidden;
  background: var(--white-30);
  display: flex;
  align-items: center;
  justify-content: center;
}
.avatar image {
  width: 100%;
  height: 100%;
}
.avatar text {
  font-size: var(--font-body);
  color: var(--surface-card);
}
.info {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.nick {
  font-size: var(--font-title);
  font-weight: 600;
  color: var(--surface-card);
}
.phone {
  margin-top: var(--space-1);
  font-size: var(--font-caption);
  color: var(--white-85);
}
.badge {
  align-self: flex-start;
  margin-top: var(--space-2);
  padding: var(--space-1) var(--space-2);
  border-width: 1px;
  border-style: solid;
  border-color: var(--white-70);
  border-radius: var(--radius-sm);
  font-size: var(--font-caption);
  color: var(--surface-card);
}
.badge--danger {
  border-color: var(--danger);
  background: var(--danger);
}
.edit {
  display: flex;
  align-items: center;
}
.edit-text {
  font-size: var(--font-caption);
  color: var(--surface-card);
}
.edit-arrow {
  margin-left: var(--space-1);
}

.stats {
  display: flex;
  margin: var(--space-3) var(--space-4);
  padding: var(--space-4) 0;
  border-radius: var(--radius-md);
  background: var(--surface-card);
}
.stat {
  flex: 1;
  text-align: center;
}
.num {
  display: block;
  font-size: var(--font-strong);
  font-weight: 600;
  color: var(--text-title);
}
.label {
  display: block;
  margin-top: var(--space-1);
  font-size: var(--font-caption);
  color: var(--text-secondary);
}

.menu {
  margin: 0 var(--space-4);
  border-radius: var(--radius-md);
  background: var(--surface-card);
}
.item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 96rpx;
  padding: 0 var(--space-4);
  border-bottom-width: 1px;
  border-bottom-style: solid;
  border-bottom-color: var(--line);
}
.item--last {
  border-bottom-width: 0;
}
.item-text {
  font-size: var(--font-body);
  color: var(--text-title);
}
.item-right {
  display: flex;
  align-items: center;
}
.item-badge {
  min-width: 36rpx;
  height: 36rpx;
  margin-right: var(--space-2);
  padding-left: var(--space-2);
  padding-right: var(--space-2);
  border-radius: var(--radius-pill);
  box-sizing: border-box;
  font-size: var(--font-caption);
  text-align: center;
  line-height: 36rpx;
  color: var(--text-inverse);
  background-color: var(--brand);
}
.item-arrow {
  margin-left: var(--space-2);
}
</style>
