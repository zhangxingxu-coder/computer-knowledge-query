package com.ckq.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ckq.dto.KnowledgePointRefDTO;
import com.ckq.dto.KnowledgeTopicNode;
import com.ckq.entity.KnowledgePoint;
import com.ckq.entity.KnowledgeTopic;
import com.ckq.mapper.KnowledgePointMapper;
import com.ckq.mapper.KnowledgeTopicMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 知识主题服务：构建领域→主题→子主题→知识点层级树
 * FR-01.2
 */
@Service
public class KnowledgeTopicService {

    @Autowired
    private KnowledgeTopicMapper knowledgeTopicMapper;

    @Autowired
    private KnowledgePointMapper knowledgePointMapper;

    /**
     * 构建领域知识主题树
     */
    public List<KnowledgeTopicNode> buildTopicTree(String domainId) {
        List<KnowledgeTopic> topics = knowledgeTopicMapper.selectList(
                new LambdaQueryWrapper<KnowledgeTopic>()
                        .eq(KnowledgeTopic::getDomainId, domainId)
                        .orderByAsc(KnowledgeTopic::getLevel)
                        .orderByAsc(KnowledgeTopic::getSortOrder));

        // 领域下关联到主题的知识点
        List<KnowledgePoint> kps = knowledgePointMapper.selectList(
                new LambdaQueryWrapper<KnowledgePoint>()
                        .eq(KnowledgePoint::getDomainId, domainId)
                        .isNotNull(KnowledgePoint::getTopicId));

        Map<String, List<KnowledgePointRefDTO>> kpByTopic = new HashMap<>();
        for (KnowledgePoint kp : kps) {
            KnowledgePointRefDTO ref = new KnowledgePointRefDTO();
            ref.setKnowledgePointId(kp.getKnowledgePointId());
            ref.setTitle(kp.getTitle());
            ref.setDomainId(kp.getDomainId());
            kpByTopic.computeIfAbsent(kp.getTopicId(), k -> new ArrayList<>()).add(ref);
        }

        Map<String, KnowledgeTopicNode> nodeMap = new HashMap<>();
        for (KnowledgeTopic t : topics) {
            KnowledgeTopicNode node = new KnowledgeTopicNode();
            node.setTopicId(t.getTopicId());
            node.setTopicName(t.getTopicName());
            node.setLevel(t.getLevel());
            node.setChildren(new ArrayList<>());
            node.setKnowledgePoints(kpByTopic.getOrDefault(t.getTopicId(), new ArrayList<>()));
            nodeMap.put(t.getTopicId(), node);
        }

        List<KnowledgeTopicNode> roots = new ArrayList<>();
        for (KnowledgeTopic t : topics) {
            KnowledgeTopicNode node = nodeMap.get(t.getTopicId());
            if (t.getParentTopicId() == null) {
                roots.add(node);
            } else {
                KnowledgeTopicNode parent = nodeMap.get(t.getParentTopicId());
                if (parent != null) {
                    parent.getChildren().add(node);
                } else {
                    roots.add(node);
                }
            }
        }
        return roots;
    }
}