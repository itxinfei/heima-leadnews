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
      </scroll-view>
    </view>

    <view v-if="loading" class="empty">加载中…</view>
    <view v-else-if="errorMsg" class="empty">{{ errorMsg }}</view>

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
        <text class="dislike-icon">×</text>
      </view>
    </view>

    <view v-if="!loading && !list.length && !errorMsg" class="empty">暂无内容</view>
  </page-wrap>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import type { ArticleItem, ChannelItem } from '../../types/api'
import { DEFAULT_CHANNELS, getChannelList } from '../../api/channel'
import { getPage } from '../../api/article'
import { uploadUnlikesBehavior } from '../../api/behavior'
import { formatRelativeTime } from '../../utils/time'
import { getReadIds } from '../../utils/read'

const channelList = ref<ChannelItem[]>([])
const activeChannel = ref<number>(0)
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
  try {
    channelList.value = await getChannelList()
    if (channelList.value.length) {
      activeChannel.value = channelList.value[0].id
    }
  } catch {
    // 频道接口可降级：用本地默认频道兜底，不阻塞首页（APP-F18）
    channelList.value = DEFAULT_CHANNELS
    activeChannel.value = DEFAULT_CHANNELS[0]?.id ?? 0
  }
}

async function loadList(): Promise<void> {
  loading.value = true
  errorMsg.value = ''
  try {
    // page/size/channelId 为后端 ArticleHomeDto 约定入参；load 直接返回数组
    list.value = await getPage({ page: 1, size: 10, channelId: activeChannel.value })
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '加载失败'
  } finally {
    loading.value = false
  }
}

function switchChannel(id: number): void {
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

// 从详情返回时刷新已读标记（onShow 每次页面显示都执行）
onShow(() => {
  readIds.value = getReadIds()
})

loadChannels().then(loadList)
</script>

<style scoped>
.channel-row { border-bottom: 1px solid #eee; }
.channels { white-space: nowrap; padding: 8px 12px; }
.channel { display: inline-block; margin-right: 16px; font-size: 14px; color: #666; }
.channel.active { color: #ff6b35; font-weight: 600; }

.card { position: relative; padding: 12px; border-bottom: 1px solid #f5f5f5; }
.row { display: flex; justify-content: space-between; }
.info { flex: 1; margin-right: 10px; }
.title { display: block; font-size: 16px; font-weight: 600; color: #222; line-height: 1.4; }
/* APP-F22：已读标题置灰 */
.title.read { color: #999; font-weight: 400; }
.cover-sm { width: 108px; height: 72px; border-radius: 4px; background: #f2f3f5; }
.cover { width: 100%; height: 170px; border-radius: 6px; margin-top: 8px; background: #f2f3f5; }
.thumbs { display: flex; margin-top: 8px; }
.thumb { flex: 1; height: 70px; margin-right: 6px; border-radius: 4px; background: #f2f3f5; }
.thumb:last-child { margin-right: 0; }
.meta { display: flex; margin-top: 8px; font-size: 11px; color: #999; }
.meta text { margin-right: 12px; }
.dislike { position: absolute; right: 12px; top: 10px; width: 22px; height: 22px; line-height: 22px; text-align: center; border-radius: 11px; background: rgba(0, 0, 0, 0.05); }
.dislike-icon { font-size: 14px; color: #999; }
.empty { text-align: center; color: #999; padding: 60px 0; font-size: 14px; }
</style>
