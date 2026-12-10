package com.ckq.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.ckq.common.AppConstants;
import com.ckq.common.EsIndices;
import com.ckq.common.security.SecurityContext;
import com.ckq.dto.SearchResultDTO;
import com.ckq.dto.SearchResultItem;
import com.ckq.dto.SuggestResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;


/**
 * 搜索服务：全文检索编排，调用 ES 客户端，BM25 相关度排序，结果聚合与高亮，
 * 热点查询 Redis 缓存（TTL 5 分钟），搜索历史记录，无结果推荐
 * FR-04.1 ~ FR-04.8 / NFR-01.1
 */
@Service
public class SearchService {

    @Autowired
    private ElasticsearchClient esClient;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private SearchHistoryService searchHistoryService;

    @Autowired
    private SearchSuggestService searchSuggestService;

    @Autowired
    private com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @Value("${ckq.search.cache-ttl-seconds:300}")
    private int cacheTtlSeconds;

    /**
     * 全文搜索（返回全量结果，由 Controller 分页）
     */
    public SearchResultDTO search(String keyword, String type) {
        return doSearch(keyword, type, null, null, null);
    }

    /**
     * 搜索历史（认证可选，未登录返回空）
     */
    public com.ckq.dto.SearchHistoryListDTO getSearchHistory() {
        String userId = com.ckq.common.security.SecurityContext.getCurrentUserId();
        List<com.ckq.dto.SearchHistoryDTO> history = searchHistoryService.getHistory(userId);
        return new com.ckq.dto.SearchHistoryListDTO(history);
    }

    /**
     * 高级检索：按领域/课程/著作/类型组合条件
     */
    public SearchResultDTO advancedSearch(String domainId, String courseId, String bookId,
                                          String type, String keyword) {
        return doSearch(keyword, type, domainId, courseId, bookId);
    }

    private SearchResultDTO doSearch(String keyword, String type, String domainId,
                                     String courseId, String bookId) {
        String cacheKey = buildCacheKey(keyword, type, domainId, courseId, bookId);
        // 热点查询 Redis 缓存
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            try {
                return objectMapper.readValue(cached, SearchResultDTO.class);
            } catch (Exception e) {
                // 缓存反序列化失败则重新查询
            }
        }

        List<SearchResultItem> items = new ArrayList<>();
        if (type == null || AppConstants.TYPE_KNOWLEDGE_POINT.equals(type)) {
            items.addAll(searchIndex(EsIndices.KNOWLEDGE_POINT, AppConstants.TYPE_KNOWLEDGE_POINT,
                    keyword, domainId, courseId, bookId));
        }
        if (type == null || AppConstants.TYPE_COURSE.equals(type)) {
            items.addAll(searchIndex(EsIndices.COURSE_CHAPTER, AppConstants.TYPE_COURSE,
                    keyword, domainId, courseId, bookId));
        }
        if (type == null || AppConstants.TYPE_BOOK_CHAPTER.equals(type)) {
            items.addAll(searchIndex(EsIndices.BOOK_CHAPTER, AppConstants.TYPE_BOOK_CHAPTER,
                    keyword, domainId, courseId, bookId));
        }

        // BM25 相关度降序
        items.sort(Comparator.comparing(SearchResultItem::getScore, Comparator.nullsLast(Comparator.reverseOrder())));

        SearchResultDTO result = new SearchResultDTO();
        result.setTotal((long) items.size());
        result.setList(items);
        result.setHighlightKeyword(keyword);

        // 无结果推荐（FR-04.6）
        if (items.isEmpty()) {
            result.setSuggest(searchSuggestService.suggest());
        }

        // 记录搜索历史
        String userId = SecurityContext.getCurrentUserId();
        searchHistoryService.recordSearch(userId, keyword);

        // 写入热点缓存
        if (!items.isEmpty()) {
            try {
                String json = objectMapper.writeValueAsString(result);
                redisTemplate.opsForValue().set(cacheKey, json, Duration.ofSeconds(cacheTtlSeconds));
            } catch (Exception e) {
                // 缓存写入失败不影响结果
            }
        }
        return result;
    }

    private List<SearchResultItem> searchIndex(String index, String contentType, String keyword,
                                               String domainId, String courseId, String bookId) {
        List<SearchResultItem> items = new ArrayList<>();
        try {
            SearchRequest request = SearchRequest.of(s -> s
                    .index(index)
                    .query(q -> q.bool(b -> {
                        b.must(m -> m.multiMatch(mm -> mm
                                .query(keyword)
                                .fields("title", "content")));
                        b.filter(f -> f.term(t -> t.field("status").value(AppConstants.STATUS_ON)));
                        if (domainId != null && !domainId.isBlank()) {
                            b.filter(f -> f.term(t -> t.field("domain_id").value(domainId)));
                        }
                        if (courseId != null && !courseId.isBlank()) {
                            b.filter(f -> f.term(t -> t.field("course_id").value(courseId)));
                        }
                        if (bookId != null && !bookId.isBlank()) {
                            b.filter(f -> f.term(t -> t.field("book_id").value(bookId)));
                        }
                        return b;
                    }))
                    .highlight(h -> h.fields("content",
                            f -> f.fragmentSize(150).numberOfFragments(3)))
                    .size(500));
            SearchResponse<Map> response = esClient.search(request, Map.class);
            for (Hit<Map> hit : response.hits().hits()) {
                Map<String, Object> src = hit.source();
                SearchResultItem item = new SearchResultItem();
                item.setContentType(contentType);
                item.setId(hit.id());
                item.setTitle(src != null ? (String) src.get("title") : null);
                String content = src != null ? (String) src.get("content") : null;
                item.setSummary(truncate(content, 200));
                item.setDomainId(src != null ? (String) src.get("domain_id") : null);
                item.setScore(hit.score());
                if (hit.highlight() != null) {
                    List<String> fragments = hit.highlight().get("content");
                    if (fragments != null && !fragments.isEmpty()) {
                        item.setHighlightFragment(String.join(" ... ", fragments));
                    }
                }
                items.add(item);
            }
        } catch (Exception e) {
            // ES 不可用返回空结果，不阻塞搜索
        }
        return items;
    }

    private String buildCacheKey(String keyword, String type, String domainId,
                                 String courseId, String bookId) {
        return "ckq:search:" + nullSafe(keyword) + ":" + nullSafe(type) + ":"
                + nullSafe(domainId) + ":" + nullSafe(courseId) + ":"
                + nullSafe(bookId);
    }

    private String nullSafe(String s) {
        return s == null ? "" : s;
    }

    private String truncate(String text, int max) {
        if (text == null) {
            return null;
        }
        return text.length() > max ? text.substring(0, max) : text;
    }
}