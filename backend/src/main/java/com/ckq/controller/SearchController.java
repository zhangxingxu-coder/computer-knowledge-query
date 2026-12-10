package com.ckq.controller;

import com.ckq.common.util.PaginationUtil;
import com.ckq.dto.SearchResultDTO;
import com.ckq.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 搜索 Controller
 * FR-04.1 ~ FR-04.8
 */
@RestController
@RequestMapping("/api/v1")
public class SearchController {

    @Autowired
    private SearchService searchService;

    /**
     * GET /api/v1/search — 全文搜索
     */
    @GetMapping("/search")
    public SearchResultDTO search(
            @RequestParam("q") String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        SearchResultDTO result = searchService.search(keyword, type);
        List<com.ckq.dto.SearchResultItem> paged =
                PaginationUtil.paginate(result.getList(), page, pageSize);
        result.setList(paged);
        return result;
    }

    /**
     * GET /api/v1/search/advanced — 高级检索
     */
    @GetMapping("/search/advanced")
    public SearchResultDTO advancedSearch(
            @RequestParam(required = false) String domainId,
            @RequestParam(required = false) String courseId,
            @RequestParam(required = false) String bookId,
            @RequestParam(required = false) String type,
            @RequestParam("q") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        SearchResultDTO result = searchService.advancedSearch(domainId, courseId, bookId, type, keyword);
        List<com.ckq.dto.SearchResultItem> paged =
                PaginationUtil.paginate(result.getList(), page, pageSize);
        result.setList(paged);
        return result;
    }

    /**
     * GET /api/v1/search/history — 搜索历史（认证可选，未登录返回空）
     */
    @GetMapping("/search/history")
    public com.ckq.dto.SearchHistoryListDTO searchHistory() {
        return searchService.getSearchHistory();
    }
}