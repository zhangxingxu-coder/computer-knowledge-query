package com.ckq.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.DeleteByQueryRequest;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import com.ckq.common.AppConstants;
import com.ckq.common.EsIndices;
import com.ckq.entity.IndexSyncMessage;
import com.ckq.mapper.IndexSyncMessageMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * ES 索引同步异步消费者：轮询本地消息表，同步至 Elasticsearch
 * 本地消息表 + 异步消费者保证最终一致（design.md 8.1 节 / R-01）
 */
@Component
public class IndexSyncConsumer {

    @Autowired
    private IndexSyncMessageMapper indexSyncMessageMapper;

    @Autowired
    private ElasticsearchClient esClient;

    @Autowired
    private com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    /**
     * 每 5 秒轮询待同步消息
     */
    @Scheduled(fixedDelay = 5000)
    public void consume() {
        List<IndexSyncMessage> pending = indexSyncMessageMapper.selectList(
                new LambdaQueryWrapper<IndexSyncMessage>()
                        .eq(IndexSyncMessage::getStatus, AppConstants.SYNC_STATUS_PENDING)
                        .orderByAsc(IndexSyncMessage::getCreatedAt)
                        .last("LIMIT 50"));
        for (IndexSyncMessage msg : pending) {
            try {
                processMessage(msg);
                msg.setStatus(AppConstants.SYNC_STATUS_SUCCESS);
            } catch (Exception e) {
                msg.setRetryCount(msg.getRetryCount() + 1);
                if (msg.getRetryCount() >= 5) {
                    msg.setStatus(AppConstants.SYNC_STATUS_FAILED);
                }
            }
            msg.setUpdatedAt(LocalDateTime.now());
            indexSyncMessageMapper.updateById(msg);
        }
    }

    private void processMessage(IndexSyncMessage msg) throws Exception {
        String index = resolveIndex(msg.getEntityType());
        if (AppConstants.SYNC_OP_DELETE.equals(msg.getOperationType())) {
            // book_chapter 删除且 entityId 为 bookId 时，删除该著作全部章节
            if (AppConstants.ENTITY_BOOK_CHAPTER.equals(msg.getEntityType()) && msg.getPayload() == null) {
                DeleteByQueryRequest request = DeleteByQueryRequest.of(d -> d
                        .index(index)
                        .query(q -> q.term(t -> t
                                .field("book_id")
                                .value(msg.getEntityId()))));
                esClient.deleteByQuery(request);
            } else {
                esClient.delete(d -> d.index(index).id(msg.getEntityId()));
            }
        } else {
            // INDEX 操作：解析载荷并索引文档
            @SuppressWarnings("unchecked")
            Map<String, Object> doc = objectMapper.readValue(msg.getPayload(), Map.class);
            IndexRequest<Map<String, Object>> request = IndexRequest.of(r -> r
                    .index(index)
                    .id(msg.getEntityId())
                    .document(doc));
            esClient.index(request);
        }
    }

    private String resolveIndex(String entityType) {
        if (AppConstants.ENTITY_KNOWLEDGE_POINT.equals(entityType)) {
            return EsIndices.KNOWLEDGE_POINT;
        }
        if (AppConstants.ENTITY_BOOK_CHAPTER.equals(entityType)) {
            return EsIndices.BOOK_CHAPTER;
        }
        if (AppConstants.ENTITY_COURSE_CHAPTER.equals(entityType)) {
            return EsIndices.COURSE_CHAPTER;
        }
        throw new IllegalArgumentException("未知实体类型: " + entityType);
    }
}