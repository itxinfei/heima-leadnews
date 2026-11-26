<template>
  <page-wrap title="资讯" :show-back="false">
    <view class="channel-row">
      <scroll-view scroll-x class="channels">
        <text
          v-for="ch in channelList"
          :key="ch.id"
          class="channel"
          :class="{ active: activeChannel === ch.id }"
          @click="switchChannel(ch.id)"
        >{{ ch.name }}</text>
        <text class="channel-manage" hover-class="channel-manage--hover" @click="goChannelManage">⊕</text>
      </scroll-view>
    </view>

    <view v-if="loading" class="state">
      <view class="state-spinner"></view>
      <text class="state-text">加载中…</text>
    </view>
    <view v-else-if="errorMsg" class="state">
      <view class="state-icon state-icon--error"></view>
      <text class="state-text">{{ errorMsg }}</text>
      <view class="state-retry" hover-class="state-retry--hover" @click="refreshAll">重试</view>
    </view>

    <view v-for="item in list" :key="item.id" class="card" @click="openDetail(item)">
      <!-- 三图形态 -->
      <block v-if="cardType(item) === 'three'">
        <text class="title" :class="{ read: isRead(item.id) }">{{ item.title }}</text>
        <view class="thumbs">
          <image
            v-for="(img, idx) in itemImages(item).slice(0, 3)"
            :key="idx"
            class="thumb"
            :src="img"
            mode="aspectFill"
          />
        </view>
        <view class="meta">
          <text>{{ item.author_name || '' }}</text>
          <text>{{ item.comment || 0 }}评论</text>
          <text>{{ formatTime(item.publish_time || item.created_time) }}</text>
        </view>
      </block>

      <!-- 大图形态 -->
      <block v-else-if="cardType(item) === 'big'">
        <text class="title" :class="{ read: isRead(item.id) }">{{ item.title }}</text>
        <image v-if="itemImages(item)[0]" class="cover" :src="itemImages(item)[0]" mode="aspectFill" />
        <view class="meta">
          <text>{{ item.author_name || '' }}</text>
          <text>{{ item.comment || 0 }}评论</text>
          <text>{{ formatTime(item.publish_time || item.created_time) }}</text>
        </view>
      </block>

      <!-- 右图形态（默认） -->
      <block v-else>
        <view class="row">
          <view class="info">
            <text class="title" :class="{ read: isRead(item.id) }">{{ item.title }}</text>
            <view class="meta">
              <text>{{ item.author_name || '' }}</text>
              <text>{{ item.comment || 0 }}评论</text>
              <text>{{ item.views || 0 }}阅读</text>
            </view>
          </view>
          <image v-if="itemImages(item)[0]" class="cover-sm" :src="itemImages(item)[0]" mode="aspectFill" />
        </view>
      </block>

      <!-- APP-F18：长按「不感兴趣」 -->
      <view class="dislike" @longpress.stop="dislike(item)" @click.stop>
        <view class="dislike-x"></view>
      </view>
    </view>

    <view v-if="!loading && !list.length && !errorMsg" class="state">
      <view class="state-icon state-icon--empty"></view>
      <text class="state-text">暂无内容</text>
    </view>
  </page-wrap>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import type { ArticleItem, ChannelItem } from '../../types/api'
import { DEFAULT_CHANNELS, RECOMMEND_CHANNEL, getChannelList, getUserChannelList } from '../../api/channel'
import { getPage } from '../../api/article'
import { uploadUnlikesBehavior } from '../../api/behavior'
import { formatRelativeTime } from '../../utils/time'
import { getReadIds } from '../../utils/read'

const channelList = ref<ChannelItem[]>([])
const activeChannel = ref<number | string>(0)
const list = ref<ArticleItem[]>([])
const loading = ref(false)
const errorMsg = ref('')
/** APP-F22：已读 id 集合，用于标题置灰 */
const readIds = ref<Set<string>>(new Set())

function itemImages(item: ArticleItem): string[] {
  return parseImages(item.images)
}

/** 卡片形态：right 右图 / three 三图 / big 大图 */
function cardType(item: ArticleItem): 'right' | 'three' | 'big' {
  const imgs = itemImages(item)
  if (item.layout === 1 || imgs.length >= 3) return 'three'
  if (item.layout === 2 || item.layout === 3) return 'big'
  if (imgs.length === 1) return 'right'
  return 'big'
}

function parseImages(images?: string): string[] {
  if (!images) return []
  try {
    const parsed = JSON.parse(images)
    return Array.isArray(parsed) ? parsed.filter((i) => i && typeof i === 'string') : []
  } catch {
    return images.split(',').map((i) => i.trim()).filter(Boolean)
  }
}

/** APP-F22：列表时间相对化 */
function formatTime(value?: string): string {
  return formatRelativeTime(value)
}

function isRead(id: number | string): boolean {
  return readIds.value.has(String(id))
}

async function loadChannels(): Promise<void> {
  // APP-F21：登录用户优先使用自定义频道偏好（固定首位「推荐」）
  const mine = await getUserChannelList().catch(() => null)
  if (mine && mine.length) {
    channelList.value = [
      RECOMMEND_CHANNEL,
      ...mine.map((item) => ({ id: item.channel_id, name: item.name })),
    ]
    if (!channelList.value.some((ch) => ch.id === activeChannel.value)) {
      activeChannel.value = channelList.value[0].id
    }
    return
  }
  try {
    const list = await getChannelList()
    channelList.value = [RECOMMEND_CHANNEL, ...list]
    if (!channelList.value.some((ch) => ch.id === activeChannel.value)) {
      activeChannel.value = channelList.value[0].id
    }
  } catch {
    // 频道接口可降级：用本地默认频道兜底，不阻塞首页（APP-F18）
    channelList.value = DEFAULT_CHANNELS
    activeChannel.value = DEFAULT_CHANNELS[0]?.id ?? 0
  }
}

function goChannelManage(): void {
  uni.navigateTo({ url: '/pages/channel/index' })
}

async function loadList(): Promise<void> {
  loading.value = true
  errorMsg.value = ''
  try {
    // tag 即频道 id（ad_channel.id），后端 ArticleHomeDto.tag 过滤；load 直接返回数组
    list.value = await getPage({ page: 1, size: 10, tag: activeChannel.value })
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '加载失败'
  } finally {
    loading.value = false
  }
}

/** 错误态「重试」：频道与列表整体重来 */
async function refreshAll(): Promise<void> {
  errorMsg.value = ''
  await loadChannels()
  await loadList()
}

function switchChannel(id: number | string): void {
  activeChannel.value = id
  loadList()
}

function openDetail(item: ArticleItem): void {
  uni.navigateTo({ url: `/pages/detail/index?id=${item.id}` })
}

/** APP-F18：不感兴趣——上报行为并从当前信息流移除该卡片 */
function dislike(item: ArticleItem): void {
  uni.showModal({
    title: '减少此类内容？',
    confirmText: '不感兴趣',
    cancelText: '取消',
    success: (res) => {
      if (!res.confirm) return
      uploadUnlikesBehavior(item.id).catch(() => undefined)
      list.value = list.value.filter((it) => it.id !== item.id)
      uni.showToast({ title: '已减少此类推荐', icon: 'none' })
    },
  })
}

// 从详情/频道管理返回时刷新已读标记与频道列表（onShow 每次页面显示都执行）
onShow(() => {
  readIds.value = getReadIds()
  loadChannels()
})

loadChannels().then(loadList)
</script>

<style scoped>
/* 频道条 */
.channel-row {
  background: var(--surface-card);
  border-bottom-width: 1px;
  border-bottom-style: solid;
  border-bottom-color: var(--line);
}
.channels {
  white-space: nowrap;
  padding-left: var(--space-6);
  padding-right: var(--space-6);
  padding-top: var(--space-2);
  padding-bottom: var(--space-2);
}
.channel {
  display: inline-block;
  margin-right: var(--space-8);
  font-size: var(--font-body);
  color: var(--text-body);
  line-height: 56rpx;
}
.channel:last-child { margin-right: 0; }
.channel.active { color: var(--brand); font-weight: var(--weight-semibold); }
/* APP-F21：频道管理入口 */
.channel-manage {
  display: inline-block;
  margin-left: var(--space-6);
  color: var(--brand);
  font-size: var(--font-title);
  line-height: 56rpx;
}
.channel-manage--hover { opacity: 0.6; }

/* 文章卡 */
.card {
  position: relative;
  padding: var(--space-6) var(--space-8);
  border-bottom-width: 1px;
  border-bottom-style: solid;
  border-bottom-color: var(--line);
  background: var(--surface-card);
}
.row { display: flex; justify-content: space-between; }
.info { flex: 1; min-width: 0; margin-right: var(--space-4); }
.title {
  display: block;
  font-size: var(--font-title);
  font-weight: var(--weight-semibold);
  color: var(--text-title);
  line-height: 1.45;
}
/* APP-F22：已读标题降权 */
.title.read { color: var(--text-secondary); font-weight: var(--weight-regular); }
.cover-sm {
  width: 190rpx;
  height: 128rpx;
  border-radius: var(--radius-sm);
  background: var(--surface-muted);
  flex-shrink: 0;
}
.cover {
  width: 100%;
  height: 380rpx;
  border-radius: var(--radius-md);
  margin-top: var(--space-3);
  background: var(--surface-muted);
}
.thumbs { display: flex; margin-top: var(--space-3); gap: var(--space-2); }
.thumb { flex: 1; height: 140rpx; border-radius: var(--radius-sm); background: var(--surface-muted); }
.meta {
  display: flex;
  margin-top: var(--space-3);
  font-size: var(--font-caption);
  color: var(--text-secondary);
}
.meta text + text { margin-left: var(--space-3); }

/* 「不感兴趣」：圆形灰底按钮，热区用伪元素外扩到 88rpx */
.dislike {
  position: absolute;
  right: var(--space-6);
  top: var(--space-4);
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  background: var(--surface-muted);
}
.dislike::before {
  content: '';
  position: absolute;
  left: -22rpx;
  right: -22rpx;
  top: -22rpx;
  bottom: -22rpx;
}
.dislike-x { position: relative; width: 20rpx; height: 20rpx; }
.dislike-x::before,
.dislike-x::after {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  width: 20rpx;
  height: 2rpx;
  background: var(--text-placeholder);
  border-radius: var(--radius-sm);
}
.dislike-x::before { transform: rotate(45deg); }
.dislike-x::after { transform: rotate(-45deg); }

/* 加载 / 空态 / 错误态 */
.state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: var(--space-10);
  padding-bottom: var(--space-10);
}
.state-text {
  margin-top: var(--space-4);
  font-size: var(--font-body);
  color: var(--text-secondary);
}
.state-icon {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  background: var(--surface-muted);
}
.state-spinner {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  border-width: 4rpx;
  border-style: solid;
  border-color: var(--line);
  border-top-color: var(--brand);
  animation: state-spin 0.8s linear infinite;
}
@keyframes state-spin {
  to { transform: rotate(360deg); }
}
.state-retry {
  margin-top: var(--space-5);
  padding-left: var(--space-8);
  padding-right: var(--space-8);
  height: 72rpx;
  line-height: 72rpx;
  border-radius: var(--radius-pill);
  font-size: var(--font-body);
  color: var(--brand);
  background: var(--brand-subtle);
}
.state-retry--hover { opacity: 0.6; }
</style>
