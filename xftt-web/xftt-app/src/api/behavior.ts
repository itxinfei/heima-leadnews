import { request } from '../utils/request'
import { getEquipmentId } from '../utils/device'

/**
 * 行为上传：路径与参数对齐 xftt-behavior 服务 BehaviorController 现有约定
 * 点赞：POST /api/v1/behavior/like_behavior，operation 0 点赞 / 1 取消点赞
 * 阅读：POST /api/v1/behavior/read_behavior
 * 不喜欢：POST /api/v1/behavior/unlike_behavior（APP-F18），type=0 不喜欢 / 1 取消
 */
export function uploadLikesBehavior(entryId: number | string, operation: 0 | 1): Promise<void> {
  return request<void>('/v1/behavior/like_behavior', {
    method: 'POST',
    data: { equipmentId: getEquipmentId(), entryId, type: 0, operation } as unknown,
  })
}

export function uploadReadBehavior(articleId: number | string): Promise<void> {
  return request<void>('/v1/behavior/read_behavior', {
    method: 'POST',
    data: {
      equipmentId: getEquipmentId(),
      articleId,
      count: 1,
      readDuration: 0,
      percentage: 100,
      loadDuration: 0,
    } as unknown,
    silent: true,
  })
}

/** APP-F18：不感兴趣上报（type=0） */
export function uploadUnlikesBehavior(articleId: number | string, type: 0 | 1 = 0): Promise<void> {
  return request<void>('/v1/behavior/unlike_behavior', {
    method: 'POST',
    data: { equipmentId: getEquipmentId(), articleId, type } as unknown,
  })
}

/** 详情页互动状态回显（BE-F02）：islike / isunlike / iscollection / isfollow，失败静默 */
export interface ArticleBehaviorState {
  islike?: boolean
  isunlike?: boolean
  iscollection?: boolean
  isfollow?: boolean
}

export function loadArticleBehavior(articleId: number, authorId?: number): Promise<ArticleBehaviorState> {
  return request<ArticleBehaviorState>('/v1/article/load_article_behavior', {
    method: 'POST',
    data: { equipmentId: getEquipmentId(), articleId, authorId } as unknown,
    silent: true,
  })
}
