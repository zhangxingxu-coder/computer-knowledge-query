package com.ckq.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.ckq.common.EsIndices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * 课程内检索服务：在课程范围内检索章节与知识点，调用 ES 以课程标识为过滤条件
 * FR-02.4
 */
@Service
public class CourseSearchService {

    @Autowired
    private ElasticsearchClient esClient;

    /**
     * 课程内检索，返回全部匹配结果（按相关度降序），由 Controller 分页
     */
    public List<CourseSearchResultDTO> search(String courseId, String keyword) {
        List<CourseSearchResultDTO> results = new ArrayList<>();
        results.addAll(searchIndex(EsIndices.COURSE_CHAPTER, courseId, keyword, "course"));
        results.addAll(searchIndex(EsIndices.KNOWLEDGE_POINT, courseId, keyword, "knowledge_point"));
        results.sort(Comparator.comparing(CourseSearchResultDTO::getScore, Comparator.nullsLast(Comparator.reverseOrder())));
        return results;
    }

    private List<CourseSearchResultDTO> searchIndex(String index, String courseId, String keyword, String contentType) {
        List<CourseSearchResultDTO> list = new ArrayList<>();
        try {
            SearchRequest request = SearchRequest.of(s -> s
                    .index(index)
                    .query(q -> q
                            .bool(b -> b
                                    .must(m -> m
                                            .multiMatch(mm -> mm
                                                    .query(keyword)
                                                    .fields("title", "content")))
                                    .filter(f -> f
                                            .term(t -> t
                                                    .field("course_id")
                                                    .value(courseId)))))
                    .highlight(h -> h
                            .fields("content", hf -> hf
                                    .type("plain")))
                    .size(100));
            SearchResponse<Map> response = esClient.search(request, Map.class);
            for (Hit<Map> hit : response.hits().hits()) {
                Map<String, Object> src = hit.source();
                if (src == null) {
                    continue;
                }
                CourseSearchResultDTO dto = new CourseSearchResultDTO();
                dto.setContentType(contentType);
                dto.setId(index.equals(EsIndices.COURSE_CHAPTER)
                        ? (String) src.get("chapter_id")
                        : (String) src.get("knowledge_point_id"));
                dto.setTitle((String) src.get("title"));
                String content = (String) src.get("content");
                dto.setSummary(truncate(content, 200));
                // 高亮片段：取 ES 高亮结果，无高亮时回退摘要
                Map<String, List<String>> highlight = hit.highlight();
                if (highlight != null && highlight.containsKey("content")) {
                    List<String> fragments = highlight.get("content");
                    if (fragments != null && !fragments.isEmpty()) {
                        dto.setHighlightFragment(String.join(" ... ", fragments));
                    }
                }
                if (dto.getHighlightFragment() == null) {
                    dto.setHighlightFragment(dto.getSummary());
                }
                dto.setCourseId(courseId);
                dto.setDomainId((String) src.get("domain_id"));
                dto.setScore(hit.score());
                list.add(dto);
            }
        } catch (Exception e) {
            // ES 不可用时返回空结果，不阻塞课程浏览
        }
        return list;
    }

    private String truncate(String text, int max) {
        if (text == null) {
            return null;
        }
        return text.length() > max ? text.substring(0, max) : text;
    }
}