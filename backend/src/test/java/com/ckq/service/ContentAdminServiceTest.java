package com.ckq.service;

import com.ckq.common.AppConstants;
import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.common.exception.ValidationFailedException;
import com.ckq.dto.BookChapterCreateDTO;
import com.ckq.dto.BookCreateDTO;
import com.ckq.dto.KnowledgePointCreateDTO;
import com.ckq.dto.KnowledgePointUpdateDTO;
import com.ckq.entity.AuditLog;
import com.ckq.entity.Book;
import com.ckq.entity.BookChapter;
import com.ckq.entity.Domain;
import com.ckq.entity.KnowledgePoint;
import com.ckq.enums.Status;
import com.ckq.mapper.AuditLogMapper;
import com.ckq.mapper.BookChapterMapper;
import com.ckq.mapper.BookMapper;
import com.ckq.mapper.CourseMapper;
import com.ckq.mapper.DomainMapper;
import com.ckq.mapper.IndexSyncMessageMapper;
import com.ckq.mapper.KnowledgePointMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * ContentAdminService 单元测试（FR-06.1 ~ FR-06.4 / NFR-03.4 / R-01）
 * 覆盖知识点录入/编辑/上下架、著作上下架、章节录入、字段校验、ES 同步消息写入、审计日志
 * FieldValidator 使用真实实例（@Spy）以校验字段完整性逻辑
 */
@ExtendWith(MockitoExtension.class)
public class ContentAdminServiceTest {

    @Mock
    private KnowledgePointMapper knowledgePointMapper;

    @Mock
    private BookMapper bookMapper;

    @Mock
    private BookChapterMapper bookChapterMapper;

    @Mock
    private DomainMapper domainMapper;

    @Mock
    private CourseMapper courseMapper;

    @Mock
    private IndexSyncMessageMapper indexSyncMessageMapper;

    @Mock
    private AuditLogMapper auditLogMapper;

    @Mock
    private AuditLogger auditLogger;

    @Spy
    private FieldValidator fieldValidator;

    @InjectMocks
    private ContentAdminService contentAdminService;

    // ---------- 知识点录入 ----------

    // 测试场景：知识点缺少必填字段时拒绝保存，提示缺失字段
    @Test
    void shouldThrowValidationFailed_whenCreateKnowledgePointMissingFields() {
        KnowledgePointCreateDTO dto = new KnowledgePointCreateDTO();
        dto.setDomainId("D-001");
        dto.setContent("正文");
        // title 缺失

        ValidationFailedException ex = assertThrows(ValidationFailedException.class,
                () -> contentAdminService.createKnowledgePoint(dto));

        assertEquals(java.util.List.of("知识点标题"), ex.getDetails());
        verify(knowledgePointMapper, never()).insert(any());
        verify(indexSyncMessageMapper, never()).insert(any());
        verify(auditLogger, never()).log(anyString(), anyString());
    }

    // 测试场景：知识点录入成功，写入 PG 与 ES 同步消息并记录审计
    @Test
    void shouldCreateKnowledgePointAndWriteSyncMessage_whenValid() {
        KnowledgePointCreateDTO dto = new KnowledgePointCreateDTO();
        dto.setTitle("新知识点");
        dto.setDomainId("D-001");
        dto.setContent("知识点正文");
        dto.setConceptTags(java.util.List.of("标签1"));
        dto.setRelatedKnowledgePointIds(java.util.List.of("R-001"));
        dto.setStatus("上架");
        Domain domain = new Domain();
        domain.setDomainId("D-001");
        domain.setDomainName("操作系统");
        domain.setStatus(Status.上架);
        when(domainMapper.selectById("D-001")).thenReturn(domain);

        String id = contentAdminService.createKnowledgePoint(dto);

        assertNotNull(id);
        verify(knowledgePointMapper).insert(any(KnowledgePoint.class));
        // ES 同步消息写入
        verify(indexSyncMessageMapper).insert(any());
        verify(auditLogger).log(eq("知识点录入"), anyString());
    }

    // ---------- 知识点编辑 ----------

    // 测试场景：编辑不存在的知识点时抛出 404
    @Test
    void shouldThrowResourceNotFound_whenUpdateKnowledgePointNotFound() {
        when(knowledgePointMapper.selectById("KP-999")).thenReturn(null);
        KnowledgePointUpdateDTO dto = new KnowledgePointUpdateDTO();
        dto.setTitle("标题");
        dto.setDomainId("D-001");
        dto.setContent("正文");

        assertThrows(ResourceNotFoundException.class,
                () -> contentAdminService.updateKnowledgePoint("KP-999", dto));
    }

    // 测试场景：编辑时字段校验失败拒绝更新
    @Test
    void shouldThrowValidationFailed_whenUpdateKnowledgePointMissingFields() {
        KnowledgePoint kp = new KnowledgePoint();
        kp.setKnowledgePointId("KP-001");
        when(knowledgePointMapper.selectById("KP-001")).thenReturn(kp);
        KnowledgePointUpdateDTO dto = new KnowledgePointUpdateDTO();
        dto.setDomainId("D-001");
        dto.setContent("正文");
        // title 缺失

        ValidationFailedException ex = assertThrows(ValidationFailedException.class,
                () -> contentAdminService.updateKnowledgePoint("KP-001", dto));

        assertEquals(java.util.List.of("知识点标题"), ex.getDetails());
        verify(knowledgePointMapper, never()).updateById(any());
    }

    // 测试场景：知识点编辑成功，写入 ES 同步消息
    @Test
    void shouldUpdateKnowledgePointAndWriteSyncMessage_whenValid() {
        KnowledgePoint kp = new KnowledgePoint();
        kp.setKnowledgePointId("KP-001");
        kp.setTitle("旧标题");
        kp.setDomainId("D-001");
        kp.setContent("旧正文");
        when(knowledgePointMapper.selectById("KP-001")).thenReturn(kp);
        Domain domain = new Domain();
        domain.setDomainId("D-001");
        domain.setDomainName("操作系统");
        domain.setStatus(Status.上架);
        when(domainMapper.selectById("D-001")).thenReturn(domain);

        KnowledgePointUpdateDTO dto = new KnowledgePointUpdateDTO();
        dto.setTitle("新标题");
        dto.setDomainId("D-001");
        dto.setContent("新正文");

        contentAdminService.updateKnowledgePoint("KP-001", dto);

        verify(knowledgePointMapper).updateById(kp);
        verify(indexSyncMessageMapper).insert(any());
        verify(auditLogger).log(eq("知识点编辑"), anyString());
        assertEquals("新标题", kp.getTitle());
    }

    // ---------- 知识点上下架 ----------

    // 测试场景：上下架不存在的知识点时抛出 404
    @Test
    void shouldThrowResourceNotFound_whenUpdateStatusKnowledgePointNotFound() {
        when(knowledgePointMapper.selectById("KP-999")).thenReturn(null);

        assertThrows(ResourceNotFoundException.class,
                () -> contentAdminService.updateKnowledgePointStatus("KP-999", "下架"));
    }

    // 测试场景：下架知识点写入 DELETE 同步消息
    @Test
    void shouldWriteDeleteSyncMessage_whenOffShelfKnowledgePoint() {
        KnowledgePoint kp = new KnowledgePoint();
        kp.setKnowledgePointId("KP-001");
        kp.setTitle("知识点");
        kp.setDomainId("D-001");
        kp.setContent("正文");
        kp.setStatus(Status.上架);
        when(knowledgePointMapper.selectById("KP-001")).thenReturn(kp);

        contentAdminService.updateKnowledgePointStatus("KP-001", "下架");

        verify(knowledgePointMapper).updateById(kp);
        verify(indexSyncMessageMapper).insert(any());
        assertEquals(Status.下架, kp.getStatus());
    }

    // 测试场景：上架知识点写入 INDEX 同步消息
    @Test
    void shouldWriteIndexSyncMessage_whenOnShelfKnowledgePoint() {
        KnowledgePoint kp = new KnowledgePoint();
        kp.setKnowledgePointId("KP-001");
        kp.setTitle("知识点");
        kp.setDomainId("D-001");
        kp.setContent("正文");
        kp.setStatus(Status.下架);
        when(knowledgePointMapper.selectById("KP-001")).thenReturn(kp);
        Domain domain = new Domain();
        domain.setDomainId("D-001");
        domain.setDomainName("操作系统");
        domain.setStatus(Status.上架);
        when(domainMapper.selectById("D-001")).thenReturn(domain);

        contentAdminService.updateKnowledgePointStatus("KP-001", "上架");

        verify(knowledgePointMapper).updateById(kp);
        verify(indexSyncMessageMapper).insert(any());
        assertEquals(Status.上架, kp.getStatus());
    }

    // ---------- 著作录入与上下架 ----------

    // 测试场景：著作录入成功并记录审计
    @Test
    void shouldCreateBook_whenValid() {
        BookCreateDTO dto = new BookCreateDTO();
        dto.setTitle("新书");
        dto.setAuthor("作者");
        dto.setSummary("简介");
        dto.setDomainId("D-001");
        dto.setStatus("上架");

        String id = contentAdminService.createBook(dto);

        assertNotNull(id);
        verify(bookMapper).insert(any(Book.class));
        verify(auditLogger).log(eq("著作录入"), anyString());
    }

    // 测试场景：上下架不存在的著作时抛出 404
    @Test
    void shouldThrowResourceNotFound_whenUpdateBookStatusNotFound() {
        when(bookMapper.selectById("B-999")).thenReturn(null);

        assertThrows(ResourceNotFoundException.class,
                () -> contentAdminService.updateBookStatus("B-999", "下架"));
    }

    // 测试场景：下架著作写入 DELETE 同步消息
    @Test
    void shouldWriteDeleteSyncMessage_whenOffShelfBook() {
        Book book = new Book();
        book.setBookId("B-001");
        book.setTitle("书");
        book.setDomainId("D-001");
        book.setStatus(Status.上架);
        when(bookMapper.selectById("B-001")).thenReturn(book);

        contentAdminService.updateBookStatus("B-001", "下架");

        verify(bookMapper).updateById(book);
        verify(indexSyncMessageMapper).insert(any());
        assertEquals(Status.下架, book.getStatus());
    }

    // 测试场景：上架著作时重新索引该著作所有章节
    @Test
    void shouldReindexBookChapters_whenOnShelfBook() {
        Book book = new Book();
        book.setBookId("B-001");
        book.setTitle("书");
        book.setDomainId("D-001");
        book.setStatus(Status.下架);
        when(bookMapper.selectById("B-001")).thenReturn(book);
        BookChapter ch1 = new BookChapter();
        ch1.setChapterId("CH-001");
        ch1.setBookId("B-001");
        ch1.setTitle("章节1");
        ch1.setContent("正文1");
        ch1.setLevel(1);
        ch1.setSortOrder(1);
        BookChapter ch2 = new BookChapter();
        ch2.setChapterId("CH-002");
        ch2.setBookId("B-001");
        ch2.setTitle("章节2");
        ch2.setContent("正文2");
        ch2.setLevel(1);
        ch2.setSortOrder(2);
        when(bookChapterMapper.selectList(any())).thenReturn(Arrays.asList(ch1, ch2));
        Domain domain = new Domain();
        domain.setDomainId("D-001");
        domain.setDomainName("操作系统");
        domain.setStatus(Status.上架);
        when(domainMapper.selectById("D-001")).thenReturn(domain);

        contentAdminService.updateBookStatus("B-001", "上架");

        verify(bookMapper).updateById(book);
        verify(indexSyncMessageMapper, times(2)).insert(any());
        assertEquals(Status.上架, book.getStatus());
    }

    // ---------- 章节录入 ----------

    // 测试场景：章节录入时著作不存在抛出 404
    @Test
    void shouldThrowResourceNotFound_whenCreateBookChapterBookNotFound() {
        when(bookMapper.selectById("B-999")).thenReturn(null);
        BookChapterCreateDTO dto = new BookChapterCreateDTO();
        dto.setTitle("章节");
        dto.setLevel(1);
        dto.setContent("正文");
        dto.setSortOrder(1);

        assertThrows(ResourceNotFoundException.class,
                () -> contentAdminService.createBookChapter("B-999", dto));
    }

    // 测试场景：章节录入成功，写入 ES 同步消息
    @Test
    void shouldCreateBookChapterAndWriteSyncMessage_whenValid() {
        Book book = new Book();
        book.setBookId("B-001");
        book.setTitle("书");
        book.setDomainId("D-001");
        book.setStatus(Status.上架);
        when(bookMapper.selectById("B-001")).thenReturn(book);
        Domain domain = new Domain();
        domain.setDomainId("D-001");
        domain.setDomainName("操作系统");
        domain.setStatus(Status.上架);
        when(domainMapper.selectById("D-001")).thenReturn(domain);
        BookChapterCreateDTO dto = new BookChapterCreateDTO();
        dto.setTitle("新章节");
        dto.setLevel(1);
        dto.setContent("章节正文");
        dto.setSortOrder(1);

        contentAdminService.createBookChapter("B-001", dto);

        verify(bookChapterMapper).insert(any(BookChapter.class));
        verify(indexSyncMessageMapper).insert(any());
        verify(auditLogger).log(eq("章节录入"), anyString());
    }

    // ---------- 审计日志 ----------

    // 测试场景：查询审计日志
    @Test
    void shouldReturnAuditLogs() {
        AuditLog log = new AuditLog();
        log.setLogId("L-001");
        when(auditLogMapper.selectList(any())).thenReturn(Collections.singletonList(log));

        List<AuditLog> result = contentAdminService.getAuditLogs();

        assertEquals(1, result.size());
        assertEquals("L-001", result.get(0).getLogId());
        verify(auditLogMapper).selectList(any());
    }
}