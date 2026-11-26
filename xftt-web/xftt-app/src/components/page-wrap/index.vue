<template>
  <view class="pw">
    <view class="pw-bar" :style="{ paddingTop: `${statusBarHeight}px` }">
      <view
        v-if="showBack"
        class="pw-back"
        hover-class="pw-back--hover"
        @click="goBack"
      >
        <view class="pw-back-arrow"></view>
      </view>
      <text class="pw-title">{{ title }}</text>
    </view>
    <view class="pw-body">
      <slot />
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface Props {
  /** 导航栏标题 */
  title?: string
  /** 是否显示返回按钮；tabBar 首页置 false */
  showBack?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  title: '',
  showBack: true,
})

/** 状态栏高度：自定义导航栏需要手动占位，否则内容顶到状态栏 */
const statusBarHeight = ref<number>(0)
try {
  statusBarHeight.value = uni.getSystemInfoSync().statusBarHeight ?? 0
} catch {
  statusBarHeight.value = 0
}

function goBack(): void {
  if (getCurrentPages().length > 1) {
    uni.navigateBack({ delta: 1 })
    return
  }
  // 已是第一页：回到 tabBar 首页，避免返回按钮点了没反应
  uni.switchTab({ url: '/pages/index/index' })
}
</script>

<style scoped>
.pw {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: var(--surface-page);
}
.pw-bar {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 44px;
  padding-left: var(--space-2);
  padding-right: var(--space-2);
  background: var(--surface-card);
  border-bottom-width: 1px;
  border-bottom-style: solid;
  border-bottom-color: var(--line);
  box-sizing: border-box;
}
/* 热区 44×44px，满足 88rpx 最小点击区域 */
.pw-back {
  position: absolute;
  left: var(--space-2);
  top: 50%;
  width: 44px;
  height: 44px;
  margin-top: -22px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.pw-back--hover {
  opacity: 0.6;
}
.pw-back-arrow {
  width: 12px;
  height: 12px;
  border-left-width: 2px;
  border-left-style: solid;
  border-left-color: var(--text-title);
  border-bottom-width: 2px;
  border-bottom-style: solid;
  border-bottom-color: var(--text-title);
  transform: rotate(45deg);
}
.pw-title {
  max-width: 70%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-title);
}
.pw-body {
  flex: 1;
}
</style>
