package com.ckq.service;

import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.dto.BreadcrumbItem;
import com.ckq.dto.KnowledgePointDetailDTO;
import com.ckq.dto.KnowledgePointRefDTO;
import com.ckq.entity.Domain;
import com.ckq.entity.KnowledgePoint;
import com.ckq.enums.Status;
import com.ckq.mapper.DomainMapper;
import com.ckq.mapper.KnowledgePointMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * KnowledgePointService 单元测试（FR-01.3 / FR-01.5）
 * 覆盖知识点详情查询、关联推荐（≥3 条，不足同领域补充）、下架过滤
 */
@ExtendWith(MockitoExtension.class)
public class KnowledgePointServiceTest {

    @Mock
    private KnowledgePointMapper knowledgePointMapper;

    @Mock
    private DomainMapper domainMapper;

    @Mock
    private BreadcrumbBuilder breadcrumbBuilder;

    @InjectMocks
    private KnowledgePointService knowledgePointService;

    private Domain domain;
    private KnowledgePoint kp;
    private List<BreadcrumbItem> breadcrumb;

    @BeforeEach
    void setUp() {
        domain = new Domain();
        domain.setDomainId("D-001");
        domain.setDomainName("操作系统");
        domain.setStatus(Status.上架);

        kp = new KnowledgePoint();
        kp.setKnowledgePointId("KP-001");
        kp.setTitle("进程同步");
        kp.setDomainId("D-001");
        kp.setCourseId("C-001");
        kp.setTopicId("T-001");
        kp.setContent("进程同步正文");
        kp.setConceptTags("[\"互斥\",\"同步\"]");
        kp.setRelatedKnowledgePointIds("[\"R-001\",\"R-002\"]");
        kp.setStatus(Status.上架);

        breadcrumb = Arrays.asList(
                new BreadcrumbItem("domain", "D-001", "操作系统"),
                new BreadcrumbItem("knowledge_point", "KP-001", "进程同步"));
    }

    // 测试场景：知识点详情查询成功，含面包屑与关联推荐（不足 3 条时同领域补充至 3 条）
    @Test
    void shouldReturnDetailWithBreadcrumbAndRelated_whenGetDetailExists() {
        KnowledgePoint r1 = new KnowledgePoint();
        r1.setKnowledgePointId("R-001");
        r1.setTitle("死锁");
        r1.setDomainId("D-001");
        r1.setStatus(Status.上架);

        KnowledgePoint r2 = new KnowledgePoint();
        r2.setKnowledgePointId("R-002");
        r2.setTitle("饥饿");
        r2.setDomainId("D-001");
        r2.setStatus(Status.下架);

        KnowledgePoint s1 = new KnowledgePoint();
        s1.setKnowledgePointId("S-001");
        s1.setTitle("同域知识点1");
        s1.setDomainId("D-001");
        s1.setStatus(Status.上架);

        KnowledgePoint s2 = new KnowledgePoint();
        s2.setKnowledgePointId("S-002");
        s2.setTitle("同域知识点2");
        s2.setDomainId("D-001");
        s2.setStatus(Status.上架);

        KnowledgePoint s3 = new KnowledgePoint();
        s3.setKnowledgePointId("S-003");
        s3.setTitle("同域知识点3");
        s3.setDomainId("D-001");
        s3.setStatus(Status.上架);

        when(knowledgePointMapper.selectById("KP-001")).thenReturn(kp);
        when(domainMapper.selectById("D-001")).thenReturn(domain);
        when(knowledgePointMapper.selectById("R-001")).thenReturn(r1);
        when(knowledgePointMapper.selectById("R-002")).thenReturn(r2);
        when(knowledgePointMapper.selectList(any())).thenReturn(Arrays.asList(s1, s2, s3));
        when(breadcrumbBuilder.build(anyString(), anyString(), anyString(), anyString())).thenReturn(breadcrumb);

        KnowledgePointDetailDTO result = knowledgePointService.getDetail("KP-001");

        assertEquals("KP-001", result.getKnowledgePointId());
        assertEquals("进程同步", result.getTitle());
        assertEquals("D-001", result.getDomainId());
        assertEquals("操作系统", result.getDomainName());
        assertEquals("C-001", result.getCourseId());
        assertEquals("进程同步正文", result.getContent());
        assertEquals(Arrays.asList("互斥", "同步"), result.getConceptTags());
        assertEquals(breadcrumb, result.getBreadcrumbPath());

        List<KnowledgePointRefDTO> related = result.getRelatedKnowledgePoints();
        assertEquals(3, related.size());
        assertEquals("R-001", related.get(0).getKnowledgePointId());
        assertEquals("S-001", related.get(1).getKnowledgePointId());
        assertEquals("S-002", related.get(2).getKnowledgePointId());
        assertEquals("操作系统", related.get(0).getDomainName());
        verify(knowledgePointMapper).selectList(any());
        verify(breadcrumbBuilder).build(anyString(), anyString(), anyString(), anyString());
    }

    // 测试场景：关联知识点已达 3 条时不再同领域补充
    @Test
    void shouldNotSupplementRelated_whenAlreadyThree() {
        KnowledgePoint kp3 = new KnowledgePoint();
        kp3.setKnowledgePointId("KP-003");
        kp3.setTitle("多关联知识点");
        kp3.setDomainId("D-001");
        kp3.setContent("正文");
        kp3.setRelatedKnowledgePointIds("[\"R-001\",\"R-002\",\"R-003\"]");
        kp3.setStatus(Status.上架);

        KnowledgePoint r1 = new KnowledgePoint();
        r1.setKnowledgePointId("R-001");
        r1.setTitle("R1");
        r1.setDomainId("D-001");
        r1.setStatus(Status.上架);

        KnowledgePoint r2 = new KnowledgePoint();
        r2.setKnowledgePointId("R-002");
        r2.setTitle("R2");
        r2.setDomainId("D-001");
        r2.setStatus(Status.上架);

        KnowledgePoint r3 = new KnowledgePoint();
        r3.setKnowledgePointId("R-003");
        r3.setTitle("R3");
        r3.setDomainId("D-001");
        r3.setStatus(Status.上架);

        when(knowledgePointMapper.selectById("KP-003")).thenReturn(kp3);
        when(domainMapper.selectById("D-001")).thenReturn(domain);
        when(knowledgePointMapper.selectById("R-001")).thenReturn(r1);
        when(knowledgePointMapper.selectById("R-002")).thenReturn(r2);
        when(knowledgePointMapper.selectById("R-003")).thenReturn(r3);
        when(breadcrumbBuilder.build(anyString(), anyString(), anyString(), anyString())).thenReturn(breadcrumb);

        KnowledgePointDetailDTO result = knowledgePointService.getDetail("KP-003");

        assertEquals(3, result.getRelatedKnowledgePoints().size());
        assertEquals("R-001", result.getRelatedKnowledgePoints().get(0).getKnowledgePointId());
        assertEquals("R-003", result.getRelatedKnowledgePoints().get(2).getKnowledgePointId());
        verify(knowledgePointMapper, never()).selectList(any());
    }

    // 测试场景：知识点不存在时抛出 404
    @Test
    void shouldThrowResourceNotFound_whenKnowledgePointNotFound() {
        when(knowledgePointMapper.selectById("KP-999")).thenReturn(null);

        assertThrows(ResourceNotFoundException.class,
                () -> knowledgePointService.getDetail("KP-999"));

        verify(domainMapper, never()).selectById(any());
    }

    // 测试场景：下架知识点对普通用户不可见，抛出 404
    @Test
    void shouldThrowResourceNotFound_whenKnowledgePointIsOffShelf() {
        KnowledgePoint offShelf = new KnowledgePoint();
        offShelf.setKnowledgePointId("KP-002");
        offShelf.setTitle("下架知识点");
        offShelf.setDomainId("D-001");
        offShelf.setContent("正文");
        offShelf.setStatus(Status.下架);
        when(knowledgePointMapper.selectById("KP-002")).thenReturn(offShelf);

        assertThrows(ResourceNotFoundException.class,
                () -> knowledgePointService.getDetail("KP-002"));

        verify(domainMapper, never()).selectById(any());
        verify(breadcrumbBuilder, never()).build(anyString(), anyString(), anyString(), anyString());
    }

    // 测试场景：所属领域下架时知识点不可见，抛出 404
    @Test
    void shouldThrowResourceNotFound_whenDomainIsOffShelf() {
        Domain offShelfDomain = new Domain();
        offShelfDomain.setDomainId("D-001");
        offShelfDomain.setDomainName("操作系统");
        offShelfDomain.setStatus(Status.下架);

        when(knowledgePointMapper.selectById("KP-001")).thenReturn(kp);
        when(domainMapper.selectById("D-001")).thenReturn(offShelfDomain);

        assertThrows(ResourceNotFoundException.class,
                () -> knowledgePointService.getDetail("KP-001"));

        verify(breadcrumbBuilder, never()).build(anyString(), anyString(), anyString(), anyString());
        verify(knowledgePointMapper, never()).selectList(any());
    }

    // 测试场景：所属领域不存在时仍返回详情，领域名称为 null
    @Test
    void shouldReturnDetailWithNullDomainName_whenDomainNotFound() {
        when(knowledgePointMapper.selectById("KP-001")).thenReturn(kp);
        when(domainMapper.selectById("D-001")).thenReturn(null);
        when(knowledgePointMapper.selectById("R-001")).thenReturn(new KnowledgePoint());
        when(knowledgePointMapper.selectList(any())).thenReturn(Arrays.asList(sameDomainPoint("S-001"), sameDomainPoint("S-002"), sameDomainPoint("S-003")));
        when(breadcrumbBuilder.build(anyString(), anyString(), anyString(), anyString())).thenReturn(breadcrumb);

        KnowledgePointDetailDTO result = knowledgePointService.getDetail("KP-001");

        assertNull(result.getDomainName());
        assertEquals("KP-001", result.getKnowledgePointId());
    }

    private KnowledgePoint sameDomainPoint(String id) {
        KnowledgePoint p = new KnowledgePoint();
        p.setKnowledgePointId(id);
        p.setTitle(id);
        p.setDomainId("D-001");
        p.setStatus(Status.上架);
        return p;
    }
}