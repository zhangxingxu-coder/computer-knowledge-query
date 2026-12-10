package com.ckq.service;

import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.dto.BookDetailDTO;
import com.ckq.entity.Book;
import com.ckq.entity.Domain;
import com.ckq.enums.Status;
import com.ckq.mapper.BookMapper;
import com.ckq.mapper.DomainMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * BookService 单元测试（FR-03.1 / FR-03.2 / FR-03.7）
 * 覆盖著作列表（上架过滤、领域筛选）、著作详情、目录树编排
 */
@ExtendWith(MockitoExtension.class)
public class BookServiceTest {

    @Mock
    private BookMapper bookMapper;

    @Mock
    private DomainMapper domainMapper;

    @Mock
    private BookChapterService bookChapterService;

    @InjectMocks
    private BookService bookService;

    private Book book1;
    private Book book2;
    private Domain domain;

    @BeforeEach
    void setUp() {
        book1 = new Book();
        book1.setBookId("B-001");
        book1.setTitle("深入理解计算机系统");
        book1.set作者("作者A");
        book1.setSummary("简介A");
        book1.setDomainId("D-001");
        book1.setCoverImageId("IMG-001");
        book1.setStatus(Status.上架);
        book1.setCreatedAt(LocalDateTime.of(2026, 1, 1, 0, 0));

        book2 = new Book();
        book2.setBookId("B-002");
        book2.setTitle("操作系统概念");
        book2.set作者("作者B");
        book2.setSummary("简介B");
        book2.setDomainId("D-002");
        book2.setCoverImageId(null);
        book2.setStatus(Status.上架);
        book2.setCreatedAt(LocalDateTime.of(2026, 2, 1, 0, 0));

        domain = new Domain();
        domain.setDomainId("D-001");
        domain.setDomainName("操作系统");
        domain.setStatus(Status.上架);
    }

    // 测试场景：查询上架著作列表（不指定领域）
    @Test
    void shouldReturnOnShelfBooks_whenListBooksNoDomainFilter() {
        when(bookMapper.selectList(any())).thenReturn(Arrays.asList(book1, book2));

        List<Book> result = bookService.listBooks(null);

        assertEquals(2, result.size());
        assertEquals("B-001", result.get(0).getBookId());
        verify(bookMapper).selectList(any());
    }

    // 测试场景：按领域筛选著作列表
    @Test
    void shouldReturnBooksFilteredByDomain_whenListBooksWithDomain() {
        when(bookMapper.selectList(any())).thenReturn(Collections.singletonList(book1));

        List<Book> result = bookService.listBooks("D-001");

        assertEquals(1, result.size());
        assertEquals("B-001", result.get(0).getBookId());
        verify(bookMapper).selectList(any());
    }

    // 测试场景：无上架著作时返回空列表
    @Test
    void shouldReturnEmpty_whenNoBooks() {
        when(bookMapper.selectList(any())).thenReturn(Collections.emptyList());

        List<Book> result = bookService.listBooks(null);

        assertTrue(result.isEmpty());
    }

    // 测试场景：著作存在时返回著作详情
    @Test
    void shouldReturnBook_whenGetBookExists() {
        when(bookMapper.selectById("B-001")).thenReturn(book1);

        Book result = bookService.getBook("B-001");

        assertEquals("B-001", result.getBookId());
        verify(bookMapper).selectById("B-001");
    }

    // 测试场景：著作不存在时抛出 404
    @Test
    void shouldThrowResourceNotFound_whenGetBookNotFound() {
        when(bookMapper.selectById("B-999")).thenReturn(null);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> bookService.getBook("B-999"));

        assertEquals("著作不存在", ex.getMessage());
    }

    // 测试场景：下架著作对普通用户不可见，抛出 404
    @Test
    void shouldThrowResourceNotFound_whenBookIsOffShelf() {
        Book offShelf = new Book();
        offShelf.setBookId("B-003");
        offShelf.setTitle("下架著作");
        offShelf.set作者("作者C");
        offShelf.setSummary("简介C");
        offShelf.setDomainId("D-001");
        offShelf.setStatus(Status.下架);
        when(bookMapper.selectById("B-003")).thenReturn(offShelf);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> bookService.getBook("B-003"));

        assertEquals("著作不存在", ex.getMessage());
    }

    // 测试场景：著作详情含领域名称与目录树
    @Test
    void shouldReturnBookDetailWithDomainAndCatalog_whenGetBookDetail() {
        when(bookMapper.selectById("B-001")).thenReturn(book1);
        when(domainMapper.selectById("D-001")).thenReturn(domain);
        when(bookChapterService.buildCatalogTree("B-001")).thenReturn(Collections.emptyList());

        BookDetailDTO result = bookService.getBookDetail("B-001");

        assertEquals("B-001", result.getBookId());
        assertEquals("深入理解计算机系统", result.getTitle());
        assertEquals("作者A", result.getAuthor());
        assertEquals("D-001", result.getDomainId());
        assertEquals("操作系统", result.getDomainName());
        assertEquals("上架", result.getStatus());
        assertEquals("IMG-001", result.getCoverImageId());
        assertTrue(result.getCatalogTree().isEmpty());
        verify(bookChapterService).buildCatalogTree("B-001");
    }

    // 测试场景：著作详情中领域不存在时领域名称为 null
    @Test
    void shouldReturnBookDetailWithNullDomainName_whenDomainNotFound() {
        when(bookMapper.selectById("B-001")).thenReturn(book1);
        when(domainMapper.selectById("D-001")).thenReturn(null);
        when(bookChapterService.buildCatalogTree("B-001")).thenReturn(Collections.emptyList());

        BookDetailDTO result = bookService.getBookDetail("B-001");

        assertNull(result.getDomainName());
    }

}