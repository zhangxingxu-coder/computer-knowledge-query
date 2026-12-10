package com.ckq.service;

import com.ckq.common.AppConstants;
import com.ckq.common.util.IdUtil;
import com.ckq.entity.IndexSyncMessage;
import com.ckq.mapper.IndexSyncMessageMapper;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.elasticsearch.core.DeleteByQueryRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * IndexSyncConsumer 单元测试（design.md 8.1 / R-01）
 * 覆盖索引同步消费：INDEX/DELETE/DELETE_BY_QUERY 正常、ES 异常重试、重试达阈值失败、未知实体类型
 */
@ExtendWith(MockitoExtension.class)
@SuppressWarnings("unchecked")
public class IndexSyncConsumerTest {

    @Mock
    private IndexSyncMessageMapper indexSyncMessageMapper;

    @Mock
    private ElasticsearchClient esClient;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private IndexSyncConsumer indexSyncConsumer;

    // 测试场景：无待同步消息时不处理
    @Test
    void shouldDoNothing_whenNoPendingMessages() {
        when(indexSyncMessageMapper.selectList(any())).thenReturn(Collections.emptyList());

        indexSyncConsumer.consume();

        verify(esClient, never()).index(any(IndexRequest.class));
        verify(indexSyncMessageMapper, never()).updateById(any());
    }

    // 测试场景：INDEX 消息同步成功，状态置为 SUCCESS
    @Test
    void shouldProcessIndexMessageSuccessfully_whenConsume() throws Exception {
        IndexSyncMessage msg = indexMessage(AppConstants.SYNC_OP_INDEX, AppConstants.ENTITY_KNOWLEDGE_POINT, "KP-001", "{\"key\":\"value\"}");
        when(indexSyncMessageMapper.selectList(any())).thenReturn(Collections.singletonList(msg));
        when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(Collections.singletonMap("key", "value"));

        indexSyncConsumer.consume();

        assertEquals(AppConstants.SYNC_STATUS_SUCCESS, msg.getStatus());
        verify(esClient).index(any(IndexRequest.class));
        verify(indexSyncMessageMapper).updateById(msg);
    }

    // 测试场景：DELETE 单文档消息同步成功，状态置为 SUCCESS
    @Test
    void shouldProcessDeleteMessageSuccessfully_whenConsume() {
        IndexSyncMessage msg = indexMessage(AppConstants.SYNC_OP_DELETE, AppConstants.ENTITY_KNOWLEDGE_POINT, "KP-001", null);
        when(indexSyncMessageMapper.selectList(any())).thenReturn(Collections.singletonList(msg));

        indexSyncConsumer.consume();

        assertEquals(AppConstants.SYNC_STATUS_SUCCESS, msg.getStatus());
        verify(esClient).delete(any(java.util.function.Consumer.class));
        verify(indexSyncMessageMapper).updateById(msg);
    }

    // 测试场景：DELETE 著作章节且 payload 为 null（bookId）时按 book_id 删除全部章节
    @Test
    void shouldProcessDeleteByQuery_whenBookChapterDeleteWithNullPayload() {
        IndexSyncMessage msg = indexMessage(AppConstants.SYNC_OP_DELETE, AppConstants.ENTITY_BOOK_CHAPTER, "B-001", null);
        when(indexSyncMessageMapper.selectList(any())).thenReturn(Collections.singletonList(msg));

        indexSyncConsumer.consume();

        assertEquals(AppConstants.SYNC_STATUS_SUCCESS, msg.getStatus());
        verify(esClient).deleteByQuery(any(DeleteByQueryRequest.class));
        verify(indexSyncMessageMapper).updateById(msg);
    }

    // 测试场景：ES 索引失败时重试计数递增，状态保持 PENDING
    @Test
    void shouldRetryAndStayPending_whenEsIndexFails() throws Exception {
        IndexSyncMessage msg = indexMessage(AppConstants.SYNC_OP_INDEX, AppConstants.ENTITY_KNOWLEDGE_POINT, "KP-001", "{}");
        when(indexSyncMessageMapper.selectList(any())).thenReturn(Collections.singletonList(msg));
        when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(Collections.emptyMap());
        when(esClient.index(any(IndexRequest.class))).thenThrow(new java.io.IOException("ES 不可用"));

        indexSyncConsumer.consume();

        assertEquals(1, msg.getRetryCount());
        assertEquals(AppConstants.SYNC_STATUS_PENDING, msg.getStatus());
        verify(esClient).index(any(IndexRequest.class));
        verify(indexSyncMessageMapper).updateById(msg);
    }

    // 测试场景：重试次数达到阈值（5）时状态置为 FAILED
    @Test
    void shouldMarkFailed_whenRetryCountReachesThreshold() throws Exception {
        IndexSyncMessage msg = indexMessage(AppConstants.SYNC_OP_INDEX, AppConstants.ENTITY_KNOWLEDGE_POINT, "KP-001", "{}");
        msg.setRetryCount(4);
        when(indexSyncMessageMapper.selectList(any())).thenReturn(Collections.singletonList(msg));
        when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(Collections.emptyMap());
        when(esClient.index(any(IndexRequest.class))).thenThrow(new java.io.IOException("ES 不可用"));

        indexSyncConsumer.consume();

        assertEquals(5, msg.getRetryCount());
        assertEquals(AppConstants.SYNC_STATUS_FAILED, msg.getStatus());
    }

    // 测试场景：未知实体类型时重试计数递增，状态保持 PENDING，不调用 ES
    @Test
    void shouldRetryAndStayPending_whenUnknownEntityType() {
        IndexSyncMessage msg = indexMessage(AppConstants.SYNC_OP_INDEX, "unknown", "KP-001", "{}");
        when(indexSyncMessageMapper.selectList(any())).thenReturn(Collections.singletonList(msg));

        indexSyncConsumer.consume();

        assertEquals(1, msg.getRetryCount());
        assertEquals(AppConstants.SYNC_STATUS_PENDING, msg.getStatus());
        verify(esClient, never()).index(any(IndexRequest.class));
        verify(esClient, never()).deleteByQuery(any(DeleteByQueryRequest.class));
        verify(indexSyncMessageMapper).updateById(msg);
    }

    /** 构造索引同步消息 */
    private IndexSyncMessage indexMessage(String op, String entity, String entityId, String payload) {
        IndexSyncMessage msg = new IndexSyncMessage();
        msg.setMessageId(IdUtil.generateId());
        msg.setOperationType(op);
        msg.setEntityType(entity);
        msg.setEntityId(entityId);
        msg.setPayload(payload);
        msg.setStatus(AppConstants.SYNC_STATUS_PENDING);
        msg.setRetryCount(0);
        msg.setCreatedAt(LocalDateTime.now());
        msg.setUpdatedAt(LocalDateTime.now());
        return msg;
    }
}