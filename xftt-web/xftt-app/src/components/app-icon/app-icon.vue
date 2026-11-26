<template>
  <image class="ai" :class="[`ai--${size}`]" :src="src" />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import likeOff from '../../styles/icons/like-off.svg'
import likeOn from '../../styles/icons/like-on.svg'
import starOff from '../../styles/icons/star-off.svg'
import starOn from '../../styles/icons/star-on.svg'
import commentOff from '../../styles/icons/comment-off.svg'
import shareOff from '../../styles/icons/share-off.svg'
import searchIcon from '../../styles/icons/search.svg'
import closeIcon from '../../styles/icons/close.svg'
import chevronIcon from '../../styles/icons/chevron.svg'
import arrowUpIcon from '../../styles/icons/arrow-up.svg'
import arrowDownIcon from '../../styles/icons/arrow-down.svg'
import dragIcon from '../../styles/icons/drag.svg'

type IconName =
  | 'like'
  | 'star'
  | 'comment'
  | 'share'
  | 'search'
  | 'close'
  | 'chevron'
  | 'arrow-up'
  | 'arrow-down'
  | 'drag'
type IconSize = 'md' | 'lg'

interface Props {
  /** 图标名 */
  name: IconName
  /** 激活态：切主色版本（仅 like/star 有区分） */
  active?: boolean
  /** 尺寸档 */
  size?: IconSize
}

const props = withDefaults(defineProps<Props>(), {
  active: false,
  size: 'md',
})

/** [灰, 主色]；无激活态的图标两格同图 */
const SOURCES: Record<IconName, [string, string]> = {
  like: [likeOff, likeOn],
  star: [starOff, starOn],
  comment: [commentOff, commentOff],
  share: [shareOff, shareOff],
  search: [searchIcon, searchIcon],
  close: [closeIcon, closeIcon],
  chevron: [chevronIcon, chevronIcon],
  'arrow-up': [arrowUpIcon, arrowUpIcon],
  'arrow-down': [arrowDownIcon, arrowDownIcon],
  drag: [dragIcon, dragIcon],
}

const src = computed<string>(() => SOURCES[props.name][props.active ? 1 : 0])
</script>

<style scoped>
.ai {
  display: block;
  width: 48rpx;
  height: 48rpx;
  /* svg 自带透明底，不能继承全局 image 的占位底色 */
  background: transparent;
}
.ai--lg {
  width: 56rpx;
  height: 56rpx;
}
</style>
