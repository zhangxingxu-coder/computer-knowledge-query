package com.ckq.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.dto.BookDetailDTO;
import com.ckq.entity.Book;
import com.ckq.entity.Domain;
import com.ckq.enums.Status;
import com.ckq.mapper.BookMapper;
import com.ckq.mapper.DomainMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 著作服务：著作列表、著作详情、目录树编排
 * FR-03.1 / FR-03.2 / FR-03.7
 */
@Service
public class BookService {

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private DomainMapper domainMapper;

    @Autowired
    private BookChapterService bookChapterService;

    /**
     * 查询上架著作列表，可选领域筛选
     */
    public List<Book> listBooks(String domainId) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Book::getStatus, Status.上架);
        if (domainId != null && !domainId.isBlank()) {
            wrapper.eq(Book::getDomainId, domainId);
        }
        wrapper.orderByDesc(Book::getCreatedAt);
        return bookMapper.selectList(wrapper);
    }

    /**
     * 获取著作详情，不存在或下架抛出 404
     */
    public Book getBook(String bookId) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new ResourceNotFoundException("著作不存在");
        }
        if (book.getStatus() == Status.下架) {
            throw new ResourceNotFoundException("著作不存在");
        }
        return book;
    }

    /**
     * 获取著作详情（含目录树）
     */
    public BookDetailDTO getBookDetail(String bookId) {
        Book book = getBook(bookId);
        BookDetailDTO dto = new BookDetailDTO();
        dto.setBookId(book.getBookId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setSummary(book.getSummary());
        dto.setDomainId(book.getDomainId());
        dto.setCoverImageId(book.getCoverImageId());
        dto.setStatus(book.getStatus().getValue());
        Domain domain = domainMapper.selectById(book.getDomainId());
        dto.setDomainName(domain != null ? domain.getDomainName() : null);
        dto.setCatalogTree(bookChapterService.buildCatalogTree(bookId));
        return dto;
    }
}