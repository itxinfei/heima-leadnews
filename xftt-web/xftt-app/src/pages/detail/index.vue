<template>
  <page-wrap title="详情" show-back>
    <view v-if="article" class="detail-body">
      <!-- APP-F19：作者行（头像优先取详情接口 author.avatar） -->
      <view class="author-row">
        <image class="avatar" :src="authorAvatar" />
        <view class="meta">
          <text class="name">{{ source }}</text>
          <text class="sub">{{ article.channelName || '' }} · {{ formatTime(article.publishTime) }}</text>
        </view>
      </view>

      <text class="title">{{ article.title }}</text>
      <rich-text v-if="htmlContent" class="content" :nodes="htmlContent" />
      <text v-else class="content">{{ article.content }}</text>

      <!-- APP-F19：相关推荐 -->
      <view v-if="related.length" class="related">
        <text class="related-title">相关推荐</text>
        <view
          v-for="item in related"
          :key="item.id"
          class="related-item"
          @click="openRelated(item)"
        >
          <view class="related-info">
            <text class="related-name">{{ item.title }}</text>
            <text class="related-sub">{{ item.authorName }} · {{ item.comment }}评论 · {{ item.views }}阅读</text>
          </view>
          <image v-if="firstImage(item.images)" class="related-cover" :src="firstImage(item.images)" />
        </view>
      </view>
    </view>

    <view v-if="loading" class="state">
      <view class="state-spinner"></view>
      <text class="state-text">加载中…</text>
    </view>
    <view v-else-if="errorMsg" class="state">
      <view class="state-icon"></view>
      <text class="state-text">{{ errorMsg }}</text>
      <view class="state-retry" hover-class="state-retry--hover" @click="retry">重试</view>
    </view>
    <view v-else-if="!article" class="state">
      <view class="state-icon"></view>
      <text class="state-text">文章不存在或已下架</text>
    </view>

    <!-- 互动栏：点击写操作按钮时先登录校验（APP-F06/F07） -->
    <view class="bar">
      <view
        v-for="btn in actions"
        :key="btn.key"
        class="action"
        :class="{ active: btn.active }"
        hover-class="action--hover"
        @click="onAction(btn.key)"
      >
        <app-icon class="icon" :name="btn.name" :active="btn.active" />
        <text class="label">{{ btn.label }}</text>
        <text v-if="btn.count !== ''" class="count">{{ btn.count }}</text>
      </view>
    </view>

    <!-- APP-F20：分享半屏面板 -->
    <share-panel
      :visible="shareVisible"
      :title="article?.title || ''"
      :href="shareHref"
      @update:visible="shareVisible = $event"
    />
  </page-wrap>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import type { ArticleDetail, RelatedArticle } from '../../types/api'
import { getDetail } from '../../api/article'
import { saveCollection } from '../../api/user'
import { uploadLikesBehavior, uploadReadBehavior } from '../../api/behavior'
import { getToken } from '../../utils/request'
import { formatRelativeTime } from '../../utils/time'
import { markRead } from '../../utils/read'
import SharePanel from '../../components/share-panel/share-panel.vue'

interface Props {
  id: number | string
}
const props = defineProps<Props>()

const article = ref<ArticleDetail | null>(null)
const loading = ref(true)
const errorMsg = ref('')
/** APP-F20：分享面板显隐 */
const shareVisible = ref(false)
/** 是否登录（未登录点击互动需跳登录页）；从登录页 navigateTo 返回时 setup 不重跑，靠 onShow 刷新 */
const logged = ref(!!getToken())
onShow(() => {
  logged.value = !!getToken()
})

const source = computed(() => article.value?.author?.name || article.value?.authorName || '匿名')
const authorAvatar = computed(() => article.value?.author?.avatar || '')
const related = computed<RelatedArticle[]>(() => article.value?.relatedArticles || [])

const coverList = computed<string[]>(() => {
  const raw = (article.value as Record<string, unknown> | null)?.images
  return parseImages(typeof raw === 'string' ? raw : '')
})

const htmlContent = computed(() => {
  // content 为富文本 JSON 字符串时交由 rich-text 渲染
  const c = article.value?.content || ''
  if (!c.startsWith('{')) return ''
  try {
    const parsed = JSON.parse(c)
    return Array.isArray(parsed) ? c : parsed.html || ''
  } catch {
    return ''
  }
})

const actions = computed(() => [
  {
    key: 'like',
    name: 'like' as const,
    label: '点赞',
    count: article.value?.likes ?? 0,
    active: !!article.value?.islike,
  },
  {
    key: 'collect',
    name: 'star' as const,
    label: '收藏',
    count: article.value?.collection ?? 0,
    active: !!article.value?.iscollection,
  },
  { key: 'comment', name: 'comment' as const, label: '评论', count: article.value?.comment ?? 0, active: false },
  { key: 'share', name: 'share' as const, label: '分享', count: '', active: false },
])

/** APP-F20：分享链接（H5 用当前站点地址，其他端用页面路由） */
const shareHref = computed(() => {
  const id = encodeURIComponent(String(article.value?.id ?? props.id))
  const hash = `#/pages/detail/index?id=${id}`
  // #ifdef H5
  return `${window.location.href.split('#')[0]}${hash}`
  // #endif
  return hash
})

function parseImages(images: string): string[] {
  if (!images) return []
  try {
    const list = JSON.parse(images)
    return Array.isArray(list) ? list.filter((i) => i && typeof i === 'string') : []
  } catch {
    return images.split(',').map((i) => i.trim()).filter(Boolean)
  }
}

function firstImage(images?: string | null): string {
  return parseImages(images || '')[0] || ''
}

/** APP-F22：详情发布时间相对化 */
function formatTime(value?: string): string {
  return formatRelativeTime(value)
}

async function load(): Promise<void> {
  loading.value = true
  errorMsg.value = ''
  try {
    article.value = await getDetail(props.id)
    // APP-F22：阅读成功后写入本地已读标记，首页标题置灰
    markRead(article.value.id)
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '加载失败'
  } finally {
    loading.value = false
  }
}

/** 错误态「重试」 */
function retry(): void {
  load()
}

function onAction(key: string): void {
  // 分享无需登录
  if (key === 'share') {
    shareVisible.value = true
    return
  }
  if (key !== 'comment' && !logged.value) {
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  if (key === 'comment') {
    if (!logged.value) {
      uni.navigateTo({ url: '/pages/login/index' })
      return
    }
    if (!article.value) return
    uni.navigateTo({
      url: `/pages/comment/index?articleId=${encodeURIComponent(String(article.value.id))}`,
    })
    return
  }
  if (!article.value) return
  // 互动上报仅作行为埋点：真实交互态以下游返回为准，失败不阻塞页面
  if (key === 'like') {
    uploadLikesBehavior(article.value.id, article.value.islike ? 1 : 0).catch(() => undefined)
    article.value.likes = (article.value.likes ?? 0) + (article.value.islike ? -1 : 1)
    article.value.islike = !article.value.islike
  } else if (key === 'collect') {
    const art = article.value
    // 乐观更新，失败回滚：收藏必须落库，否则我的-收藏里看不到
    const prevState = !!art.iscollection
    const prevCount = art.collection ?? 0
    art.iscollection = !prevState
    art.collection = prevCount + (prevState ? -1 : 1)
    saveCollection(art.id, prevState ? 1 : 0).catch(() => {
      art.iscollection = prevState
      art.collection = prevCount
    })
  }
}

function openRelated(item: RelatedArticle): void {
  uni.navigateTo({ url: `/pages/detail/index?id=${item.id}` })
}

// 进入详情即上报阅读行为（用于 BE-F02/APP-F01 行为数据），失败静默；id 为加密串，后端支持解密
uploadReadBehavior(props.id).catch(() => undefined)
load()
</script>

<style scoped>
/* 内容容器：白底卡片 */
.detail-body {
  padding: var(--space-4) var(--space-6) var(--space-6);
  background: var(--surface-card);
}

/* 作者行 */
.author-row {
  display: flex;
  align-items: center;
  padding-top: var(--space-4);
  padding-bottom: var(--space-6);
}
.avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: var(--surface-muted);
  margin-right: var(--space-3);
}
.meta { display: flex; flex-direction: column; min-width: 0; }
.name {
  font-size: var(--font-body);
  color: var(--text-title);
  font-weight: var(--weight-semibold);
}
.sub {
  margin-top: var(--space-1);
  font-size: var(--font-caption);
  color: var(--text-secondary);
}

/* 标题与正文 */
.title {
  display: block;
  margin-bottom: var(--space-4);
  font-size: var(--font-strong);
  font-weight: var(--weight-semibold);
  line-height: 1.4;
  color: var(--text-title);
}
.content {
  display: block;
  font-size: var(--font-body);
  line-height: 1.7;
  color: var(--text-body);
  white-space: pre-wrap;
}

/* 相关阅读 */
.related {
  margin-top: var(--space-6);
  padding-top: var(--space-4);
  border-top-width: 1px;
  border-top-style: solid;
  border-top-color: var(--line);
}
.related-title {
  margin-bottom: var(--space-2);
  font-size: var(--font-title);
  font-weight: var(--weight-semibold);
  color: var(--text-title);
}
.related-item {
  display: flex;
  justify-content: space-between;
  padding-top: var(--space-4);
  padding-bottom: var(--space-4);
  border-bottom-width: 1px;
  border-bottom-style: solid;
  border-bottom-color: var(--line);
}
.related-info {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
  margin-right: var(--space-4);
}
.related-name {
  font-size: var(--font-body);
  color: var(--text-title);
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.related-sub {
  margin-top: var(--space-2);
  font-size: var(--font-caption);
  color: var(--text-secondary);
}
.related-cover {
  width: 184rpx;
  height: 124rpx;
  border-radius: var(--radius-sm);
  background: var(--surface-muted);
  flex-shrink: 0;
}

/* 互动栏 */
.bar {
  display: flex;
  margin-top: var(--space-8);
  padding-top: var(--space-4);
  border-top-width: 1px;
  border-top-style: solid;
  border-top-color: var(--line);
}
.action {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.action--hover { opacity: 0.6; }
.action .icon {
  width: 48rpx;
  height: 48rpx;
}
.action .label {
  display: block;
  margin-top: var(--space-1);
  font-size: var(--font-caption);
  color: var(--text-body);
}
.action .count {
  display: block;
  font-size: var(--font-caption);
  color: var(--text-secondary);
}
.action.active .label,
.action.active .count { color: var(--brand); }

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
