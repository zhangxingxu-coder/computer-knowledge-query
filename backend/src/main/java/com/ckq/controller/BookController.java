package com.ckq.controller;

import com.ckq.common.PageResult;
import com.ckq.common.exception.AuthenticationException;
import com.ckq.common.security.SecurityContext;
import com.ckq.common.util.PaginationUtil;
import com.ckq.dto.BookDTO;
import com.ckq.dto.BookDetailDTO;
import com.ckq.dto.ChapterContentDTO;
import com.ckq.dto.ReadingProgressDTO;
import com.ckq.dto.ReadingProgressUpdateRequest;
import com.ckq.dto.ReadingProgressUpdateResponse;
import com.ckq.entity.Book;
import com.ckq.service.BookChapterService;
import com.ckq.service.BookService;
import com.ckq.service.ReadingProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 著作阅读 Controller
 * FR-03.1 ~ FR-03.8 / FR-04.5 / FR-05.3
 */
@RestController
@RequestMapping("/api/v1")
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookChapterService bookChapterService;

    @Autowired
    private ReadingProgressService readingProgressService;

    /**
     * GET /api/v1/books — 著作列表（可选领域筛选）
     */
    @GetMapping("/books")
    public PageResult<BookDTO> listBooks(
            @RequestParam(required = false) String domainId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int pageSize) {
        List<Book> all = bookService.listBooks(domainId);
        List<BookDTO> dtoList = all.stream().map(this::toDTO).collect(Collectors.toList());
        return PageResult.of((long) dtoList.size(),
                PaginationUtil.paginate(dtoList, page, pageSize));
    }

    /**
     * GET /api/v1/books/{bookId} — 著作信息（含目录树）
     */
    @GetMapping("/books/{bookId}")
    public BookDetailDTO getBook(@PathVariable String bookId) {
        return bookService.getBookDetail(bookId);
    }

    /**
     * GET /api/v1/books/{bookId}/chapters/{chapterId} — 章节内容（需登录，FR-05.3）
     */
    @GetMapping("/books/{bookId}/chapters/{chapterId}")
    public ChapterContentDTO getChapterContent(
            @PathVariable String bookId,
            @PathVariable String chapterId,
            @RequestParam(required = false) String q) {
        requireLogin();
        return bookChapterService.getChapterContent(bookId, chapterId, q);
    }

    /**
     * GET /api/v1/reading-progress/{bookId} — 阅读进度查询（需登录）
     */
    @GetMapping("/reading-progress/{bookId}")
    public ReadingProgressDTO getProgress(@PathVariable String bookId) {
        requireLogin();
        return readingProgressService.getProgress(bookId);
    }

    /**
     * PUT /api/v1/reading-progress/{bookId} — 阅读进度更新（需登录）
     */
    @PutMapping("/reading-progress/{bookId}")
    public ReadingProgressUpdateResponse updateProgress(
            @PathVariable String bookId,
            @Valid @RequestBody ReadingProgressUpdateRequest request) {
        requireLogin();
        String recordId = readingProgressService.updateProgress(bookId, request.getLastChapterId());
        return new ReadingProgressUpdateResponse(recordId);
    }

    private void requireLogin() {
        if (SecurityContext.getCurrentUserId() == null) {
            throw new AuthenticationException("请先登录");
        }
    }

    private BookDTO toDTO(Book b) {
        BookDTO dto = new BookDTO();
        dto.setBookId(b.getBookId());
        dto.setTitle(b.getTitle());
        dto.setAuthor(b.getAuthor());
        dto.setSummary(b.getSummary());
        dto.setDomainId(b.getDomainId());
        dto.setCoverImageId(b.getCoverImageId());
        dto.setStatus(b.getStatus() != null ? b.getStatus().getValue() : null);
        dto.setCreatedAt(b.getCreatedAt() != null ? b.getCreatedAt().toString() : null);
        return dto;
    }
}