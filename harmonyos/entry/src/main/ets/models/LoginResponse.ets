/**
 * 登录请求
 * 字段名与后端 LoginRequest.java 一致（username/password 英文，无 @JsonProperty）
 * design.md §6.2.12
 */
export interface LoginRequest {
  username: string;
  password: string;
}

/**
 * 登录响应
 * 字段名严格与后端 @JsonProperty 中文字段名一致（LoginResponse.java）
 * token 无 @JsonProperty，JSON 字段名为英文 "token"
 * design.md §6.2.12
 */
export interface LoginResponse {
  token: string;
  用户标识: string;
  角色: string;
}