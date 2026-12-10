package com.ckq.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.Hits;
import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.dto.ChapterContentDTO;
import com.ckq.entity.Book;
import com.ckq.entity.BookChapter;
import com.ckq.enums.Status;
import com.ckq.mapper.BookChapterMapper;
import com.ckq.mapper.BookMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * BookChapterService 单元测试（FR-03.3 / FR-03.4 / FR-03.8 / FR-04.5）
 * 覆盖目录树构建、章节正文查询、高亮片段（ES 可用/不可用）、章节面包屑
 */
@ExtendWith(MockitoExtension.class)
public class BookChapterServiceTest {

    @Mock
    private BookChapterMapper bookChapterMapper;

    @Mock
    private BookMapper bookMapper;

    @Mock
    private ElasticsearchClient esClient;

    @InjectMocks
    private BookChapterService bookChapterService;

    private Book book;
    private BookChapter ch1;
    private BookChapter ch2;

    @BeforeEach
    void setUp() {
        book = new Book();
        book.setBookId("B-001");
        book.setTitle("深入理解计算机系统");
        book.setDomainId("D-001");
        book.setStatus(Status.上架);

        ch1 = new BookChapter();
        ch1.setChapterId("CH-001");
        ch1.setBookId("B-001");
        ch1.setTitle("第1章");
        ch1.setLevel(1);
        ch1.setParentChapterId(null);
        ch1.setContent("第1章正文");
        ch1.setSortOrder(1);

        ch2 = new BookChapter();
        ch2.setChapterId("CH-002");
        ch2.setBookId("B-001");
        ch2.setTitle("第1.1节");
        ch2.setLevel(2);
        ch2.setParentChapterId("CH-001");
        ch2.setContent("第1.1节正文");
        ch2.setSortOrder(1);
    }

    // 测试场景：构建著作目录树，子章节挂载到父章节
    @Test
    void shouldBuildCatalogTree_whenBuildCatalogTree() {
        when(bookChapterMapper.selectList(any())).thenReturn(Arrays.asList(ch1, ch2));

        List<com.ckq.dto.BookChapterNode> roots = bookChapterService.buildCatalogTree("B-001");

        assertEquals(1, roots.size());
        assertEquals("CH-001", roots.get(0).getChapterId());
        assertEquals(1, roots.get(0).getChildren().size());
        assertEquals("CH-002", roots.get(0).getChildren().get(0).getChapterId());
        verify(bookChapterMapper).selectList(any());
    }

    // 测试场景：著作无章节时返回空目录树
    @Test
    void shouldReturnEmptyCatalog_whenNoChapters() {
        when(bookChapterMapper.selectList(any())).thenReturn(Collections.emptyList());

        List<com.ckq.dto.BookChapterNode> roots = bookChapterService.buildCatalogTree("B-001");

        assertTrue(roots.isEmpty());
    }

    // 测试场景：获取章节正文（无关键词）返回正文，不调用 ES
    @Test
    void shouldReturnChapterContentWithoutHighlight_whenNoKeyword() {
        when(bookChapterMapper.selectById("CH-001")).thenReturn(ch1);
        when(bookMapper.selectById("B-001")).thenReturn(book);

        ChapterContentDTO result = bookChapterService.getChapterContent("B-001", "CH-001", null);

        assertEquals("CH-001", result.getChapterId());
        assertEquals("B-001", result.getBookId());
        assertEquals("第1章", result.getChapterTitle());
        assertEquals("第1章正文", result.getContentHtml());
        assertTrue(result.getHighlightFragments().isEmpty());
        verify(esClient, never()).search(any(SearchRequest.class), eq(Map.class));
    }

    // 测试场景：获取章节正文（含关键词）从 ES 获取高亮片段
    @Test
    void shouldReturnChapterContentWithHighlight_whenKeywordPresent() throws Exception {
        when(bookChapterMapper.selectById("CH-001")).thenReturn(ch1);
        when(bookMapper.selectById("B-001")).thenReturn(book);
        SearchResponse<Map> searchResp = mockSearchResponseWithHighlight("高亮片段1", "高亮片段2");
        when(esClient.search(any(SearchRequest.class), eq(Map.class))).thenReturn(searchResp);

        ChapterContentDTO result = bookChapterService.getChapterContent("B-001", "CH-001", "进程");

        assertEquals("CH-001", result.getChapterId());
        assertEquals("第1章正文", result.getContentHtml());
        assertEquals(2, result.getHighlightFragments().size());
        assertEquals("高亮片段1", result.getHighlightFragments().get(0));
        assertEquals("高亮片段2", result.getHighlightFragments().get(1));
        // 面包屑包含著作与当前章节
        assertEquals(2, result.getBreadcrumb().size());
        assertEquals("book", result.getBreadcrumb().get(0).getType());
        assertEquals("book_chapter", result.getBreadcrumb().get(1).getType());
        verify(esClient).search(any(SearchRequest.class), eq(Map.class));
    }

    // 测试场景：ES 不可用时高亮片段为空，正文仍可展示（catch 块覆盖）
    @Test
    void shouldReturnEmptyHighlight_whenEsUnavailable() throws Exception {
        when(bookChapterMapper.selectById("CH-001")).thenReturn(ch1);
        when(bookMapper.selectById("B-001")).thenReturn(book);
        when(esClient.search(any(SearchRequest.class), eq(Map.class))).thenThrow(new IOException("ES 不可用"));

        ChapterContentDTO result = bookChapterService.getChapterContent("B-001", "CH-001", "进程");

        assertEquals("CH-001", result.getChapterId());
        assertEquals("第1章正文", result.getContentHtml());
        assertNotNull(result.getHighlightFragments());
        assertTrue(result.getHighlightFragments().isEmpty());
    }

    // 测试场景：章节存在且归属正确时返回章节
    @Test
    void shouldReturnChapter_whenGetChapterExistsAndBelongsToBook() {
        when(bookChapterMapper.selectById("CH-001")).thenReturn(ch1);

        BookChapter result = bookChapterService.getChapter("B-001", "CH-001");

        assertEquals("CH-001", result.getChapterId());
    }

    // 测试场景：章节不存在时抛出 404
    @Test
    void shouldThrowResourceNotFound_whenGetChapterNotFound() {
        when(bookChapterMapper.selectById("CH-999")).thenReturn(null);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> bookChapterService.getChapter("B-001", "CH-999"));

        assertEquals("章节不存在", ex.getMessage());
    }

    // 测试场景：章节不属于该著作时抛出 404
    @Test
    void shouldThrowResourceNotFound_whenChapterBelongsToOtherBook() {
        when(bookChapterMapper.selectById("CH-001")).thenReturn(ch1);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> bookChapterService.getChapter("B-999", "CH-001"));

        assertEquals("章节不存在", ex.getMessage());
    }

    // 测试场景：章节面包屑包含著作与父章节链
    @Test
    void shouldBuildBreadcrumbWithBookAndParentChain() {
        BookChapter parent = new BookChapter();
        parent.setChapterId("CH-000");
        parent.setBookId("B-001");
        parent.setTitle("第0章");
        parent.setParentChapterId(null);

        BookChapter child = new BookChapter();
        child.setChapterId("CH-002");
        child.setBookId("B-001");
        child.setTitle("第1.1节");
        child.setParentChapterId("CH-000");
        child.setContent("正文");

        when(bookChapterMapper.selectById("CH-002")).thenReturn(child);
        when(bookMapper.selectById("B-001")).thenReturn(book);
        when(bookChapterMapper.selectById("CH-000")).thenReturn(parent);

        ChapterContentDTO result = bookChapterService.getChapterContent("B-001", "CH-002", null);

        List<com.ckq.dto.BreadcrumbItem> breadcrumb = result.getBreadcrumb();
        assertEquals(3, breadcrumb.size());
        assertEquals("book", breadcrumb.get(0).getType());
        assertEquals("深入理解计算机系统", breadcrumb.get(0).getName());
        assertEquals("book_chapter", breadcrumb.get(1).getType());
        assertEquals("第0章", breadcrumb.get(1).getName());
        assertEquals("book_chapter", breadcrumb.get(2).getType());
        assertEquals("第1.1节", breadcrumb.get(2).getName());
    }

    // 测试场景：父章节链中断时（父不存在）仍返回已构建的面包屑
    @Test
    void shouldBuildBreadcrumb_whenParentChainBroken() {
        BookChapter child = new BookChapter();
        child.setChapterId("CH-003");
        child.setBookId("B-001");
        child.setTitle("孤立章节");
        child.setParentChapterId("CH-999");
        child.setContent("正文");

        when(bookChapterMapper.selectById("CH-003")).thenReturn(child);
        when(bookMapper.selectById("B-001")).thenReturn(book);
        when(bookChapterMapper.selectById("CH-999")).thenReturn(null);

        ChapterContentDTO result = bookChapterService.getChapterContent("B-001", "CH-003", null);

        assertEquals(2, result.getBreadcrumb().size());
        assertEquals("book", result.getBreadcrumb().get(0).getType());
        assertEquals("book_chapter", result.getBreadcrumb().get(1).getType());
    }

    /** 构造带高亮片段的 mock 搜索响应 */
    @SuppressWarnings("unchecked")
    private SearchResponse<Map> mockSearchResponseWithHighlight(String... fragments) {
        SearchResponse<Map> resp = org.mockito.Mockito.mock(SearchResponse.class);
        Hits<Map> hits = org.mockito.Mockito.mock(Hits.class);
        Hit<Map> hit = org.mockito.Mockito.mock(Hit.class);
        when(resp.hits()).thenReturn(hits);
        when(hits.hits()).thenReturn(Collections.singletonList(hit));
        when(hit.highlight()).thenReturn(java.util.Map.of("content", Arrays.asList(fragments)));
        return resp;
    }
}