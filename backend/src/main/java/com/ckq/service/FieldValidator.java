package com.ckq.service;

import com.ckq.dto.KnowledgePointCreateDTO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

/**
 * 字段完整性校验器：返回缺失字段列表
 * FR-06.4 / T-016
 */
@Component
public class FieldValidator {

    /**
     * 校验知识点必填字段，返回缺失字段名称列表
     */
    public java.util.List<String> validateKnowledgePoint(KnowledgePointCreateDTO dto) {
        java.util.List<String> missing = new ArrayList<>();
        if (dto.getTitle() == null || dto.getTitle().isBlank()) {
            missing.add("知识点标题");
        }
        if (dto.getDomainId() == null || dto.getDomainId().isBlank()) {
            missing.add("所属领域标识");
        }
        if (dto.getContent() == null || dto.getContent().isBlank()) {
            missing.add("知识内容正文");
        }
        return missing;
    }
}