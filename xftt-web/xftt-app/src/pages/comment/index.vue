<template>
  <page-wrap :title="`评论${comments.length ? ` (${comments.length})` : ''}`" show-back>
    <view v-if="errorMsg" class="state">{{ errorMsg }}</view>
    <view v-else-if="loading && !comments.length" class="state">加载中…</view>
    <view v-else-if="!comments.length" class="state">还没有评论，来抢沙发</view>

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
        <text class="action" @click="handleLike(item)">👍 {{ item.likes || 0 }}</text>
        <text class="action" @click="toggleReplies(item)">💬 {{ item.reply || 0 }}</text>
        <text class="action" @click="startReply(item)">回复</text>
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
.state { padding: 40px 16px; text-align: center; color: #999; font-size: 14px; }
.comment { background: #fff; padding: 14px 16px; margin-bottom: 8px; }
.head { display: flex; align-items: center; }
.avatar { width: 32px; height: 32px; border-radius: 50%; background: #ED4040; color: #fff; font-size: 14px; text-align: center; line-height: 32px; }
.meta { margin-left: 10px; }
.name { display: block; font-size: 14px; color: #333; }
.time { display: block; font-size: 11px; color: #999; margin-top: 2px; }
.content { display: block; font-size: 15px; color: #222; margin: 10px 0; line-height: 1.6; }
.actions { display: flex; gap: 16px; }
.action { font-size: 12px; color: #666; }
.replies { margin-top: 10px; padding: 8px 10px; background: #f7f7f7; border-radius: 6px; }
.reply { font-size: 13px; line-height: 1.8; }
.reply-name { color: #ED4040; }
.reply-content { color: #333; }
.reply-empty { font-size: 12px; color: #999; }
.composer { position: fixed; left: 0; right: 0; bottom: 0; display: flex; align-items: center; background: #fff; border-top: 1px solid #eee; padding: 8px 12px; }
.input { flex: 1; height: 34px; background: #f5f5f5; border-radius: 17px; padding: 0 12px; font-size: 14px; }
.send { margin-left: 8px; background: #ED4040; color: #fff; font-size: 13px; border-radius: 17px; height: 34px; line-height: 34px; padding: 0 16px; }
.send[disabled] { opacity: 0.5; }
.cancel { margin-left: 8px; font-size: 12px; color: #999; }
</style>
