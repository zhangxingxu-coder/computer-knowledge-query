package com.ckq.service;

import com.ckq.dto.KnowledgePointRefDTO;
import com.ckq.dto.KnowledgeTopicNode;
import com.ckq.entity.KnowledgePoint;
import com.ckq.entity.KnowledgeTopic;
import com.ckq.mapper.KnowledgePointMapper;
import com.ckq.mapper.KnowledgeTopicMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * KnowledgeTopicService 单元测试（FR-01.2）
 * 覆盖领域→主题→子主题→知识点层级树构建
 */
@ExtendWith(MockitoExtension.class)
public class KnowledgeTopicServiceTest {

    @Mock
    private KnowledgeTopicMapper knowledgeTopicMapper;

    @Mock
    private KnowledgePointMapper knowledgePointMapper;

    @InjectMocks
    private KnowledgeTopicService knowledgeTopicService;

    private KnowledgeTopic t1;
    private KnowledgeTopic t2;
    private KnowledgeTopic t3;
    private KnowledgePoint kp1;
    private KnowledgePoint kp2;

    @BeforeEach
    void setUp() {
        t1 = new KnowledgeTopic();
        t1.setTopicId("T-001");
        t1.setTopicName("进程管理");
        t1.setDomainId("D-001");
        t1.setParentTopicId(null);
        t1.setLevel(1);
        t1.setSortOrder(1);

        t2 = new KnowledgeTopic();
        t2.setTopicId("T-002");
        t2.setTopicName("进程同步");
        t2.setDomainId("D-001");
        t2.setParentTopicId("T-001");
        t2.setLevel(2);
        t2.setSortOrder(1);

        t3 = new KnowledgeTopic();
        t3.setTopicId("T-003");
        t3.setTopicName("内存管理");
        t3.setDomainId("D-001");
        t3.setParentTopicId(null);
        t3.setLevel(1);
        t3.setSortOrder(2);

        kp1 = new KnowledgePoint();
        kp1.setKnowledgePointId("KP-001");
        kp1.setTitle("死锁");
        kp1.setDomainId("D-001");
        kp1.setTopicId("T-001");

        kp2 = new KnowledgePoint();
        kp2.setKnowledgePointId("KP-002");
        kp2.setTitle("信号量");
        kp2.setDomainId("D-001");
        kp2.setTopicId("T-002");
    }

    // 测试场景：构建多级主题树，子主题挂载到父主题，知识点归入对应主题
    @Test
    void shouldBuildMultiLevelTopicTree_whenBuildTopicTree() {
        when(knowledgeTopicMapper.selectList(any())).thenReturn(Arrays.asList(t1, t2, t3));
        when(knowledgePointMapper.selectList(any())).thenReturn(Arrays.asList(kp1, kp2));

        List<KnowledgeTopicNode> roots = knowledgeTopicService.buildTopicTree("D-001");

        assertEquals(2, roots.size());
        assertEquals("T-001", roots.get(0).getTopicId());
        assertEquals("T-003", roots.get(1).getTopicId());

        // 子主题挂载到父主题
        assertEquals(1, roots.get(0).getChildren().size());
        assertEquals("T-002", roots.get(0).getChildren().get(0).getTopicId());

        // 知识点归入对应主题
        assertEquals(1, roots.get(0).getKnowledgePoints().size());
        KnowledgePointRefDTO ref1 = roots.get(0).getKnowledgePoints().get(0);
        assertEquals("KP-001", ref1.getKnowledgePointId());
        assertEquals("死锁", ref1.getTitle());
        assertEquals("D-001", ref1.getDomainId());

        assertEquals(1, roots.get(1).getChildren().size() == 0 ? 0 : 1);
        assertTrue(roots.get(1).getChildren().isEmpty());
        assertTrue(roots.get(1).getKnowledgePoints().isEmpty());

        verify(knowledgeTopicMapper).selectList(any());
        verify(knowledgePointMapper).selectList(any());
    }

    // 测试场景：父主题不存在时子主题提升为根节点
    @Test
    void shouldPromoteChildToRoot_whenParentNotFound() {
        KnowledgeTopic orphan = new KnowledgeTopic();
        orphan.setTopicId("T-004");
        orphan.setTopicName("孤儿主题");
        orphan.setDomainId("D-001");
        orphan.setParentTopicId("T-999");
        orphan.setLevel(2);
        orphan.setSortOrder(1);

        when(knowledgeTopicMapper.selectList(any())).thenReturn(Arrays.asList(t1, orphan));
        when(knowledgePointMapper.selectList(any())).thenReturn(Collections.emptyList());

        List<KnowledgeTopicNode> roots = knowledgeTopicService.buildTopicTree("D-001");

        assertEquals(2, roots.size());
        assertEquals("T-001", roots.get(0).getTopicId());
        assertEquals("T-004", roots.get(1).getTopicId());
    }

    // 测试场景：领域下无主题时返回空根列表
    @Test
    void shouldReturnEmptyRoots_whenNoTopics() {
        when(knowledgeTopicMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(knowledgePointMapper.selectList(any())).thenReturn(Collections.emptyList());

        List<KnowledgeTopicNode> roots = knowledgeTopicService.buildTopicTree("D-001");

        assertTrue(roots.isEmpty());
    }
}