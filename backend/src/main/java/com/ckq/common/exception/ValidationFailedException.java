package com.ckq.common.exception;

import java.util.List;

/**
 * 字段完整性校验失败异常（400）
 * 内容管理录入/编辑时必填字段缺失抛出，返回缺失字段明细
 */
public class ValidationFailedException extends BusinessException {

    public ValidationFailedException(String message, List<String> missingFields) {
        super("400", message, missingFields);
    }

    public ValidationFailedException(String message) {
        super("400", message);
    }
}