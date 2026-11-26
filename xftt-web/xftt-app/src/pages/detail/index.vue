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

    <view v-if="loading" class="empty">加载中…</view>
    <view v-else-if="errorMsg" class="empty">{{ errorMsg }}</view>
    <view v-else-if="!article" class="empty">文章不存在或已下架</view>

    <!-- 互动栏：点击写操作按钮时先登录校验（APP-F06/F07） -->
    <view class="bar">
      <view
        v-for="btn in actions"
        :key="btn.key"
        class="action"
        :class="{ active: btn.active }"
        @click="onAction(btn.key)"
      >
        <text class="icon">{{ btn.icon }}</text>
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
import SharePanel from '../../components/share-panel/index.vue'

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
    icon: (article.value?.islike ? '★' : '☆'),
    label: '点赞',
    count: article.value?.likes ?? 0,
    active: !!article.value?.islike,
  },
  {
    key: 'collect',
    icon: (article.value?.iscollection ? '■' : '□'),
    label: '收藏',
    count: article.value?.collection ?? 0,
    active: !!article.value?.iscollection,
  },
  { key: 'comment', icon: '💬', label: '评论', count: article.value?.comment ?? 0, active: false },
  { key: 'share', icon: '↗', label: '分享', count: '', active: false },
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
.author-row { display: flex; align-items: center; padding: 8px 0 14px; }
.avatar { width: 36px; height: 36px; border-radius: 18px; background: #f2f3f5; margin-right: 10px; }
.meta { display: flex; flex-direction: column; }
.name { font-size: 14px; color: #222; font-weight: 600; }
.sub { font-size: 11px; color: #999; margin-top: 2px; }

.title { display: block; font-size: 20px; font-weight: 600; line-height: 1.4; margin-bottom: 10px; }
.content { display: block; font-size: 15px; color: #333; line-height: 1.7; white-space: pre-wrap; }
.empty { text-align: center; color: #999; padding: 80px 0; font-size: 14px; }

.related { margin-top: 24px; border-top: 1px solid #eee; padding-top: 12px; }
.related-title { font-size: 15px; font-weight: 600; color: #222; margin-bottom: 8px; }
.related-item { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid #f5f5f5; }
.related-info { display: flex; flex-direction: column; flex: 1; margin-right: 10px; }
.related-name { font-size: 14px; color: #222; lines: 2; text-overflow: ellipsis; }
.related-sub { font-size: 11px; color: #999; margin-top: 4px; }
.related-cover { width: 92px; height: 62px; border-radius: 4px; background: #f2f3f5; }

.bar { display: flex; border-top: 1px solid #eee; padding-top: 8px; margin-top: 18px; }
.action { flex: 1; text-align: center; }
.action .icon { font-size: 20px; }
.action .label { display: block; font-size: 12px; color: #666; margin-top: 2px; }
.action .count { display: block; font-size: 11px; color: #999; }
.action.active .icon { color: #ff6b35; }
</style>
