<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getFans } from '../../api/fan'
import type { FanItem } from '../../api/fan'

const rows = ref<FanItem[]>([])
const loading = ref(false)
const error = ref('')
const page = ref(1)
const size = 10
const total = ref(0)

/** 窄屏（<=640px）隐藏“关注时间”列，保证昵称/等级/互关可读 */
const isNarrow = ref(false)
let mq: MediaQueryList | null = null
function handleWidthChange(e: MediaQueryListEvent): void {
  isNarrow.value = e.matches
}

/** 出参为 ISO UTC（如 2026-11-26T11:03:13.000Z），展示为本地时间 */
function formatTime(text: string | null): string {
  if (!text) return '—'
  const date = new Date(text)
  if (Number.isNaN(date.getTime())) return text
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

async function load(): Promise<void> {
  loading.value = true
  error.value = ''
  try {
    const result = await getFans(page.value, size)
    rows.value = result.data || []
    total.value = result.total || 0
  } catch (e) {
    error.value = e instanceof Error ? e.message : '粉丝列表加载失败'
    ElMessage.error(error.value)
  } finally {
    loading.value = false
  }
}

function handlePageChange(current: number): void {
  page.value = current
  load()
}

onMounted(() => {
  mq = window.matchMedia('(width <= 640px)')
  isNarrow.value = mq.matches
  mq.addEventListener('change', handleWidthChange)
  load()
})

onBeforeUnmount(() => {
  mq?.removeEventListener('change', handleWidthChange)
})
</script>

<template>
  <div class="page" v-loading="loading">
    <div class="page-head">
      <span class="page-title">粉丝管理</span>
      <span class="page-total">共 {{ total }} 位粉丝</span>
    </div>

    <div class="panel">
      <el-empty v-if="!rows.length && !loading && !error" description="暂无粉丝" />
      <el-empty v-if="!rows.length && !loading && error" :description="error" />
      <el-table v-if="rows.length" :data="rows" class="fan-table">
        <el-table-column prop="fans_name" label="粉丝昵称" min-width="220" show-overflow-tooltip />
        <el-table-column prop="level" label="等级" width="90" />
        <el-table-column v-if="!isNarrow" label="关注时间" width="180">
          <template #default="{ row }">{{ formatTime(row.created_time) }}</template>
        </el-table-column>
        <el-table-column label="互相关注" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.is_follow" type="success" size="small">已互关</el-tag>
            <span v-else class="muted">未关注</span>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-if="rows.length"
        class="pager"
        layout="total, prev, pager, next"
        :total="total"
        :page-size="size"
        :current-page="page"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
}
.page-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}
.page-title {
  font-size: var(--font-title);
  font-weight: 600;
  color: var(--text-title);
}
.page-total {
  font-size: var(--font-small);
  color: var(--text-caption);
}
.panel {
  background: var(--surface-card);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  padding: var(--space-5);
}
.fan-table {
  width: 100%;
}
.muted {
  color: var(--text-caption);
}
.pager {
  margin-top: var(--space-4);
  justify-content: flex-end;
}
@media (width <= 640px) {
  .page-head {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--space-2);
  }
}
</style>
