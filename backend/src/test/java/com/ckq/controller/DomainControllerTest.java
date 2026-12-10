package com.ckq.controller;

import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.dto.KnowledgePointDetailDTO;
import com.ckq.dto.KnowledgeTopicNode;
import com.ckq.entity.Domain;
import com.ckq.enums.Status;
import com.ckq.service.DomainService;
import com.ckq.service.KnowledgePointService;
import com.ckq.service.KnowledgeTopicService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * DomainController 单元测试（FR-01.1 ~ FR-01.6）
 * 使用 MockMvc 独立 setup，不启动 Spring 容器
 */
@ExtendWith(MockitoExtension.class)
public class DomainControllerTest {

    @Mock
    private DomainService domainService;

    @Mock
    private KnowledgeTopicService knowledgeTopicService;

    @Mock
    private KnowledgePointService knowledgePointService;

    @InjectMocks
    private DomainController domainController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(domainController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // 测试场景：领域列表分页返回
    @Test
    void shouldReturnDomainList_whenListDomains() throws Exception {
        Domain domain = new Domain();
        domain.setDomainId("D-001");
        domain.setDomainName("操作系统");
        domain.setDescription("描述");
        domain.setSortOrder(1);
        domain.setStatus(Status.上架);
        when(domainService.listVisibleDomains()).thenReturn(Collections.singletonList(domain));

        mockMvc.perform(get("/api/v1/domains"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.list[0].domainId").value("D-001"))
                .andExpect(jsonPath("$.list[0].domainName").value("操作系统"));
    }

    // 测试场景：领域详情返回
    @Test
    void shouldReturnDomain_whenGetDomain() throws Exception {
        Domain domain = new Domain();
        domain.setDomainId("D-001");
        domain.setDomainName("操作系统");
        when(domainService.getDomain("D-001")).thenReturn(domain);

        mockMvc.perform(get("/api/v1/domains/D-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.domainId").value("D-001"))
                .andExpect(jsonPath("$.domainName").value("操作系统"));
    }

    // 测试场景：领域不存在时返回 404
    @Test
    void shouldReturn404_whenGetDomainNotFound() throws Exception {
        when(domainService.getDomain("D-999")).thenThrow(new ResourceNotFoundException("领域不存在"));

        mockMvc.perform(get("/api/v1/domains/D-999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("404"))
                .andExpect(jsonPath("$.message").value("领域不存在"));
    }

    // 测试场景：领域知识主题树返回
    @Test
    void shouldReturnTopicTree_whenGetTopics() throws Exception {
        KnowledgeTopicNode node = new KnowledgeTopicNode();
        node.setTopicId("T-001");
        node.setTopicName("进程管理");
        node.setLevel(1);
        node.setChildren(Collections.emptyList());
        node.setKnowledgePoints(Collections.emptyList());
        doNothing().when(domainService).checkDomainExists("D-001");
        when(knowledgeTopicService.buildTopicTree("D-001")).thenReturn(Collections.singletonList(node));

        mockMvc.perform(get("/api/v1/domains/D-001/topics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].topicId").value("T-001"))
                .andExpect(jsonPath("$[0].topicName").value("进程管理"));
    }

    // 测试场景：领域不存在时主题树返回 404
    @Test
    void shouldReturn404_whenGetTopicsDomainNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("领域不存在")).when(domainService).checkDomainExists("D-999");

        mockMvc.perform(get("/api/v1/domains/D-999/topics"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("404"));
        verify(knowledgeTopicService, never()).buildTopicTree(any());
    }

    // 测试场景：知识点详情返回
    @Test
    void shouldReturnKnowledgePointDetail_whenGetKnowledgePoint() throws Exception {
        KnowledgePointDetailDTO dto = new KnowledgePointDetailDTO();
        dto.setKnowledgePointId("KP-001");
        dto.setTitle("进程同步");
        dto.setContent("正文");
        dto.setConceptTags(java.util.Collections.singletonList("互斥"));
        when(knowledgePointService.getDetail("KP-001")).thenReturn(dto);

        mockMvc.perform(get("/api/v1/knowledge-points/KP-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.knowledgePointId").value("KP-001"))
                .andExpect(jsonPath("$.title").value("进程同步"));
    }

    // 测试场景：知识点不存在时返回 404
    @Test
    void shouldReturn404_whenGetKnowledgePointNotFound() throws Exception {
        when(knowledgePointService.getDetail("KP-999")).thenThrow(new ResourceNotFoundException("知识点不存在"));

        mockMvc.perform(get("/api/v1/knowledge-points/KP-999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("404"));
    }
}