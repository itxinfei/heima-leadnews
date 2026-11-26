<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { delChannel, getChannelList, saveChannel } from '../../api/channel'
import type { Channel, ChannelPayload } from '../../api/channel'

const isLoading = ref(false)
const rows = ref<Channel[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增频道')
const editingId = ref<number | null>(null)

const form = reactive<ChannelPayload>({
  name: '',
  description: '',
  is_default: false,
  status: true,
  ord: 0,
})

async function loadChannels(): Promise<void> {
  isLoading.value = true
  try {
    rows.value = (await getChannelList()) || []
  } finally {
    isLoading.value = false
  }
}

function handleCreate(): void {
  editingId.value = null
  dialogTitle.value = '新增频道'
  Object.assign(form, { name: '', description: '', is_default: false, status: true, ord: 0 })
  dialogVisible.value = true
}

function handleEdit(row: Channel): void {
  editingId.value = row.id
  dialogTitle.value = '编辑频道'
  Object.assign(form, {
    id: row.id,
    name: row.name,
    description: row.description ?? '',
    is_default: row.is_default ?? false,
    status: row.status ?? true,
    ord: row.ord ?? 0,
  })
  dialogVisible.value = true
}

async function handleSubmit(): Promise<void> {
  if (!form.name.trim()) {
    ElMessage.warning('请输入频道名称')
    return
  }
  await saveChannel({ ...form })
  ElMessage.success(editingId.value ? '编辑成功' : '新增成功')
  dialogVisible.value = false
  await loadChannels()
}

async function handleDelete(row: Channel): Promise<void> {
  try {
    await ElMessageBox.confirm(`确认删除频道「${row.name}」？被文章引用时不可删除`, '删除确认', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }
  try {
    await delChannel(row.id)
  } catch {
    return // request 已统一提示错误
  }
  ElMessage.success('删除成功')
  await loadChannels()
}

onMounted(() => {
  loadChannels()
})
</script>

<template>
  <el-card>
    <div class="channel-toolbar">
      <span class="title">频道管理</span>
      <el-button type="primary" @click="handleCreate">新增频道</el-button>
    </div>
    <el-table v-loading="isLoading" :data="rows" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="名称" min-width="140" />
      <el-table-column prop="description" label="描述" min-width="200" />
      <el-table-column prop="ord" label="排序" width="90" />
      <el-table-column label="默认" width="90">
        <template #default="{ row }">{{ row.is_default ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status ? 'success' : 'info'">{{ row.status ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px">
      <el-form label-width="80px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" maxlength="10" placeholder="频道名称（≤10 字）" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" maxlength="50" placeholder="频道描述" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.ord" :min="0" :max="99" />
        </el-form-item>
        <el-form-item label="默认频道">
          <el-switch v-model="form.is_default" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.status" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<style scoped>
.channel-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-4);
}
.channel-toolbar .title {
  font-size: var(--font-block);
  font-weight: 600;
}
</style>
