<template>
  <page-wrap :title="`评论${comments.length ? ` (${comments.length})` : ''}`" show-back>
    <view class="page">
    <view v-if="errorMsg" class="state">
      <view class="state-icon"></view>
      <text class="state-text">{{ errorMsg }}</text>
      <view class="state-retry" hover-class="state-retry--hover" @click="retry">重试</view>
    </view>
    <view v-else-if="loading && !comments.length" class="state">
      <view class="state-spinner"></view>
      <text class="state-text">加载中…</text>
    </view>
    <view v-else-if="!comments.length" class="state">
      <view class="state-icon"></view>
      <text class="state-text">还没有评论，来抢沙发</text>
    </view>

    <view v-for="item in comments" :key="item.id" class="comment">
      <view class="head">
        <view class="avatar">{{ avatarText(item.authorName) }}</view>
        <view class="meta">
          <text class="name">{{ item.authorName || '匿名' }}</text>
          <text class="time">{{ formatTime(item.createdTime) }}</text>
        </view>
      </view>
      <text class="content">{{ item.content }}</text>

      <view class="actions">
        <view class="action" hover-class="action--hover" @click="handleLike(item)">
          <app-icon name="like" :active="!!item.liked" />
          <text class="action-text">{{ item.likes || 0 }}</text>
        </view>
        <view class="action" hover-class="action--hover" @click="toggleReplies(item)">
          <app-icon name="comment" />
          <text class="action-text">{{ item.reply || 0 }}</text>
        </view>
        <view class="action action--text" hover-class="action--hover" @click="startReply(item)">回复</view>
      </view>

      <view v-if="isRepliesOpen(item.id)" class="replies">
        <view v-if="!repliesMap[String(item.id)] || !repliesMap[String(item.id)].length" class="reply-empty">暂无回复</view>
        <view v-for="reply in repliesMap[String(item.id)] || []" :key="reply.id" class="reply">
          <text class="reply-name">{{ reply.authorName || '匿名' }}：</text>
          <text class="reply-content">{{ reply.content }}</text>
        </view>
      </view>
    </view>

    <view class="composer">
      <input
        v-model="content"
        class="input"
        :placeholder="composerPlaceholder"
        confirm-type="send"
        @confirm="send"
      />
      <text v-if="replyTarget" class="cancel" @click="cancelReply">取消回复</text>
      <button class="send" :disabled="!content.trim() || submitting" @click="send">发送</button>
    </view>
    </view>
  </page-wrap>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import {
  createComment,
  createReply,
  getCommentList,
  getReplyList,
  likeComment,
  type CommentItem,
  type ReplyItem,
} from '../../api/comment'
import { getToken } from '../../utils/request'
import { formatRelativeTime } from '../../utils/time'

const articleId = ref<number | string>('')
const errorMsg = ref('')
const loading = ref(false)
const submitting = ref(false)
const comments = ref<CommentItem[]>([])
const repliesMap = ref<Record<string, ReplyItem[]>>({})
const openReplies = ref<Set<string>>(new Set())
const content = ref('')
const replyTarget = ref<CommentItem | null>(null)

const composerPlaceholder = computed(() =>
  replyTarget.value ? `回复 @${replyTarget.value.authorName || '匿名'}` : '说点什么…',
)

function avatarText(name?: string): string {
  return name ? name.slice(0, 1) : '匿'
}

/** APP-F22：评论时间相对化 */
function formatTime(value?: string): string {
  return formatRelativeTime(value)
}

async function ensureLogin(): Promise<boolean> {
  if (getToken()) return true
  uni.navigateTo({ url: '/pages/login/index' })
  return false
}

async function loadComments(): Promise<void> {
  if (!articleId.value) {
    errorMsg.value = '缺少文章参数'
    return
  }
  loading.value = true
  try {
    comments.value = await getCommentList(articleId.value)
  } catch {
    errorMsg.value = '评论加载失败'
  } finally {
    loading.value = false
  }
}

/** 错误态「重试」 */
function retry(): void {
  loadComments()
}

function isRepliesOpen(id: number | string): boolean {
  return openReplies.value.has(String(id))
}

async function toggleReplies(item: CommentItem): Promise<void> {
  const key = String(item.id)
  if (isRepliesOpen(key)) {
    const next = new Set(openReplies.value)
    next.delete(key)
    openReplies.value = next
    return
  }
  const next = new Set(openReplies.value)
  next.add(key)
  openReplies.value = next
  if (!repliesMap.value[key]) {
    try {
      repliesMap.value = { ...repliesMap.value, [key]: await getReplyList(item.id) }
    } catch {
      repliesMap.value = { ...repliesMap.value, [key]: [] }
    }
  }
}

async function handleLike(item: CommentItem): Promise<void> {
  if (!(await ensureLogin())) return
  item.likes = (item.likes || 0) + 1
  try {
    await likeComment(item.id)
    item.liked = true
  } catch {
    item.likes = Math.max(0, (item.likes || 0) - 1)
  }
}

function startReply(item: CommentItem): void {
  replyTarget.value = item
  content.value = ''
}

function cancelReply(): void {
  replyTarget.value = null
}

async function send(): Promise<void> {
  const text = content.value.trim()
  if (!text || submitting.value) return
  if (!(await ensureLogin())) return
  submitting.value = true
  try {
    if (replyTarget.value) {
      const target = replyTarget.value
      const key = String(target.id)
      await createReply({ commentId: target.id, content: text })
      target.reply = (target.reply || 0) + 1
      repliesMap.value = {
        ...repliesMap.value,
        [key]: [...(repliesMap.value[key] || []), {
          id: Date.now(),
          authorName: '',
          content: text,
          likes: 0,
          createdTime: '',
        }],
      }
      if (!openReplies.value.has(key)) {
        openReplies.value = new Set([...openReplies.value, key])
      }
      cancelReply()
    } else {
      await createComment({ articleId: articleId.value, content: text })
      await loadComments()
    }
    content.value = ''
  } catch {
    uni.showToast({ title: '发表失败，请稍后重试', icon: 'none' })
  } finally {
    submitting.value = false
  }
}

onLoad((options?: Record<string, string | undefined>) => {
  if (options?.articleId) {
    articleId.value = decodeURIComponent(options.articleId)
    loadComments()
  } else {
    errorMsg.value = '缺少文章参数'
  }
})
</script>

<style scoped>
/* 内容区：底部留给固定输入条 */
.page {
  padding-bottom: calc(var(--composer-height) + env(safe-area-inset-bottom));
  background: var(--surface-page);
}

.comment {
  background: var(--surface-card);
  padding: var(--space-4) var(--space-6);
  margin-bottom: var(--space-2);
}
.head { display: flex; align-items: center; }
.avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: var(--surface-brand);
  color: var(--brand);
  font-size: var(--font-body);
  text-align: center;
  line-height: 64rpx;
  flex-shrink: 0;
}
.meta { margin-left: var(--space-3); min-width: 0; }
.name {
  display: block;
  font-size: var(--font-body);
  color: var(--text-title);
  font-weight: var(--weight-medium);
}
.time {
  display: block;
  margin-top: var(--space-1);
  font-size: var(--font-caption);
  color: var(--text-secondary);
}
.content {
  display: block;
  margin-top: var(--space-3);
  margin-bottom: var(--space-3);
  font-size: var(--font-body);
  color: var(--text-title);
  line-height: 1.6;
}
.actions {
  display: flex;
  align-items: center;
  gap: var(--space-6);
}
.action {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  padding-top: var(--space-1);
  padding-bottom: var(--space-1);
  font-size: var(--font-caption);
  color: var(--text-secondary);
}
.action--hover { opacity: 0.6; }

/* 回复区 */
.replies {
  margin-top: var(--space-3);
  padding: var(--space-3);
  background: var(--surface-muted);
  border-radius: var(--radius-md);
}
.reply { font-size: var(--font-body); line-height: 1.8; }
.reply-name { color: var(--brand); }
.reply-content { color: var(--text-title); }
.reply-empty { font-size: var(--font-caption); color: var(--text-placeholder); }

/* 底部输入条 */
.composer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  gap: var(--space-2);
  background: var(--surface-card);
  border-top-width: 1px;
  border-top-style: solid;
  border-top-color: var(--line);
  height: var(--composer-height);
  padding: var(--space-2) var(--space-3);
  padding-bottom: calc(var(--space-2) + env(safe-area-inset-bottom));
}
.input {
  flex: 1;
  height: 72rpx;
  padding-left: var(--space-4);
  padding-right: var(--space-4);
  background: var(--surface-muted);
  border-radius: var(--radius-pill);
  font-size: var(--font-body);
}
.send {
  height: 72rpx;
  line-height: 72rpx;
  padding-left: var(--space-5);
  padding-right: var(--space-5);
  background: var(--brand);
  color: var(--text-inverse);
  font-size: var(--font-body);
  border-radius: var(--radius-pill);
}
/* uni-app 会给 uni-button[disabled] 注入灰底默认样式，这里用 token 覆盖回主色禁用态 */
.send[disabled] {
  background: var(--brand);
  color: var(--text-inverse);
  opacity: 0.4;
}
.cancel {
  padding-left: var(--space-2);
  padding-right: var(--space-2);
  font-size: var(--font-caption);
  color: var(--text-secondary);
}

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
