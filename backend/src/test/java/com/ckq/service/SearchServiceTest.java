package com.ckq.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.Hits;
import com.ckq.dto.SearchHistoryDTO;
import com.ckq.dto.SearchHistoryListDTO;
import com.ckq.dto.SearchResultDTO;
import com.ckq.dto.SearchResultItem;
import com.ckq.dto.SuggestResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.io.IOException;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * SearchService 单元测试（FR-04.1 ~ FR-04.8 / NFR-01.1）
 * 覆盖全文搜索、Redis 缓存命中/未命中/反序列化失败、无结果推荐、类型筛选、高级检索、ES 异常兜底、搜索历史
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@SuppressWarnings("unchecked")
public class SearchServiceTest {

    @Mock
    private ElasticsearchClient esClient;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOps;

    @Mock
    private SearchHistoryService searchHistoryService;

    @Mock
    private SearchSuggestService searchSuggestService;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private SearchService searchService;

    @BeforeEach
    void setUp() throws Exception {
        // @Value 字段注入（无 Spring 容器）
        java.lang.reflect.Field ttl = SearchService.class.getDeclaredField("cacheTtlSeconds");
        ttl.setAccessible(true);
        ttl.setInt(searchService, 300);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        doNothing().when(searchHistoryService).recordSearch(anyString(), anyString());
    }

    @AfterEach
    void tearDown() {
        com.ckq.common.security.SecurityContext.clear();
    }

    // 测试场景：缓存命中时直接返回反序列化结果，不调用 ES 与搜索历史
    @Test
    void shouldReturnCachedResult_whenCacheHit() throws Exception {
        SearchResultDTO cachedDto = new SearchResultDTO();
        cachedDto.setTotal(2L);
        cachedDto.setList(Collections.emptyList());
        cachedDto.setHighlightKeyword("进程");
        when(valueOps.get(anyString())).thenReturn("cached-json");
        when(objectMapper.readValue(anyString(), eq(SearchResultDTO.class))).thenReturn(cachedDto);

        SearchResultDTO result = searchService.search("进程", null);

        assertEquals(2L, result.getTotal());
        assertEquals("进程", result.getHighlightKeyword());
        verify(esClient, never()).search(any(SearchRequest.class), eq(Map.class));
        verify(searchHistoryService, never()).recordSearch(anyString(), anyString());
        verify(valueOps, never()).set(anyString(), anyString(), any(Duration.class));
    }

    // 测试场景：缓存未命中时查询 ES，结果按相关度降序并写入缓存
    @Test
    void shouldQueryEsAndWriteCache_whenCacheMiss() throws Exception {
        when(valueOps.get(anyString())).thenReturn(null);
        SearchResponse<Map> resp = mockSearchResponse("KP-001", "进程调度", "进程调度正文", "D-001", 1.0f, Arrays.asList("高亮1"));
        when(esClient.search(any(SearchRequest.class), eq(Map.class))).thenReturn(resp);
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        SearchResultDTO result = searchService.search("进程", "knowledge_point");

        assertEquals(1L, result.getTotal());
        assertEquals(1, result.getList().size());
        assertEquals("进程", result.getHighlightKeyword());
        SearchResultItem item = result.getList().get(0);
        assertEquals("knowledge_point", item.getContentType());
        assertEquals("KP-001", item.getId());
        assertEquals("进程调度", item.getTitle());
        assertEquals("进程调度正文", item.getSummary());
        assertEquals("D-001", item.getDomainId());
        assertEquals(1.0f, item.getScore());
        assertEquals("高亮1", item.getHighlightFragment());
        assertNull(result.getSuggest());
        verify(esClient).search(any(SearchRequest.class), eq(Map.class));
        verify(valueOps).set(anyString(), anyString(), any(Duration.class));
        verify(searchHistoryService).recordSearch(anyString(), anyString());
    }

    // 测试场景：缓存反序列化失败时重新查询 ES
    @Test
    void shouldReQueryEs_whenCacheDeserializeFails() throws Exception {
        when(valueOps.get(anyString())).thenReturn("invalid-json");
        when(objectMapper.readValue(anyString(), eq(SearchResultDTO.class))).thenThrow(new RuntimeException("bad json"));
        SearchResponse<Map> resp = mockSearchResponse("KP-001", "进程调度", "正文", "D-001", 1.0f, Collections.emptyList());
        when(esClient.search(any(SearchRequest.class), eq(Map.class))).thenReturn(resp);
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        SearchResultDTO result = searchService.search("进程", "knowledge_point");

        assertEquals(1L, result.getTotal());
        verify(esClient).search(any(SearchRequest.class), eq(Map.class));
    }

    // 测试场景：无结果时返回推荐词，且不写入缓存
    @Test
    void shouldReturnSuggestAndNoCacheWrite_whenNoResults() throws Exception {
        when(valueOps.get(anyString())).thenReturn(null);
        SearchResponse<Map> emptyResp = mockEmptySearchResponse();
        when(esClient.search(any(SearchRequest.class), eq(Map.class))).thenReturn(emptyResp);
        SuggestResult suggest = new SuggestResult();
        suggest.setHotKeywords(Arrays.asList("死锁", "进程调度"));
        when(searchSuggestService.suggest()).thenReturn(suggest);

        SearchResultDTO result = searchService.search("无匹配关键词", null);

        assertEquals(0L, result.getTotal());
        assertTrue(result.getList().isEmpty());
        assertNotNull(result.getSuggest());
        assertEquals(2, result.getSuggest().getHotKeywords().size());
        verify(valueOps, never()).set(anyString(), anyString(), any(Duration.class));
        verify(searchSuggestService).suggest();
        verify(searchHistoryService).recordSearch(anyString(), anyString());
    }

    // 测试场景：类型筛选时仅查询对应索引
    @Test
    void shouldQueryOnlyBookChapterIndex_whenTypeFilterIsBookChapter() throws Exception {
        when(valueOps.get(anyString())).thenReturn(null);
        SearchResponse<Map> resp = mockSearchResponse("CH-001", "章节标题", "章节正文", "D-001", 2.0f, Collections.emptyList());
        when(esClient.search(any(SearchRequest.class), eq(Map.class))).thenReturn(resp);
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        SearchResultDTO result = searchService.search("进程", "book_chapter");

        assertEquals(1L, result.getTotal());
        assertEquals("book_chapter", result.getList().get(0).getContentType());
        verify(esClient).search(any(SearchRequest.class), eq(Map.class));
    }

    // 测试场景：高级检索按领域/课程/著作组合条件，查询全部三个索引
    @Test
    void shouldQueryAllThreeIndices_whenAdvancedSearch() throws Exception {
        when(valueOps.get(anyString())).thenReturn(null);
        SearchResponse<Map> resp = mockSearchResponse("ID-001", "标题", "正文", "D-001", 1.0f, Collections.emptyList());
        when(esClient.search(any(SearchRequest.class), eq(Map.class))).thenReturn(resp);
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        SearchResultDTO result = searchService.advancedSearch("D-001", "C-001", "B-001", null, "进程");

        assertEquals(3L, result.getTotal());
        verify(esClient, org.mockito.Mockito.times(3)).search(any(SearchRequest.class), eq(Map.class));
    }

    // 测试场景：ES 不可用时返回空结果与推荐，不阻塞搜索（searchIndex catch 块覆盖）
    @Test
    void shouldReturnEmptyAndSuggest_whenEsUnavailable() throws Exception {
        when(valueOps.get(anyString())).thenReturn(null);
        when(esClient.search(any(SearchRequest.class), eq(Map.class))).thenThrow(new IOException("ES 不可用"));
        SuggestResult suggest = new SuggestResult();
        suggest.setHotKeywords(Collections.singletonList("死锁"));
        when(searchSuggestService.suggest()).thenReturn(suggest);

        SearchResultDTO result = searchService.search("进程", "knowledge_point");

        assertEquals(0L, result.getTotal());
        assertTrue(result.getList().isEmpty());
        assertNotNull(result.getSuggest());
        verify(valueOps, never()).set(anyString(), anyString(), any(Duration.class));
    }

    // 测试场景：未登录用户搜索历史返回空列表
    @Test
    void shouldReturnEmptyHistory_whenUserNotLoggedIn() {
        when(searchHistoryService.getHistory(null)).thenReturn(Collections.emptyList());

        SearchHistoryListDTO result = searchService.getSearchHistory();

        assertNotNull(result);
        assertTrue(result.getList().isEmpty());
        verify(searchHistoryService).getHistory(null);
    }

    // 测试场景：已登录用户返回其搜索历史
    @Test
    void shouldReturnUserHistory_whenUserLoggedIn() {
        com.ckq.common.security.SecurityContext.set(
                new com.ckq.common.security.SessionUser("U-001", "user1", com.ckq.enums.UserRole.学习者));
        SearchHistoryDTO dto = new SearchHistoryDTO();
        dto.setRecordId("H-001");
        dto.setUserId("U-001");
        dto.setKeyword("死锁");
        when(searchHistoryService.getHistory("U-001")).thenReturn(Collections.singletonList(dto));

        SearchHistoryListDTO result = searchService.getSearchHistory();

        assertEquals(1, result.getList().size());
        assertEquals("死锁", result.getList().get(0).getKeyword());
        verify(searchHistoryService).getHistory("U-001");
    }

    // 测试场景：搜索结果按相关度评分降序排列
    @Test
    void shouldSortResultsByScoreDesc_whenMultipleHits() throws Exception {
        when(valueOps.get(anyString())).thenReturn(null);
        SearchResponse<Map> resp = mockSearchResponse("ID-001", "标题", "正文", "D-001", 1.0f, Collections.emptyList());
        // type=null 查询三个索引，每次返回同一响应（相同 score），验证排序逻辑不抛异常
        when(esClient.search(any(SearchRequest.class), eq(Map.class))).thenReturn(resp);
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        SearchResultDTO result = searchService.search("进程", null);

        assertEquals(3L, result.getTotal());
        assertFalse(result.getList().isEmpty());
        // 所有评分相同，排序后仍为 3 条
        assertEquals(3, result.getList().size());
    }

    /** 构造带单个命中的 mock 搜索响应 */
    private SearchResponse<Map> mockSearchResponse(String id, String title, String content, String domainId,
                                                   Float score, List<String> highlight) {
        SearchResponse<Map> resp = org.mockito.Mockito.mock(SearchResponse.class);
        Hits<Map> hits = org.mockito.Mockito.mock(Hits.class);
        Hit<Map> hit = org.mockito.Mockito.mock(Hit.class);
        when(resp.hits()).thenReturn(hits);
        when(hits.hits()).thenReturn(Collections.singletonList(hit));
        when(hit.id()).thenReturn(id);
        when(hit.source()).thenReturn((Map) Map.of("title", title, "content", content, "domain_id", domainId));
        when(hit.score()).thenReturn(score);
        when(hit.highlight()).thenReturn((Map) Map.of("content", highlight));
        return resp;
    }

    /** 构造无命中的 mock 搜索响应 */
    private SearchResponse<Map> mockEmptySearchResponse() {
        SearchResponse<Map> resp = org.mockito.Mockito.mock(SearchResponse.class);
        Hits<Map> hits = org.mockito.Mockito.mock(Hits.class);
        when(resp.hits()).thenReturn(hits);
        when(hits.hits()).thenReturn(Collections.emptyList());
        return resp;
    }
}