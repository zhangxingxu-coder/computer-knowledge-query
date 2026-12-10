package com.ckq.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.ckq.common.EsIndices;
import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.dto.BreadcrumbItem;
import com.ckq.dto.ChapterContentDTO;
import com.ckq.dto.BookChapterNode;
import com.ckq.entity.Book;
import com.ckq.entity.BookChapter;
import com.ckq.mapper.BookChapterMapper;
import com.ckq.mapper.BookMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * 著作章节服务：章节正文查询、存在性校验、目录树构建、高亮片段
 * FR-03.3 / FR-03.4 / FR-03.8 / FR-04.5
 */
@Service
public class BookChapterService {

    @Autowired
    private BookChapterMapper bookChapterMapper;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private ElasticsearchClient esClient;

    /**
     * 构建著作目录树（多级）
     */
    public List<BookChapterNode> buildCatalogTree(String bookId) {
        List<BookChapter> chapters = bookChapterMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BookChapter>()
                        .eq(BookChapter::getBookId, bookId)
                        .orderByAsc(BookChapter::getLevel)
                        .orderByAsc(BookChapter::getSortOrder));

        Map<String, BookChapterNode> nodeMap = new java.util.HashMap<>();
        for (BookChapter c : chapters) {
            BookChapterNode node = new BookChapterNode();
            node.setChapterId(c.getChapterId());
            node.setTitle(c.getTitle());
            node.setLevel(c.getLevel());
            node.setChildren(new ArrayList<>());
            nodeMap.put(c.getChapterId(), node);
        }

        List<BookChapterNode> roots = new ArrayList<>();
        for (BookChapter c : chapters) {
            BookChapterNode node = nodeMap.get(c.getChapterId());
            if (c.getParentChapterId() == null) {
                roots.add(node);
            } else {
                BookChapterNode parent = nodeMap.get(c.getParentChapterId());
                if (parent != null) {
                    parent.getChildren().add(node);
                } else {
                    roots.add(node);
                }
            }
        }
        return roots;
    }

    /**
     * 获取章节正文（含高亮片段与面包屑）
     */
    public ChapterContentDTO getChapterContent(String bookId, String chapterId, String keyword) {
        BookChapter chapter = getChapter(bookId, chapterId);
        ChapterContentDTO dto = new ChapterContentDTO();
        dto.setChapterId(chapter.getChapterId());
        dto.setBookId(bookId);
        dto.setChapterTitle(chapter.getTitle());
        dto.setContentHtml(chapter.getContent());
        dto.setBreadcrumb(buildChapterBreadcrumb(bookId, chapter));
        if (keyword != null && !keyword.isBlank()) {
            dto.setHighlightFragments(queryHighlightFragments(chapterId, keyword));
        } else {
            dto.setHighlightFragments(new ArrayList<>());
        }
        return dto;
    }

    /**
     * 获取章节，校验存在性与归属
     */
    public BookChapter getChapter(String bookId, String chapterId) {
        BookChapter chapter = bookChapterMapper.selectById(chapterId);
        if (chapter == null || !chapter.getBookId().equals(bookId)) {
            throw new ResourceNotFoundException("章节不存在");
        }
        return chapter;
    }

    /**
     * 查询 ES 高亮片段
     */
    private List<String> queryHighlightFragments(String chapterId, String keyword) {
        List<String> fragments = new ArrayList<>();
        try {
            SearchRequest request = SearchRequest.of(s -> s
                    .index(EsIndices.BOOK_CHAPTER)
                    .query(q -> q.term(t -> t.field("chapter_id").value(chapterId)))
                    .highlight(h -> h.fields("content",
                            f -> f.fragmentSize(150).numberOfFragments(3)))
                    .size(1));
            SearchResponse<Map> response = esClient.search(request, Map.class);
            if (response.hits().hits() != null && !response.hits().hits().isEmpty()) {
                Hit<Map> hit = response.hits().hits().get(0);
                Map<String, List<String>> highlight = hit.highlight();
                if (highlight != null) {
                    List<String> hl = highlight.get("content");
                    if (hl != null) {
                        fragments.addAll(hl);
                    }
                }
            }
        } catch (Exception e) {
            // ES 不可用时返回空高亮，正文仍可展示
        }
        return fragments;
    }

    /**
     * 构建章节面包屑：著作 → 父章节 → 当前章节
     */
    private List<BreadcrumbItem> buildChapterBreadcrumb(String bookId, BookChapter chapter) {
        List<BreadcrumbItem> breadcrumb = new ArrayList<>();
        Book book = bookMapper.selectById(bookId);
        if (book != null) {
            breadcrumb.add(new BreadcrumbItem("book", book.getBookId(), book.getTitle()));
        }
        // 父章节链
        LinkedList<BreadcrumbItem> parentChain = new LinkedList<>();
        String parentId = chapter.getParentChapterId();
        while (parentId != null) {
            BookChapter parent = bookChapterMapper.selectById(parentId);
            if (parent == null) {
                break;
            }
            parentChain.addFirst(new BreadcrumbItem("book_chapter", parent.getChapterId(), parent.getTitle()));
            parentId = parent.getParentChapterId();
        }
        breadcrumb.addAll(parentChain);
        breadcrumb.add(new BreadcrumbItem("book_chapter", chapter.getChapterId(), chapter.getTitle()));
        return breadcrumb;
    }
}