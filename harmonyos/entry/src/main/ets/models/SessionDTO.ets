/**
 * 会话状态 DTO
 * 字段名严格与后端 @JsonProperty 中文字段名一致（SessionDTO.java）
 * design.md §6.2.12
 */
export interface SessionDTO {
  用户标识: string;
  角色: string;
  状态: string;
}

/**
 * 通用成功响应
 * 字段名与后端 SuccessResponse.java 一致（success 英文，无 @JsonProperty）
 */
export interface SuccessResponse {
  success: boolean;
}

/**
 * 创建资源响应（标识）
 * 字段名与后端 IdResponse.java 一致（IdResponse.java）
 */
export interface IdResponse {
  标识: string;
}

/**
 * 用户状态更新请求
 * 字段名与后端 StatusUpdateRequest.java 一致
 */
export interface StatusUpdateRequest {
  status: string;
}