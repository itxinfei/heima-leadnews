<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  deleteRole,
  getMenuList,
  getRoleAuth,
  getRoleList,
  saveRole,
  saveRoleAuth,
} from '../../api/admin'
import type { MenuItem, RoleItem } from '../../types/api'

interface MenuNode {
  id: number | string
  name: string
  children: MenuNode[]
}

const isLoading = ref(false)
const rows = ref<RoleItem[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref<number | string | null>(null)
// is_enable 回显为 boolean（后端 Boolean），提交时按数字语义传 1/0
const form = reactive<{ id?: number | string; name: string; description: string; is_enable: number | boolean }>({
  id: undefined,
  name: '',
  description: '',
  is_enable: 1,
})

// ---------- 授权 ----------
const menus = ref<MenuItem[]>([])
const authVisible = ref(false)
const authRole = ref<RoleItem | null>(null)
const treeRef = ref()
const treeData = ref<MenuNode[]>([])

/** 按 parent_id 组树，parent_id 为空即顶级 */
function buildTree(list: MenuItem[]): MenuNode[] {
  const nodes = new Map<number | string, MenuNode>()
  list.forEach((item) => nodes.set(item.id, { id: item.id, name: item.name, children: [] }))
  const roots: MenuNode[] = []
  list.forEach((item) => {
    const node = nodes.get(item.id)!
    if (item.parent_id !== null && item.parent_id !== undefined && nodes.has(item.parent_id)) {
      nodes.get(item.parent_id)!.children.push(node)
    } else {
      roots.push(node)
    }
  })
  return roots
}

async function loadMenus(): Promise<void> {
  menus.value = await getMenuList()
  treeData.value = buildTree(menus.value)
}

async function openAuth(row: RoleItem): Promise<void> {
  authRole.value = row
  authVisible.value = true
  if (!menus.value.length) {
    await loadMenus()
  }
  const checked = await getRoleAuth(row.id)
  await nextTick()
  treeRef.value?.setCheckedKeys(checked)
}

async function handleAuthSave(): Promise<void> {
  if (!authRole.value) return
  // 树节点 key 即列表接口返回的 id（密文串），原样回传由后端解密
  const checked = (treeRef.value?.getCheckedKeys() ?? []) as Array<number | string>
  await saveRoleAuth(authRole.value.id, checked)
  ElMessage.success('授权已保存')
  authVisible.value = false
}

// ---------- 角色 CRUD ----------
async function loadRoles(): Promise<void> {
  isLoading.value = true
  try {
    rows.value = await getRoleList()
  } finally {
    isLoading.value = false
  }
}

function openCreate(): void {
  isEdit.value = false
  currentId.value = null
  form.id = undefined
  form.name = ''
  form.description = ''
  form.is_enable = 1
  dialogVisible.value = true
}

function openEdit(row: RoleItem): void {
  isEdit.value = true
  currentId.value = row.id
  form.id = row.id
  form.name = row.name
  form.description = row.description
  form.is_enable = row.is_enable
  dialogVisible.value = true
}

async function handleSave(): Promise<void> {
  if (!form.name.trim()) {
    ElMessage.warning('请输入角色名称')
    return
  }
  // id 为空走新增，否则覆盖式更新
  await saveRole({ ...form })
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadRoles()
}

async function handleDelete(id: number): Promise<void> {
  await ElMessageBox.confirm('删除后不可恢复，确认删除该角色？', '提示', { type: 'warning' })
  await deleteRole(id)
  ElMessage.success('删除成功')
  loadRoles()
}

onMounted(() => {
  loadRoles()
})
</script>

<template>
  <el-card>
    <el-button type="primary" class="role-add" @click="openCreate">新增角色</el-button>
    <el-table v-loading="isLoading" :data="rows" border>
      <el-table-column prop="name" label="角色名称" min-width="140" />
      <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.is_enable ? 'success' : 'info'">
            {{ row.is_enable ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="created_time" label="创建时间" min-width="180" />
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button link type="primary" @click="openAuth(row)">授权</el-button>
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑角色' : '新增角色'" width="420px">
      <el-form label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="form.name" placeholder="如：运营" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" placeholder="角色职责说明" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.is_enable">
            <el-option :value="1" label="启用" />
            <el-option :value="0" label="禁用" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="authVisible" :title="`授权 - ${authRole?.name ?? ''}`" width="460px">
      <el-tree
        ref="treeRef"
        :data="treeData"
        node-key="id"
        :props="{ label: 'name', children: 'children' }"
        show-checkbox
        default-expand-all
      />
      <template #footer>
        <el-button @click="authVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAuthSave">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<style scoped>
.role-add {
  margin-bottom: var(--space-4);
}
</style>
