import { defineStore } from 'pinia'
import { ref } from 'vue'
import { clearToken, getToken, setToken } from '../utils/request'

export const useUserStore = defineStore('user', () => {
  // 后端 id 为加密串，统一按 string 处理
  const userId = ref<string>('')
  const nickName = ref<string>('')
  const avatar = ref<string>('')
  const isAuthenticated = ref<boolean>(!!getToken())

  function applyLogin(token: string, id: string | number, name?: string): void {
    setToken(token)
    userId.value = String(id ?? '')
    nickName.value = name || ''
    isAuthenticated.value = true
  }

  /** 资料编辑后同步本地展示信息 */
  function updateProfile(name?: string, image?: string): void {
    if (name !== undefined) nickName.value = name
    if (image !== undefined) avatar.value = image
  }

  function logout(): void {
    clearToken()
    userId.value = ''
    nickName.value = ''
    avatar.value = ''
    isAuthenticated.value = false
  }

  return { userId, nickName, avatar, isAuthenticated, applyLogin, updateProfile, logout }
})
