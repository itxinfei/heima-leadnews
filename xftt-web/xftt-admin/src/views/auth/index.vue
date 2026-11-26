<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAuthList, reviewAuth } from '../../api/admin'
import type { AuthUserItem } from '../../types/api'

const isLoading = ref(false)
const rows = ref<AuthUserItem[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
/** null = 全部 */
const statusFilter = ref<number | null>(null)

const STATUS_TEXT: Record<number, string> = {
  0: '未认证',
  1: '待审核',
  2: '已通过',
  3: '已驳回',
}
const STATUS_TYPE: Record<number, 'info' | 'warning' | 'success' | 'danger'> = {
  0: 'info',
  1: 'warning',
  2: 'success',
  3: 'danger',
}

async function load(): Promise<void> {
  isLoading.value = true
  try {
    const result = await getAuthList({ page: page.value, size: size.value, status: statusFilter.value })
    rows.value = result.rows || []
    total.value = result.total || 0
  } finally {
    isLoading.value = false
  }
}

function onFilterChange(): void {
  page.value = 1
  load()
}

async function handleApprove(row: AuthUserItem): Promise<void> {
  await reviewAuth(row.id, 2)
  ElMessage.success(`已通过 ${row.name} 的实名认证`)
  load()
}

async function handleReject(row: AuthUserItem): Promise<void> {
  try {
    const { value } = await ElMessageBox.prompt('请输入驳回原因', `驳回 ${row.name} 的实名认证`, {
      confirmButtonText: '确定驳回',
      cancelButtonText: '取消',
      inputPlaceholder: '例如：证件照片不清晰',
      inputValidator: (v: string) => (v && v.trim() ? true : '驳回原因不能为空'),
    })
    await reviewAuth(row.id, 3, value.trim())
    ElMessage.success(`已驳回 ${row.name} 的实名认证`)
    load()
  } catch (err) {
    // 用户取消或校验失败，忽略
    if (err !== 'cancel') console.warn(err)
  }
}

onMounted(() => {
  load()
})
</script>

<template>
  <el-card>
    <div class="auth-toolbar">
      <el-radio-group v-model="statusFilter" @change="onFilterChange">
        <el-radio-button :value="null">全部</el-radio-button>
        <el-radio-button :value="0">未认证</el-radio-button>
        <el-radio-button :value="1">待审核</el-radio-button>
        <el-radio-button :value="2">已通过</el-radio-button>
        <el-radio-button :value="3">已驳回</el-radio-button>
      </el-radio-group>
    </div>

    <el-table v-loading="isLoading" :data="rows" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="用户名" min-width="160" />
      <el-table-column prop="phone" label="手机号" min-width="140" />
      <el-table-column label="认证状态" width="120">
        <template #default="{ row }">
          <el-tag :type="STATUS_TYPE[row.is_certification] ?? 'info'">
            {{ STATUS_TEXT[row.is_certification] ?? row.is_certification }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <template v-if="row.is_certification === 1">
            <el-button link type="success" @click="handleApprove(row)">通过</el-button>
            <el-button link type="danger" @click="handleReject(row)">驳回</el-button>
          </template>
          <span v-else class="auth-muted">—</span>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-if="total > size"
      class="auth-pager"
      layout="total, prev, pager, next"
      :total="total"
      :page-size="size"
      :current-page="page"
      @current-change="(p: number) => { page = p; load() }"
    />
  </el-card>
</template>

<style scoped>
.auth-toolbar {
  margin-bottom: var(--space-4);
}
.auth-muted {
  color: var(--el-text-color-placeholder);
}
.auth-pager {
  margin-top: var(--space-4);
  justify-content: flex-end;
}
</style>
