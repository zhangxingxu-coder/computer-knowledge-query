package com.ckq.controller;

import com.ckq.dto.SearchHistoryDTO;
import com.ckq.dto.SearchHistoryListDTO;
import com.ckq.dto.SearchResultDTO;
import com.ckq.dto.SearchResultItem;
import com.ckq.service.SearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * SearchController 单元测试（FR-04.1 ~ FR-04.8）
 * 覆盖全文搜索、高级检索、搜索历史的分页与响应
 */
@ExtendWith(MockitoExtension.class)
public class SearchControllerTest {

    @Mock
    private SearchService searchService;

    @InjectMocks
    private SearchController searchController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(searchController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // 测试场景：全文搜索分页返回结果
    @Test
    void shouldReturnSearchResults_whenSearch() throws Exception {
        SearchResultDTO result = new SearchResultDTO();
        result.setTotal(5L);
        result.setHighlightKeyword("进程");
        result.setList(buildItems(5));
        when(searchService.search("进程", null)).thenReturn(result);

        mockMvc.perform(get("/api/v1/search")
                        .param("q", "进程")
                        .param("page", "1")
                        .param("pageSize", "2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(5))
                .andExpect(jsonPath("$.list.length()").value(2))
                .andExpect(jsonPath("$.highlightKeyword").value("进程"));
    }

    // 测试场景：全文搜索默认分页返回全部
    @Test
    void shouldReturnAllResults_whenSearchDefaultPage() throws Exception {
        SearchResultDTO result = new SearchResultDTO();
        result.setTotal(3L);
        result.setList(buildItems(3));
        when(searchService.search("死锁", "knowledge_point")).thenReturn(result);

        mockMvc.perform(get("/api/v1/search")
                        .param("q", "死锁")
                        .param("type", "knowledge_point")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.list.length()").value(3));
    }

    // 测试场景：高级检索按组合条件返回结果
    @Test
    void shouldReturnAdvancedSearchResults() throws Exception {
        SearchResultDTO result = new SearchResultDTO();
        result.setTotal(2L);
        result.setList(buildItems(2));
        when(searchService.advancedSearch("D-001", "C-001", "B-001", null, "进程"))
                .thenReturn(result);

        mockMvc.perform(get("/api/v1/search/advanced")
                        .param("domainId", "D-001")
                        .param("courseId", "C-001")
                        .param("bookId", "B-001")
                        .param("q", "进程")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2));
    }

    // 测试场景：搜索历史返回最近记录
    @Test
    void shouldReturnSearchHistory() throws Exception {
        SearchHistoryListDTO dto = new SearchHistoryListDTO();
        SearchHistoryDTO h = new SearchHistoryDTO();
        h.setRecordId("H-001");
        h.setKeyword("死锁");
        dto.setList(Collections.singletonList(h));
        when(searchService.getSearchHistory()).thenReturn(dto);

        mockMvc.perform(get("/api/v1/search/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.list[0].keyword").value("死锁"));
    }

    private List<SearchResultItem> buildItems(int count) {
        List<SearchResultItem> items = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            SearchResultItem item = new SearchResultItem();
            item.setContentType("knowledge_point");
            item.setId("KP-00" + i);
            item.setTitle("标题" + i);
            item.setSummary("摘要" + i);
            item.setDomainId("D-001");
            item.setScore((float) i);
            items.add(item);
        }
        return items;
    }
}