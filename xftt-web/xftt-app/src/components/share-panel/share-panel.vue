<template>
  <view v-if="visible" class="mask" @click="close">
    <view class="panel" @click.stop>
      <text class="panel-title">分享到</text>

      <view class="grid">
        <view
          v-for="ch in channels"
          :key="ch.key"
          class="cell"
          hover-class="cell--hover"
          @click="pick(ch)"
        >
          <text class="cell-label">{{ ch.label }}</text>
        </view>
      </view>

      <view class="cancel" @click="close">取消</view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  visible: boolean
  title?: string
  /** 文章详情页链接（H5 为带 #/pages/detail 的完整地址） */
  href?: string
}

const props = defineProps<Props>()
const emit = defineEmits<{ (e: 'update:visible', value: boolean): void }>()

/** 渠道 key 同时用于分享回调文案；copy 走本地剪贴板 */
const channels = [
  { key: 'wechat', label: '微信' },
  { key: 'moments', label: '朋友圈' },
  { key: 'weibo', label: '微博' },
  { key: 'qq', label: 'QQ' },
  { key: 'copy', label: '复制链接' },
]

const shareText = computed(() => props.title || '心飞头条')

function close(): void {
  emit('update:visible', false)
}

function fallbackCopy(message: string): void {
  uni.setClipboardData({
    data: props.href || shareText.value,
    success: () => uni.showToast({ title: message, icon: 'none' }),
    fail: () => uni.showToast({ title: '复制失败', icon: 'none' }),
  })
}

function pick(ch: { key: string; label: string }): void {
  if (ch.key === 'copy') {
    fallbackCopy('链接已复制')
    close()
    return
  }
  // APP 端调起系统分享面板；不支持时降级为复制链接（网页环境无法直接调起三方应用）
  const shareApi = (uni as unknown as Record<string, unknown>).shareWithSystem
  if (typeof shareApi === 'function') {
    ;(uni as unknown as {
      shareWithSystem: (options: Record<string, unknown>) => void
    }).shareWithSystem({
      provider: 'system',
      type: 0,
      title: shareText.value,
      summary: shareText.value,
      href: props.href,
      success: () => close(),
      fail: () => fallbackCopy('链接已复制，请手动分享'),
    })
    return
  }
  fallbackCopy(`链接已复制，请打开${ch.label}分享`)
  close()
}
</script>

<style scoped>
.mask {
  position: fixed;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  background: var(--mask);
  z-index: 99;
}
.panel {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  background: var(--surface-card);
  border-radius: var(--radius-lg) var(--radius-lg) 0 0;
  padding: var(--space-4) var(--space-3);
  padding-bottom: calc(var(--space-4) + env(safe-area-inset-bottom));
  box-shadow: var(--shadow-pop);
}
.panel-title {
  display: block;
  text-align: center;
  margin-bottom: var(--space-4);
  font-size: var(--font-caption);
  color: var(--text-secondary);
}
.grid {
  display: flex;
  flex-wrap: wrap;
}
.cell {
  width: 20%;
  text-align: center;
  padding-top: var(--space-2);
  padding-bottom: var(--space-2);
}
.cell--hover { opacity: 0.6; }
.cell-label {
  font-size: var(--font-body);
  color: var(--text-title);
}
.cancel {
  margin-top: var(--space-4);
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  font-size: var(--font-title);
  color: var(--text-inverse);
  background: var(--brand);
  border-radius: var(--radius-pill);
}
</style>
