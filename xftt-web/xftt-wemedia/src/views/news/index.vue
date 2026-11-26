<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteNews, downOrUp, getPage } from '../../api/news'
import { NEWS_STATUS_TEXT } from '../../types/api'
import type { NewsItem } from '../../types/api'

const isLoading = ref(false)
const total = ref(0)
const query = reactive({ page: 1, size: 10, title: '' })
const rows = ref<NewsItem[]>([])

async function loadNews(): Promise<void> {
  isLoading.value = true
  try {
    const result = await getPage({ ...query })
    rows.value = result.data || []
    total.value = result.total || 0
  } finally {
    isLoading.value = false
  }
}

function handleSearch(): void {
  query.page = 1
  loadNews()
}

async function handleDelete(id: number): Promise<void> {
  try {
    await ElMessageBox.confirm('确认删除该文章？已发布/审核通过的文章不可删除', '删除确认', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }
  await deleteNews(id)
  ElMessage.success('删除成功')
  await loadNews()
}

async function handleDownOrUp(row: NewsItem): Promise<void> {
  // 8 审核通过 -> 上架为 9；9 已发布 -> 下架为 8
  const target = row.status === 8 ? 9 : 8
  const actionText = target === 9 ? '上架' : '下架'
  try {
    await ElMessageBox.confirm(`确认${actionText}该文章？`, `${actionText}确认`, {
      confirmButtonText: actionText,
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }
  await downOrUp(row.id, target)
  ElMessage.success(`${actionText}成功`)
  await loadNews()
}

onMounted(() => {
  loadNews()
})
</script>

<template>
  <el-card>
    <el-form inline @submit.prevent="handleSearch">
      <el-form-item>
        <el-input v-model="query.title" placeholder="文章标题" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="isLoading" :data="rows" border>
      <el-table-column prop="title" label="标题" min-width="240" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">{{ NEWS_STATUS_TEXT[row.status] ?? row.status }}</template>
      </el-table-column>
      <el-table-column prop="create_time" label="创建时间" width="180" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
          <el-button v-if="row.status === 8" link type="primary" @click="handleDownOrUp(row)">上架</el-button>
          <el-button v-else-if="row.status === 9" link type="warning" @click="handleDownOrUp(row)">下架</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-model:current-page="query.page"
      class="news-page"
      layout="total, prev, pager, next"
      :page-size="query.size"
      :total="total"
      @current-change="loadNews"
    />
  </el-card>
</template>

<style scoped>
.news-page {
  margin-top: var(--space-4);
  justify-content: flex-end;
}
</style>
