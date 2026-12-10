package com.ckq.service;

import com.ckq.dto.KnowledgePointCreateDTO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * FieldValidator 单元测试（FR-06.4）
 * 覆盖知识点必填字段校验：标题/领域/正文缺失与空白
 */
public class FieldValidatorTest {

    private final FieldValidator fieldValidator = new FieldValidator();

    // 测试场景：所有必填字段均存在时返回空缺失列表
    @Test
    void shouldReturnEmpty_whenAllFieldsPresent() {
        KnowledgePointCreateDTO dto = new KnowledgePointCreateDTO();
        dto.setTitle("标题");
        dto.setDomainId("D-001");
        dto.setContent("正文");

        List<String> missing = fieldValidator.validateKnowledgePoint(dto);

        assertTrue(missing.isEmpty());
    }

    // 测试场景：标题缺失时返回"知识点标题"
    @Test
    void shouldReturnTitleMissing_whenTitleNull() {
        KnowledgePointCreateDTO dto = new KnowledgePointCreateDTO();
        dto.setDomainId("D-001");
        dto.setContent("正文");

        List<String> missing = fieldValidator.validateKnowledgePoint(dto);

        assertEquals(1, missing.size());
        assertEquals("知识点标题", missing.get(0));
    }

    // 测试场景：标题为空白时视为缺失
    @Test
    void shouldReturnTitleMissing_whenTitleBlank() {
        KnowledgePointCreateDTO dto = new KnowledgePointCreateDTO();
        dto.setTitle("   ");
        dto.setDomainId("D-001");
        dto.setContent("正文");

        List<String> missing = fieldValidator.validateKnowledgePoint(dto);

        assertTrue(missing.contains("知识点标题"));
    }

    // 测试场景：领域标识缺失时返回"所属领域标识"
    @Test
    void shouldReturnDomainMissing_whenDomainIdNull() {
        KnowledgePointCreateDTO dto = new KnowledgePointCreateDTO();
        dto.setTitle("标题");
        dto.setContent("正文");

        List<String> missing = fieldValidator.validateKnowledgePoint(dto);

        assertEquals(1, missing.size());
        assertEquals("所属领域标识", missing.get(0));
    }

    // 测试场景：正文缺失时返回"知识内容正文"
    @Test
    void shouldReturnContentMissing_whenContentNull() {
        KnowledgePointCreateDTO dto = new KnowledgePointCreateDTO();
        dto.setTitle("标题");
        dto.setDomainId("D-001");

        List<String> missing = fieldValidator.validateKnowledgePoint(dto);

        assertEquals(1, missing.size());
        assertEquals("知识内容正文", missing.get(0));
    }

    // 测试场景：所有必填字段缺失时返回全部三项
    @Test
    void shouldReturnAllThree_whenAllFieldsMissing() {
        KnowledgePointCreateDTO dto = new KnowledgePointCreateDTO();

        List<String> missing = fieldValidator.validateKnowledgePoint(dto);

        assertEquals(3, missing.size());
        assertTrue(missing.contains("知识点标题"));
        assertTrue(missing.contains("所属领域标识"));
        assertTrue(missing.contains("知识内容正文"));
    }
}