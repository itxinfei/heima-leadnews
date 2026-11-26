<template>
  <page-wrap title="搜索">
    <view class="page">
      <!-- 搜索框 -->
      <view class="search-bar">
        <view class="search-box">
          <app-icon class="search-box-icon" name="search" />
          <input
            class="search-input"
            :value="keyword"
            placeholder="搜你想看的"
            placeholder-class="search-placeholder"
            confirm-type="search"
            focus
            @input="handleInputEvent"
            @confirm="handleSearch()"
          />
          <app-icon
            v-if="keyword"
            class="search-box-clear"
            name="close"
            @click="clearKeyword"
          />
        </view>
        <text class="search-cancel" @click="goBack">取消</text>
      </view>

      <!-- 联想词 -->
      <view v-if="associates.length > 0" class="section associate">
        <view
          v-for="word in associates"
          :key="word.id"
          class="associate-item"
          hover-class="cell--hover"
          @tap="handleSearch(word.associateWords)"
        >
          <app-icon class="associate-icon" name="search" />
          <text class="associate-text">{{ word.associateWords }}</text>
        </view>
      </view>

      <!-- 搜索结果 -->
      <view v-else-if="hasSearched" class="section">
        <view v-if="isSearching" class="state">
          <view class="state-spinner"></view>
          <text class="state-sub">搜索中...</text>
        </view>
        <view v-else-if="isLoadFailed" class="state">
          <text class="state-title">搜索失败，请稍后重试</text>
          <text class="state-sub">网络异常，点击下方按钮重试</text>
          <view class="state-retry" hover-class="state-retry--hover" @click="retry">重试</view>
        </view>
        <view v-else-if="results.length === 0" class="state">
          <text class="state-title">没有找到相关内容</text>
          <text class="state-sub">换个关键词试试</text>
        </view>
        <view
          v-for="item in results"
          :key="item.id"
          class="result-item"
          hover-class="cell--hover"
          @tap="openDetail(item.id)"
        >
          <text class="result-title">{{ item.title }}</text>
          <text class="result-meta">{{ item.author_name || '心飞头条' }}</text>
        </view>
      </view>

      <template v-else>
        <!-- 搜索历史 -->
        <view v-if="history.length > 0 || localHistory.length > 0" class="section">
          <view class="section-head">
            <text class="section-title">搜索历史</text>
            <text class="section-action" hover-class="cell--hover" @tap="handleClearHistory">清空</text>
          </view>
          <view class="tags">
            <view
              v-for="item in history"
              :key="item.id"
              class="tag"
              hover-class="tag--hover"
              @tap="handleSearch(item.keyword)"
            >
              <text class="tag-text">{{ item.keyword }}</text>
            </view>
            <view
              v-for="item in localHistory"
              :key="item"
              class="tag"
              hover-class="tag--hover"
              @tap="handleSearch(item)"
            >
              <text class="tag-text">{{ item }}</text>
              <app-icon
                class="tag-close"
                name="close"
                @tap.stop="removeLocalHistory(item)"
              />
            </view>
          </view>
        </view>

        <!-- 热词榜 -->
        <view class="section">
          <text class="section-title">猜你想搜</text>
          <view class="tags">
            <view
              v-for="(word, index) in hotWords"
              :key="word.id"
              class="tag tag-rank"
              hover-class="tag--hover"
              @tap="handleSearch(word.hotWords)"
            >
              <text class="tag-rank-no" :class="{ 'tag-rank-no--top': index < 3 }">{{ index + 1 }}</text>
              <text class="tag-text">{{ word.hotWords }}</text>
            </view>
            <view
              v-for="(word, index) in (hotWords.length === 0 ? LOCAL_HOT_WORDS : [])"
              :key="word"
              class="tag tag-rank"
              hover-class="tag--hover"
              @tap="handleSearch(word)"
            >
              <text class="tag-rank-no" :class="{ 'tag-rank-no--top': index < 3 }">{{ index + 1 }}</text>
              <text class="tag-text">{{ word }}</text>
            </view>
          </view>
        </view>
      </template>
    </view>
  </page-wrap>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import {
  clearSearchHistory,
  loadAssociateWords,
  loadHotKeywords,
  loadSearchHistory,
  searchArticles,
} from '../../api/search'
import type { AssociateWord, HotWord, UserSearchItem } from '../../api/search'
import type { ArticleItem } from '../../types/api'

/** 搜索历史：优先后端接口（APP-F11），失败降级本地存储 */
const HISTORY_KEY = 'xftt-search-history'
const history = ref<UserSearchItem[]>([])
const localHistory = ref<string[]>(uni.getStorageSync(HISTORY_KEY) || [])
const hasServerHistory = ref(false)

/** 热词榜占位：接口失败时使用本地兜底 */
const hotWords = ref<HotWord[]>([])
const LOCAL_HOT_WORDS: string[] = ['科技前沿', '人工智能', '财经早报', '体育赛事', '娱乐八卦']

const keyword = ref('')
const associates = ref<AssociateWord[]>([])
const isSearching = ref(false)
const hasSearched = ref(false)
const results = ref<ArticleItem[]>([])
const isLoadFailed = ref(false)

let associateTimer: ReturnType<typeof setTimeout> | null = null

async function loadHistory(): Promise<void> {
  try {
    const list = await loadSearchHistory()
    if (list) {
      history.value = list
      hasServerHistory.value = true
    }
  } catch {
    hasServerHistory.value = false
  }
}

async function loadHot(): Promise<void> {
  try {
    const list = await loadHotKeywords()
    if (list && list.length > 0) {
      hotWords.value = list
    }
  } catch {
    hotWords.value = []
  }
}

/** 输入联想：300ms 防抖（PRD 10.3） */
function handleInput(value: string): void {
  keyword.value = value
  if (associateTimer) clearTimeout(associateTimer)
  if (!value.trim()) {
    associates.value = []
    return
  }
  associateTimer = setTimeout(async () => {
    try {
      const list = await loadAssociateWords(value)
      associates.value = list ?? []
    } catch {
      associates.value = []
    }
  }, 300)
}

function handleInputEvent(e: unknown): void {
  const detail = (e as { detail?: { value?: string } }).detail
  handleInput(detail?.value ?? '')
}

function saveLocalHistory(word: string): void {
  localHistory.value = [word, ...localHistory.value.filter((w) => w !== word)].slice(0, 10)
  uni.setStorageSync(HISTORY_KEY, localHistory.value)
}

function removeLocalHistory(word: string): void {
  localHistory.value = localHistory.value.filter((w) => w !== word)
  uni.setStorageSync(HISTORY_KEY, localHistory.value)
}

async function handleClearHistory(): Promise<void> {
  localHistory.value = []
  uni.removeStorageSync(HISTORY_KEY)
  if (hasServerHistory.value) {
    try {
      await clearSearchHistory()
    } catch {
      // 忽略后端清理失败
    }
    history.value = []
  }
}

async function handleSearch(word?: string): Promise<void> {
  const kw = (word ?? keyword.value).trim()
  if (!kw) return
  keyword.value = kw
  isSearching.value = true
  isLoadFailed.value = false
  saveLocalHistory(kw)
  try {
    const list = await searchArticles(kw)
    results.value = list ?? []
    hasSearched.value = true
    uni.hideKeyboard?.()
  } catch {
    isLoadFailed.value = true
    results.value = []
  } finally {
    isSearching.value = false
  }
}

async function retry(): Promise<void> {
  await handleSearch()
}

function openDetail(id: number | string): void {
  uni.navigateTo({ url: `/pages/detail/index?id=${id}` })
}

function goBack(): void {
  if (getCurrentPages().length > 1) {
    uni.navigateBack({ delta: 1 })
  } else {
    uni.switchTab({ url: '/pages/index/index' })
  }
}

function clearKeyword(): void {
  keyword.value = ''
  associates.value = []
}

loadHistory()
loadHot()
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  padding-bottom: var(--space-8);
  background: var(--surface-page);
}

/* 搜索框区 */
.search-bar {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  padding: var(--space-4) var(--space-6);
  background: var(--surface-card);
}
.search-box {
  position: relative;
  flex: 1;
  height: 72rpx;
  padding-left: var(--space-10);
  padding-right: var(--space-10);
  border-radius: var(--radius-pill);
  background: var(--surface-muted);
  box-sizing: border-box;
  display: flex;
  align-items: center;
}
.search-box-icon {
  margin-right: var(--space-2);
}
.search-box-clear {
  margin-left: var(--space-2);
}
.search-input {
  flex: 1;
  height: 72rpx;
  line-height: 72rpx;
  font-size: var(--font-body);
  color: var(--text-title);
}
.search-placeholder {
  color: var(--text-secondary);
}
.search-cancel {
  font-size: var(--font-body);
  color: var(--brand);
}

/* 区块 */
.section {
  margin-top: var(--space-4);
  padding: var(--space-6);
  background: var(--surface-card);
}
.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-4);
}
.section-title {
  display: block;
  margin-bottom: var(--space-4);
  font-size: var(--font-strong);
  font-weight: 600;
  color: var(--text-title);
}
.section-head .section-title {
  margin-bottom: 0;
}
.section-action {
  font-size: var(--font-caption);
  color: var(--text-secondary);
}

/* 联想词 */
.associate {
  padding: 0 var(--space-6);
}
.associate-item {
  display: flex;
  align-items: center;
  min-height: 96rpx;
  border-bottom-width: 1px;
  border-bottom-style: solid;
  border-bottom-color: var(--line);
}
.associate-icon {
  margin-right: var(--space-3);
}
.associate-text {
  flex: 1;
  font-size: var(--font-body);
  color: var(--text-title);
}

/* 标签胶囊 */
.tags {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-3);
}
.tag {
  display: flex;
  align-items: center;
  height: 64rpx;
  padding-left: var(--space-4);
  padding-right: var(--space-4);
  border-radius: var(--radius-pill);
  background: var(--surface-muted);
}
.tag--hover {
  opacity: 0.6;
}
.tag-text {
  font-size: var(--font-caption);
  color: var(--text-secondary);
}
.tag-close {
  margin-left: var(--space-1);
}
.tag-rank {
  gap: var(--space-2);
  padding-left: 0;
  padding-right: 0;
  background: transparent;
}
.tag-rank-no {
  width: 36rpx;
  font-size: var(--font-caption);
  font-weight: 600;
  text-align: center;
  color: var(--text-secondary);
}
.tag-rank-no--top {
  color: var(--brand);
}

/* 搜索结果 */
.result-item {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
  padding: var(--space-5) 0;
  border-bottom-width: 1px;
  border-bottom-style: solid;
  border-bottom-color: var(--line);
}
.result-title {
  font-size: var(--font-title);
  font-weight: 500;
  color: var(--text-title);
}
.result-meta {
  font-size: var(--font-caption);
  color: var(--text-secondary);
}

/* 状态：加载中 / 失败 / 空 */
.state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: var(--space-10);
  padding-bottom: var(--space-10);
}
.state-spinner {
  width: 64rpx;
  height: 64rpx;
  margin-bottom: var(--space-4);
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
