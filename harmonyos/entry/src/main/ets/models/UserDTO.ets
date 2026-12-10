/**
 * 用户 DTO
 * 字段名严格与后端 @JsonProperty 中文字段名一致（UserDTO.java）
 * design.md §6.2.13
 */
export interface UserDTO {
  用户标识: string;
  账号: string;
  角色: string;
  状态: string;
  创建时间: string;
}

/**
 * 创建用户请求
 * 字段名与后端 CreateUserRequest.java 一致（username/password/role 英文，无 @JsonProperty）
 */
export interface CreateUserRequest {
  username: string;
  password: string;
  role: string;
}