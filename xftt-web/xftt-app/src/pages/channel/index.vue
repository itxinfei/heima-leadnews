<template>
  <page-wrap title="频道管理" :show-back="true">
    <!-- 加载态 -->
    <view v-if="loading" class="state">
      <view class="state-spinner"></view>
    </view>

    <!-- 错误态 -->
    <view v-else-if="loadFailed" class="state">
      <text class="state-title">加载失败，请稍后重试</text>
      <text class="state-sub">网络异常，点击下方按钮重试</text>
      <view class="state-retry" hover-class="state-retry--hover" @click="retry">重试</view>
    </view>

    <!-- 未登录引导 -->
    <view v-else-if="loginRequired" class="state">
      <view class="state-icon state-icon--empty"></view>
      <text class="state-text">登录后可自定义频道</text>
      <view class="state-retry" hover-class="state-retry--hover" @click="goLogin">去登录</view>
    </view>

    <block v-else>
      <view class="section-title">我的频道</view>
      <view class="hint">点箭头调整顺序，或拖动手柄排序</view>
      <view class="list">
        <view
          v-for="(item, index) in myChannels"
          :key="item.key"
          class="row"
          :class="{ 'row--dragging': dragIndex === index }"
          :draggable="true"
          @dragstart="onDragStart(index)"
          @dragover.prevent
          @drop="onDrop(index)"
        >
          <text class="name ellipsis">{{ item.name }}</text>
          <view class="ops">
            <view class="op" hover-class="op--hover" @click="move(index, -1)">
              <app-icon name="arrow-up" />
            </view>
            <view class="op" hover-class="op--hover" @click="move(index, 1)">
              <app-icon name="arrow-down" />
            </view>
            <view class="op op--danger" hover-class="op--hover" @click="remove(index)">删除</view>
            <view class="handle">
              <app-icon name="drag" />
            </view>
          </view>
        </view>
        <view v-if="!myChannels.length" class="row row--empty">
          <text class="name name--empty">还没有频道，从下方添加</text>
        </view>
      </view>

      <view class="section-title">可选频道</view>
      <view class="chips">
        <text
          v-for="item in candidateChannels"
          :key="String(item.id)"
          class="chip"
          hover-class="chip--hover"
          @click="add(item)"
        >{{ item.name }}</text>
        <text
          v-if="!candidateChannels.length"
          class="chip chip--empty"
          :class="{ 'chip--failed': allFailed }"
          @click="allFailed && retry()"
        >{{ allFailed ? '加载失败，点击重试' : '已全部添加' }}</text>
      </view>

      <view class="footer">
        <view
          class="btn btn--primary"
          :class="{ 'btn--disabled': saving }"
          hover-class="btn--primary-hover"
          @click="save"
        >保存</view>
      </view>
    </block>
  </page-wrap>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
// easycom 未自动注册自建组件（与 share-panel 同因），显式引入否则导航栏不渲染
import PageWrap from '../../components/page-wrap/page-wrap.vue'
import AppIcon from '../../components/app-icon/app-icon.vue'
import {
  type ChannelOption,
  type UserChannelItem,
  getChannelList,
  getUserChannelList,
  saveUserChannelList,
} from '../../api/channel'

/** 管理行：key 用于列表渲染，channelId 为提交给后端的频道 id */
interface ChannelRow {
  key: string
  channelId: number | string
  name: string
}

const myChannels = ref<ChannelRow[]>([])
const allChannels = ref<ChannelOption[]>([])
const loginRequired = ref(false)
const loading = ref(false)
const loadFailed = ref(false)
/** 可选频道接口单独失败：候选区显示重试文案，不影响已选列表 */
const allFailed = ref(false)
const saving = ref(false)
const dragIndex = ref<number>(-1)

/** 可选频道 = 全集中尚未加入「我的频道」的 */
const candidateChannels = computed<ChannelOption[]>(() => {
  const added = new Set(myChannels.value.map((item) => String(item.channelId)))
  return allChannels.value.filter((item) => !added.has(String(item.id)))
})

function toRows(list: UserChannelItem[]): ChannelRow[] {
  return list.map((item) => ({
    key: String(item.id),
    channelId: item.channel_id,
    name: item.name,
  }))
}

/** 已选行上移/下移一位 */
function move(index: number, offset: number): void {
  const target = index + offset
  if (target < 0 || target >= myChannels.value.length) return
  const list = [...myChannels.value]
  const [current] = list.splice(index, 1)
  list.splice(target, 0, current)
  myChannels.value = list
}

function remove(index: number): void {
  myChannels.value = myChannels.value.filter((_, idx) => idx !== index)
}

function add(item: ChannelOption): void {
  myChannels.value = [
    ...myChannels.value,
    { key: `${item.id}-${Date.now()}`, channelId: item.id, name: item.name },
  ]
}

function onDragStart(index: number): void {
  dragIndex.value = index
}

function onDrop(index: number): void {
  if (dragIndex.value < 0 || dragIndex.value === index) {
    dragIndex.value = -1
    return
  }
  const list = [...myChannels.value]
  const [current] = list.splice(dragIndex.value, 1)
  list.splice(index, 0, current)
  myChannels.value = list
  dragIndex.value = -1
}

async function save(): Promise<void> {
  if (saving.value) return
  saving.value = true
  try {
    await saveUserChannelList(
      myChannels.value.map((item, idx) => ({
        channel_id: item.channelId,
        name: item.name,
        ord: idx + 1,
      })),
    )
    uni.showToast({ title: '已保存', icon: 'none' })
    setTimeout(() => uni.navigateBack(), 600)
  } catch {
    uni.showToast({ title: '保存失败', icon: 'none' })
  } finally {
    saving.value = false
  }
}

function goLogin(): void {
  uni.navigateTo({ url: '/pages/login/index' })
}

async function load(): Promise<void> {
  if (loading.value) return
  loading.value = true
  loadFailed.value = false
  allFailed.value = false
  const [all, mine] = await Promise.all([
    getChannelList().catch(() => null),
    getUserChannelList().catch(() => null),
  ])
  loading.value = false
  // 两个接口都拿不到时给错误态；仅用户偏好失败按未登录处理（后端未登录返回 code=52）
  if (mine === null && all === null) {
    loadFailed.value = true
    return
  }
  if (mine === null) {
    loginRequired.value = true
    return
  }
  if (all === null) allFailed.value = true
  allChannels.value = all ?? []
  myChannels.value = mine.length
    ? toRows(mine)
    : (all ?? []).map((item) => ({ key: String(item.id), channelId: item.id, name: item.name }))
}

function retry(): void {
  load()
}

onLoad(() => {
  load()
})
</script>

<style scoped>
.section-title {
  padding-left: var(--space-8);
  padding-right: var(--space-8);
  padding-top: var(--space-6);
  font-size: var(--font-caption);
  color: var(--text-secondary);
}
.hint {
  padding-left: var(--space-8);
  padding-right: var(--space-8);
  padding-top: var(--space-2);
  font-size: var(--font-caption);
  color: var(--text-placeholder);
}

.list { margin-top: var(--space-4); background: var(--surface-card); }
/* 行高对齐 DESIGN 列表规范 112rpx */
.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 112rpx;
  padding-left: var(--space-8);
  padding-right: var(--space-8);
  border-bottom-width: 1px;
  border-bottom-style: solid;
  border-bottom-color: var(--line);
}
.row:last-child { border-bottom-width: 0; }
.row--dragging { opacity: 0.5; background: var(--surface-muted); }
.row--empty { justify-content: center; }
.name {
  flex: 1;
  min-width: 0;
  font-size: var(--font-body);
  color: var(--text-title);
}
.name--empty { flex: none; color: var(--text-placeholder); }

.ops { display: flex; align-items: center; flex-shrink: 0; }
/* 视觉 56rpx 宽的小操作，热区用 ::before 外扩到 88rpx */
.op {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 56rpx;
  height: 56rpx;
  text-align: center;
  font-size: var(--font-body);
  color: var(--text-body);
}
.op::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 88rpx;
  height: 88rpx;
  transform: translate(-50%, -50%);
}
.op--danger { color: var(--danger); margin-left: var(--space-2); }
.op--hover { opacity: 0.6; }
.handle {
  display: flex;
  align-items: center;
  margin-left: var(--space-4);
  padding-left: var(--space-4);
}

.chips {
  display: flex;
  flex-wrap: wrap;
  padding: var(--space-4) var(--space-8) 0;
}
.chip {
  margin-right: var(--space-4);
  margin-bottom: var(--space-4);
  padding: var(--space-3) var(--space-6);
  border-radius: var(--radius-pill);
  background: var(--surface-card);
  font-size: var(--font-caption);
  color: var(--text-body);
}
.chip--hover { background: var(--surface-muted); }
.chip--empty { background: transparent; color: var(--text-placeholder); }
.chip--failed { color: var(--danger); }

.footer { padding: var(--space-10) var(--space-8) var(--space-10); }
.btn {
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  border-radius: var(--radius-pill);
  font-size: var(--font-body);
}
.btn--primary { background: var(--brand); color: var(--text-inverse); }
.btn--primary-hover { background: var(--brand-dark); }
.btn--disabled { opacity: 0.4; }

.state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: var(--space-10);
  padding-bottom: var(--space-10);
}
.state-icon {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  background: var(--surface-muted);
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
.state-text {
  margin-top: var(--space-4);
  font-size: var(--font-body);
  color: var(--text-secondary);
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
.state-retry--hover { opacity: 0.6; }
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
