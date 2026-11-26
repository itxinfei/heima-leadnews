<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteMenu, getMenuList, saveMenu } from '../../api/admin'
import type { MenuItem } from '../../types/api'

const isLoading = ref(false)
const rows = ref<MenuItem[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref<number | string | null>(null)
const form = reactive<{
  id?: number | string
  name: string
  code: string
  parent_id: number | string | null
}>({
  id: undefined,
  name: '',
  code: '',
  parent_id: null,
})

/** 上级菜单名回显 */
const nameMap = computed(() => {
  const map = new Map<number | string, string>()
  rows.value.forEach((item) => map.set(item.id, item.name))
  return map
})

function parentLabel(id: number | string | null): string {
  if (id === null || id === undefined) return '顶级'
  return nameMap.value.get(id) || `${id}`
}

/** 上级候选（编辑时排除自身，避免自引用） */
const parentOptions = computed(() =>
  rows.value
    .filter((item) => item.id !== currentId.value)
    .map((item) => ({ value: item.id, label: item.name })),
)

async function loadMenus(): Promise<void> {
  isLoading.value = true
  try {
    rows.value = await getMenuList()
  } finally {
    isLoading.value = false
  }
}

function openCreate(): void {
  isEdit.value = false
  currentId.value = null
  form.id = undefined
  form.name = ''
  form.code = ''
  form.parent_id = null
  dialogVisible.value = true
}

function openEdit(row: MenuItem): void {
  isEdit.value = true
  currentId.value = row.id
  form.id = row.id
  form.name = row.name
  form.code = row.code
  form.parent_id = row.parent_id
  dialogVisible.value = true
}

async function handleSave(): Promise<void> {
  if (!form.name.trim()) {
    ElMessage.warning('请输入菜单名称')
    return
  }
  // id 为空走新增，否则覆盖式更新（parent_id 传 null 即置为顶级）
  await saveMenu({ ...form })
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadMenus()
}

async function handleDelete(id: number): Promise<void> {
  await ElMessageBox.confirm('删除后不可恢复，确认删除该菜单？', '提示', { type: 'warning' })
  await deleteMenu(id)
  ElMessage.success('删除成功')
  loadMenus()
}

onMounted(() => {
  loadMenus()
})
</script>

<template>
  <el-card>
    <el-button type="primary" class="menu-add" @click="openCreate">新增菜单</el-button>
    <el-table v-loading="isLoading" :data="rows" border>
      <el-table-column prop="name" label="菜单名称" min-width="160" />
      <el-table-column prop="code" label="编码" min-width="120" />
      <el-table-column label="上级" min-width="140">
        <template #default="{ row }">{{ parentLabel(row.parent_id) }}</template>
      </el-table-column>
      <el-table-column prop="created_time" label="创建时间" min-width="180" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑菜单' : '新增菜单'" width="420px">
      <el-form label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="form.name" placeholder="如：内容管理" />
        </el-form-item>
        <el-form-item label="编码">
          <el-input v-model="form.code" placeholder="如：content" />
        </el-form-item>
        <el-form-item label="上级">
          <el-select v-model="form.parent_id" clearable placeholder="顶级">
            <el-option v-for="opt in parentOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<style scoped>
.menu-add {
  margin-bottom: var(--space-4);
}
</style>
