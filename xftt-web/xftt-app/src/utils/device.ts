/**
 * 设备标识：行为上报（点赞/不喜欢/阅读）要求 equipmentId，未登录时也必须携带。
 * 规则：首次生成后持久化到本地存储，后续复用；明文数字即可（后端支持密文/明文入参）。
 */
const EQUIPMENT_KEY = 'xftt-equipment-id'

export function getEquipmentId(): number {
  let id = Number(uni.getStorageSync(EQUIPMENT_KEY))
  if (!id || !Number.isFinite(id)) {
    // 9 位随机数，避免与真实用户 id 段冲突
    id = 100000000 + Math.floor(Math.random() * 899999999)
    uni.setStorageSync(EQUIPMENT_KEY, String(id))
  }
  return id
}
