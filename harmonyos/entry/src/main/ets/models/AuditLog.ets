/**
 * 审计日志
 * 字段名严格与后端 @JsonProperty 中文字段名一致（entity/AuditLog.java）
 * operatorId/operationType 无 @JsonProperty，JSON 字段名为英文
 * design.md §6.2.15
 */
export interface AuditLog {
  记录标识: string;
  operatorId: string;
  操作人: string;
  operationType: string;
  操作内容: string;
  IP: string;
  操作时间: string;
}