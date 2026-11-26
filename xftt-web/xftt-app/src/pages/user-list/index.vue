<script setup lang="ts">
import { computed, ref } from 'vue'
import { onPullDownRefresh, onLoad, onReachBottom } from '@dcloudio/uni-app'
import {
  getCollections,
  getFans,
  getFollows,
  type CollectionItem,
  type UserFanItem,
  type UserFollowItem,
} from '../../api/user'
import { getToken } from '../../utils/request'

type ListType = 'follows' | 'fans' | 'collections'

const type = ref<ListType>('follows')
const page = ref(1)
const size = 10
const total = ref(0)
const loading = ref(false)
const loaded = ref(false)
const loadFailed = ref(false)

const followRows = ref<UserFollowItem[]>([])
const fanRows = ref<UserFanItem[]>([])
const collectionRows = ref<CollectionItem[]>([])

const titles: Record<ListType, string> = {
  follows: '我的关注',
  fans: '我的粉丝',
  collections: '我的收藏',
}

const emptyTexts: Record<ListType, string> = {
  follows: '还没有关注任何人',
  fans: '还没有粉丝',
  collections: '还没有收藏任何文章',
}

const pageTitle = computed(() => titles[type.value] || '列表')

/** 当前类型已加载的行数 */
const currentRowsLength = computed(() => {
  if (type.value === 'follows') return followRows.value.length
  if (type.value === 'fans') return fanRows.value.length
  return collectionRows.value.length
})

/** 是否还有更多 */
function hasMore(): boolean {
  return currentRowsLength.value < total.value
}

/** 统一拉取当前类型的分页数据 */
async function loadRows(reset: boolean): Promise<void> {
  if (!getToken()) {
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  if (loading.value) return
  if (!reset && loaded.value && !hasMore()) return

  loading.value = true
  loadFailed.value = false
  const targetPage = reset ? 1 : page.value
  try {
    if (type.value === 'follows') {
      const result = await getFollows(targetPage, size)
      followRows.value = reset ? result.data : [...followRows.value, ...result.data]
      total.value = result.total
    } else if (type.value === 'fans') {
      const result = await getFans(targetPage, size)
      fanRows.value = reset ? result.data : [...fanRows.value, ...result.data]
      total.value = result.total
    } else {
      const result = await getCollections(targetPage, size)
      collectionRows.value = reset ? result.data : [...collectionRows.value, ...result.data]
      total.value = result.total
    }
    page.value = targetPage + 1
    loaded.value = true
  } catch {
    // 首次加载失败给重试入口；翻页失败保留已有数据
    if (reset) loadFailed.value = true
  } finally {
    loading.value = false
  }
}

function retry(): void {
  loadRows(true)
}

function onItemTap(item: CollectionItem): void {
  if (!item.articleId) return
  uni.navigateTo({ url: `/pages/detail/index?id=${item.articleId}` })
}

function formatTime(time?: string): string {
  return time || ''
}

/** 收藏列表封面：后端回填的是 ap_article.images 原样（JSON 数组串），需解析 */
function coverOf(images?: string): string {
  if (!images) return ''
  try {
    const list: unknown = JSON.parse(images)
    if (Array.isArray(list)) {
      return list.find((item): item is string => typeof item === 'string' && !!item) || ''
    }
  } catch {
    // 非 JSON 时按逗号分隔取第一张
  }
  return images.split(',')[0]?.trim() || ''
}

onLoad((query) => {
  const raw = query?.type as ListType | undefined
  type.value = raw === 'fans' || raw === 'collections' ? raw : 'follows'
  loadRows(true)
})

onPullDownRefresh(async () => {
  page.value = 1
  await loadRows(true)
  uni.stopPullDownRefresh()
})

onReachBottom(() => {
  if (loaded.value && hasMore()) {
    loadRows(false)
  }
})
</script>

<template>
  <page-wrap :title="pageTitle" show-back>
    <view class="list">
      <!-- 关注 -->
      <template v-if="type === 'follows'">
        <view
          v-for="item in followRows"
          :key="item.id"
          class="row"
          hover-class="cell--hover"
        >
          <view class="avatar">{{ (item.follow_name || '友').slice(0, 1) }}</view>
          <view class="row-body">
            <text class="row-name ellipsis">{{ item.follow_name || '头条用户' }}</text>
            <text class="row-time">{{ formatTime(item.created_time) }}</text>
          </view>
        </view>
      </template>

      <!-- 粉丝 -->
      <template v-else-if="type === 'fans'">
        <view
          v-for="item in fanRows"
          :key="item.id"
          class="row"
          hover-class="cell--hover"
        >
          <view class="avatar">{{ (item.fans_name || '粉').slice(0, 1) }}</view>
          <view class="row-body">
            <text class="row-name ellipsis">{{ item.fans_name || '头条用户' }}</text>
            <text class="row-time">{{ formatTime(item.created_time) }}</text>
          </view>
        </view>
      </template>

      <!-- 收藏：文章卡片 -->
      <template v-else>
        <view
          v-for="item in collectionRows"
          :key="`${item.articleId}-${item.collectionTime}`"
          class="card"
          hover-class="cell--hover"
          @tap="onItemTap(item)"
        >
          <view class="card-body">
            <text class="card-title ellipsis-2">{{ item.title || '文章已删除' }}</text>
            <text class="card-meta">
              {{ item.authorName || '心飞头条' }} · {{ formatTime(item.collectionTime) }}
            </text>
          </view>
          <image v-if="coverOf(item.images)" class="card-cover" :src="coverOf(item.images)" mode="aspectFill" />
        </view>
      </template>

      <!-- 状态：加载中 / 失败重试 / 空 / 到底 -->
      <view v-if="loading && currentRowsLength === 0" class="state">
        <view class="state-spinner"></view>
      </view>
      <view v-else-if="loadFailed && currentRowsLength === 0" class="state">
        <text class="state-title">加载失败，请稍后重试</text>
        <text class="state-sub">网络异常，点击下方按钮重试</text>
        <view class="state-retry" hover-class="state-retry--hover" @click="retry">重试</view>
      </view>
      <view v-else-if="loaded && currentRowsLength === 0" class="state">
        <text class="state-title">{{ emptyTexts[type] }}</text>
      </view>
      <view v-else-if="loaded && !hasMore() && currentRowsLength > 0" class="state state--foot">
        <text class="state-sub">— 没有更多了 —</text>
      </view>
    </view>
  </page-wrap>
</template>

<style lang="scss" scoped>
.list {
  min-height: 100vh;
  padding-bottom: var(--space-6);
  background-color: var(--surface-page);
}

/* 用户行：高 112rpx，白底 + 1px 分隔线 */
.row {
  display: flex;
  align-items: center;
  min-height: 112rpx;
  padding: 0 var(--space-6);
  border-bottom-width: 1px;
  border-bottom-style: solid;
  border-bottom-color: var(--line);
  background-color: var(--surface-card);
}
.avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background-color: var(--surface-brand);
  font-size: var(--font-title);
  font-weight: 600;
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
.row-name {
  display: block;
  font-size: var(--font-title);
  color: var(--text-title);
}
.row-time {
  display: block;
  margin-top: var(--space-2);
  font-size: var(--font-caption);
  color: var(--text-secondary);
}

/* 收藏卡片 */
.card {
  display: flex;
  align-items: center;
  padding: var(--space-5) var(--space-6);
  border-bottom-width: 1px;
  border-bottom-style: solid;
  border-bottom-color: var(--line);
  background-color: var(--surface-card);
}
.card-body {
  flex: 1;
  min-width: 0;
}
.card-title {
  font-size: var(--font-title);
  line-height: 1.45;
  color: var(--text-title);
}
.card-meta {
  display: block;
  margin-top: var(--space-3);
  font-size: var(--font-caption);
  color: var(--text-secondary);
}
.card-cover {
  width: 190rpx;
  height: 130rpx;
  margin-left: var(--space-4);
  border-radius: var(--radius-sm);
  background-color: var(--surface-muted);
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
  font-weight: 500;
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
  font-weight: 500;
  text-align: center;
  color: var(--brand);
  background: var(--surface-brand);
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
