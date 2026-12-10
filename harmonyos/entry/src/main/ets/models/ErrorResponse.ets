/**
 * 统一错误响应
 * 字段名与后端 ErrorResponse.java 一致（code/message/details 英文，无 @JsonProperty）
 * design.md §6.2.16
 */
export interface ErrorResponse {
  code: string;
  message: string;
  details: object | null;
}