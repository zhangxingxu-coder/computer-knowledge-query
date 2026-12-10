package com.ckq.service;

import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.entity.Domain;
import com.ckq.enums.Status;
import com.ckq.mapper.DomainMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * DomainService 单元测试（FR-01.1 / FR-01.6）
 * 使用 Mockito mock Mapper，不启动 Spring 容器
 */
@ExtendWith(MockitoExtension.class)
public class DomainServiceTest {

    @Mock
    private DomainMapper domainMapper;

    @InjectMocks
    private DomainService domainService;

    private Domain visibleDomain;

    @BeforeEach
    void setUp() {
        visibleDomain = new Domain();
        visibleDomain.setDomainId("D-001");
        visibleDomain.setDomainName("操作系统");
        visibleDomain.setDescription("操作系统领域描述");
        visibleDomain.setSortOrder(1);
        visibleDomain.setStatus(Status.上架);
    }

    // 测试场景：查询上架领域列表，仅返回上架领域
    @Test
    void shouldReturnVisibleDomains_whenListVisibleDomains() {
        when(domainMapper.selectList(any())).thenReturn(Collections.singletonList(visibleDomain));

        List<Domain> result = domainService.listVisibleDomains();

        assertEquals(1, result.size());
        assertEquals("D-001", result.get(0).getDomainId());
        assertEquals(Status.上架, result.get(0).getStatus());
        verify(domainMapper).selectList(any());
    }

    // 测试场景：无上架领域时返回空列表
    @Test
    void shouldReturnEmpty_whenNoVisibleDomain() {
        when(domainMapper.selectList(any())).thenReturn(Collections.emptyList());

        List<Domain> result = domainService.listVisibleDomains();

        assertEquals(0, result.size());
        verify(domainMapper).selectList(any());
    }

    // 测试场景：领域存在时返回领域详情
    @Test
    void shouldReturnDomain_whenGetDomainExists() {
        when(domainMapper.selectById("D-001")).thenReturn(visibleDomain);

        Domain result = domainService.getDomain("D-001");

        assertEquals("D-001", result.getDomainId());
        assertEquals("操作系统", result.getDomainName());
        verify(domainMapper).selectById("D-001");
    }

    // 测试场景：领域不存在时抛出 404 资源不存在异常
    @Test
    void shouldThrowResourceNotFound_whenGetDomainNotFound() {
        when(domainMapper.selectById("D-999")).thenReturn(null);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> domainService.getDomain("D-999"));

        assertEquals("领域不存在", ex.getMessage());
    }

    // 测试场景：校验领域存在性通过时不抛异常
    @Test
    void shouldNotThrow_whenCheckDomainExists() {
        when(domainMapper.selectById("D-001")).thenReturn(visibleDomain);

        domainService.checkDomainExists("D-001");

        verify(domainMapper).selectById("D-001");
    }

    // 测试场景：校验领域不存在时抛出 404 资源不存在异常
    @Test
    void shouldThrowResourceNotFound_whenCheckDomainNotExists() {
        when(domainMapper.selectById("D-999")).thenReturn(null);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> domainService.checkDomainExists("D-999"));

        assertEquals("领域不存在", ex.getMessage());
    }
}