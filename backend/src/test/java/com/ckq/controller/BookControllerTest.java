package com.ckq.controller;

import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.common.security.SecurityContext;
import com.ckq.common.security.SessionUser;
import com.ckq.dto.BookDetailDTO;
import com.ckq.dto.ChapterContentDTO;
import com.ckq.dto.ReadingProgressDTO;
import com.ckq.entity.Book;
import com.ckq.enums.Status;
import com.ckq.enums.UserRole;
import com.ckq.service.BookChapterService;
import com.ckq.service.BookService;
import com.ckq.service.ReadingProgressService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * BookController 单元测试（FR-03.1 ~ FR-03.8 / FR-05.3）
 * 覆盖著作列表、著作详情、章节内容、阅读进度查询/更新（需登录校验）
 */
@ExtendWith(MockitoExtension.class)
public class BookControllerTest {

    @Mock
    private BookService bookService;

    @Mock
    private BookChapterService bookChapterService;

    @Mock
    private ReadingProgressService readingProgressService;

    @InjectMocks
    private BookController bookController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(bookController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContext.clear();
    }

    // 测试场景：著作列表分页返回
    @Test
    void shouldReturnBooks_whenListBooks() throws Exception {
        Book book = new Book();
        book.setBookId("B-001");
        book.setTitle("深入理解计算机系统");
        book.setAuthor("作者A");
        book.setSummary("简介");
        book.setDomainId("D-001");
        book.setStatus(Status.上架);
        when(bookService.listBooks("D-001")).thenReturn(Collections.singletonList(book));

        mockMvc.perform(get("/api/v1/books").param("domainId", "D-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.list[0].bookId").value("B-001"))
                .andExpect(jsonPath("$.list[0].title").value("深入理解计算机系统"));
    }

    // 测试场景：著作详情返回
    @Test
    void shouldReturnBookDetail_whenGetBook() throws Exception {
        BookDetailDTO dto = new BookDetailDTO();
        dto.setBookId("B-001");
        dto.setTitle("深入理解计算机系统");
        dto.setAuthor("作者A");
        dto.setSummary("简介");
        dto.setDomainId("D-001");
        dto.setStatus("上架");
        when(bookService.getBookDetail("B-001")).thenReturn(dto);

        mockMvc.perform(get("/api/v1/books/B-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookId").value("B-001"))
                .andExpect(jsonPath("$.title").value("深入理解计算机系统"));
    }

    // 测试场景：著作不存在时返回 404
    @Test
    void shouldReturn404_whenGetBookNotFound() throws Exception {
        when(bookService.getBookDetail("B-999"))
                .thenThrow(new ResourceNotFoundException("著作不存在"));

        mockMvc.perform(get("/api/v1/books/B-999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("404"));
    }

    // 测试场景：未登录时阅读章节内容返回 401
    @Test
    void shouldReturn401_whenGetChapterContentNotLoggedIn() throws Exception {
        SecurityContext.clear();

        mockMvc.perform(get("/api/v1/books/B-001/chapters/CH-001").param("q", "进程"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("401"));
    }

    // 测试场景：已登录时返回章节内容
    @Test
    void shouldReturnChapterContent_whenLoggedIn() throws Exception {
        SecurityContext.set(new SessionUser("U-001", "user1", UserRole.学习者));
        ChapterContentDTO dto = new ChapterContentDTO();
        dto.setChapterId("CH-001");
        dto.setBookId("B-001");
        dto.setChapterTitle("第1章");
        dto.setContentHtml("正文");
        dto.setHighlightFragments(Collections.emptyList());
        when(bookChapterService.getChapterContent("B-001", "CH-001", "进程")).thenReturn(dto);

        mockMvc.perform(get("/api/v1/books/B-001/chapters/CH-001").param("q", "进程"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chapterId").value("CH-001"))
                .andExpect(jsonPath("$.chapterTitle").value("第1章"));
    }

    // 测试场景：未登录时查询阅读进度返回 401
    @Test
    void shouldReturn401_whenGetProgressNotLoggedIn() throws Exception {
        SecurityContext.clear();

        mockMvc.perform(get("/api/v1/reading-progress/B-001"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("401"));
    }

    // 测试场景：已登录时返回阅读进度
    @Test
    void shouldReturnProgress_whenLoggedIn() throws Exception {
        SecurityContext.set(new SessionUser("U-001", "user1", UserRole.学习者));
        ReadingProgressDTO dto = new ReadingProgressDTO();
        dto.setRecordId("REC-001");
        dto.setUserId("U-001");
        dto.setBookId("B-001");
        dto.setLastChapterId("CH-001");
        when(readingProgressService.getProgress("B-001")).thenReturn(dto);

        mockMvc.perform(get("/api/v1/reading-progress/B-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastChapterId").value("CH-001"));
    }

    // 测试场景：已登录时更新阅读进度返回记录标识
    @Test
    void shouldUpdateProgress_whenLoggedIn() throws Exception {
        SecurityContext.set(new SessionUser("U-001", "user1", UserRole.学习者));
        when(readingProgressService.updateProgress("B-001", "CH-001")).thenReturn("REC-001");

        mockMvc.perform(put("/api/v1/reading-progress/B-001")
                        .contentType("application/json")
                        .content("{\"lastChapterId\":\"CH-001\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recordId").value("REC-001"));
    }

    // 测试场景：未登录时更新阅读进度返回 401
    @Test
    void shouldReturn401_whenUpdateProgressNotLoggedIn() throws Exception {
        SecurityContext.clear();

        mockMvc.perform(put("/api/v1/reading-progress/B-001")
                        .contentType("application/json")
                        .content("{\"lastChapterId\":\"CH-001\"}"))
                .andExpect(status().isUnauthorized());
    }

    // 测试场景：章节内容不存在时返回 404（已登录）
    @Test
    void shouldReturn404_whenChapterNotFound() throws Exception {
        SecurityContext.set(new SessionUser("U-001", "user1", UserRole.学习者));
        when(bookChapterService.getChapterContent("B-001", "CH-999", null))
                .thenThrow(new ResourceNotFoundException("章节不存在"));

        mockMvc.perform(get("/api/v1/books/B-001/chapters/CH-999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("404"));
    }

    // 测试场景：阅读进度更新时章节不存在返回 404（已登录）
    @Test
    void shouldReturn404_whenUpdateProgressChapterNotFound() throws Exception {
        SecurityContext.set(new SessionUser("U-001", "user1", UserRole.学习者));
        when(readingProgressService.updateProgress("B-001", "CH-999"))
                .thenThrow(new ResourceNotFoundException("章节不存在"));

        mockMvc.perform(put("/api/v1/reading-progress/B-001")
                        .contentType("application/json")
                        .content("{\"lastChapterId\":\"CH-999\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("404"));
    }
}