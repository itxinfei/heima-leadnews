<script setup lang="ts">
import { computed, ref } from 'vue'
import { onLoad, onReachBottom, onShow } from '@dcloudio/uni-app'
import {
  getMessageList,
  getUnreadCount,
  readAllMessages,
  type MessageItem,
} from '../../api/message'
import { getToken } from '../../utils/request'
import { formatRelativeTime } from '../../utils/time'

const size = 10
const page = ref(1)
const total = ref(0)
const rows = ref<MessageItem[]>([])
const unread = ref(0)
const loading = ref(false)
const loaded = ref(false)
const loadFailed = ref(false)

const hasMore = computed(() => rows.value.length < total.value)

async function loadRows(reset: boolean): Promise<void> {
  if (!getToken()) {
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  if (loading.value) return
  if (!reset && loaded.value && !hasMore.value) return

  loading.value = true
  loadFailed.value = false
  const targetPage = reset ? 1 : page.value
  try {
    const result = await getMessageList(targetPage, size)
    rows.value = reset ? result.data : [...rows.value, ...result.data]
    total.value = result.total
    page.value = targetPage + 1
    loaded.value = true
  } catch {
    // 首次加载失败给重试入口；翻页失败保留已有数据
    if (reset) loadFailed.value = true
  } finally {
    loading.value = false
  }
}

async function loadUnread(): Promise<void> {
  if (!getToken()) return
  try {
    const result = await getUnreadCount()
    unread.value = result.unread_count ?? 0
  } catch {
    // 未读数拉取失败不影响列表
  }
}

function retry(): void {
  loadRows(true)
}

async function onReadAll(): Promise<void> {
  if (unread.value === 0) return
  try {
    await readAllMessages()
    rows.value = rows.value.map((item) => ({ ...item, is_read: true }))
    unread.value = 0
  } catch {
    // 失败时保留现状，请求封装已提示
  }
}

/** 推送到达：新消息插到列表顶部并累计未读 */
function onNewMessage(msg: MessageItem): void {
  if (!msg || !msg.id) return
  rows.value = [msg, ...rows.value.filter((item) => item.id !== msg.id)]
  total.value += 1
  if (!msg.is_read) {
    unread.value += 1
  }
}

onLoad(() => {
  loadRows(true)
  loadUnread()
  uni.$on('message:new', onNewMessage)
})

onShow(() => {
  if (loaded.value) {
    loadUnread()
  }
})

onReachBottom(() => {
  if (loaded.value && hasMore.value) {
    loadRows(false)
  }
})
</script>

<template>
  <page-wrap title="消息通知" show-back>
    <view class="bar">
      <text class="bar-unread">{{ unread > 0 ? `${unread} 条未读` : '已全部读完' }}</text>
      <text
        v-if="unread > 0"
        class="bar-action"
        hover-class="bar-action--hover"
        @click="onReadAll"
      >全部已读</text>
    </view>

    <view class="list">
      <view v-for="item in rows" :key="item.id" class="row">
        <view class="avatar">{{ (item.sender_name || '系').slice(0, 1) }}</view>
        <view class="row-body">
          <text class="row-content" :class="{ 'row-content--unread': !item.is_read }">
            {{ item.content || '新消息' }}
          </text>
          <text class="row-time">{{ formatRelativeTime(item.created_time) }}</text>
        </view>
        <view v-if="!item.is_read" class="dot"></view>
      </view>

      <!-- 状态：加载中 / 失败重试 / 空 / 到底 -->
      <view v-if="loading && rows.length === 0" class="state">
        <view class="state-spinner"></view>
      </view>
      <view v-else-if="loadFailed && rows.length === 0" class="state">
        <text class="state-title">加载失败，请稍后重试</text>
        <text class="state-sub">网络异常，点击下方按钮重试</text>
        <view class="state-retry" hover-class="state-retry--hover" @click="retry">重试</view>
      </view>
      <view v-else-if="loaded && rows.length === 0" class="state">
        <text class="state-title">还没有消息</text>
        <text class="state-sub">关注、点赞和评论会在这里提醒你</text>
      </view>
      <view v-else-if="loaded && !hasMore && rows.length > 0" class="state state--foot">
        <text class="state-sub">— 没有更多了 —</text>
      </view>
    </view>
  </page-wrap>
</template>

<style lang="scss" scoped>
.bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--space-4) var(--space-6);
  background-color: var(--surface-card);
  border-bottom-width: 1px;
  border-bottom-style: solid;
  border-bottom-color: var(--line);
}
.bar-unread {
  font-size: var(--font-caption);
  color: var(--text-secondary);
}
.bar-action {
  padding: var(--space-2) var(--space-3);
  border-radius: var(--radius-pill);
  font-size: var(--font-caption);
  font-weight: var(--weight-medium);
  color: var(--brand);
  background-color: var(--brand-subtle);
}
.bar-action--hover {
  opacity: 0.6;
}

.list {
  min-height: 100vh;
  padding-bottom: var(--space-6);
  background-color: var(--surface-page);
}

/* 消息行：白底 + 1px 分隔线，内容最多两行 */
.row {
  display: flex;
  align-items: center;
  min-height: 112rpx;
  padding: var(--space-4) var(--space-6);
  border-bottom-width: 1px;
  border-bottom-style: solid;
  border-bottom-color: var(--line);
  background-color: var(--surface-card);
}
.avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background-color: var(--brand-subtle);
  font-size: var(--font-title);
  font-weight: var(--weight-semibold);
  text-align: center;
  line-height: 80rpx;
  color: var(--brand);
  flex-shrink: 0;
}
.row-body {
  flex: 1;
  min-width: 0;
  margin-left: var(--space-4);
}
.row-content {
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  font-size: var(--font-body);
  line-height: 1.5;
  color: var(--text-secondary);
}
.row-content--unread {
  font-weight: var(--weight-medium);
  color: var(--text-title);
}
.row-time {
  display: block;
  margin-top: var(--space-2);
  font-size: var(--font-caption);
  color: var(--text-secondary);
}
.dot {
  width: 16rpx;
  height: 16rpx;
  margin-left: var(--space-3);
  border-radius: 50%;
  background-color: var(--brand);
  flex-shrink: 0;
}

/* 状态 */
.state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: var(--space-10);
  padding-bottom: var(--space-10);
}
.state--foot {
  padding-top: var(--space-6);
  padding-bottom: var(--space-6);
}
.state-spinner {
  width: 64rpx;
  height: 64rpx;
  border-width: 6rpx;
  border-style: solid;
  border-color: var(--line);
  border-top-color: var(--brand);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
.state-title {
  font-size: var(--font-title);
  font-weight: var(--weight-medium);
  color: var(--text-secondary);
}
.state-sub {
  margin-top: var(--space-2);
  margin-bottom: var(--space-6);
  font-size: var(--font-caption);
  color: var(--text-secondary);
}
.state--foot .state-sub {
  margin: 0;
}
.state-retry {
  height: 72rpx;
  line-height: 72rpx;
  padding-left: var(--space-10);
  padding-right: var(--space-10);
  border-radius: var(--radius-pill);
  font-size: var(--font-body);
  font-weight: var(--weight-medium);
  text-align: center;
  color: var(--brand);
  background: var(--brand-subtle);
}
.state-retry--hover {
  opacity: 0.6;
}
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
