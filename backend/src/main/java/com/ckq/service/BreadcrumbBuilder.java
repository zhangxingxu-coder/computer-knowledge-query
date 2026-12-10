package com.ckq.service;

import com.ckq.dto.BreadcrumbItem;
import com.ckq.entity.Domain;
import com.ckq.entity.KnowledgeTopic;
import com.ckq.mapper.DomainMapper;
import com.ckq.mapper.KnowledgeTopicMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;

/**
 * 面包屑构建器：根据知识点所属主题链构建路径（领域 → 主题 → 子主题 → 知识点）
 * FR-01.4
 */
@Service
public class BreadcrumbBuilder {

    @Autowired
    private DomainMapper domainMapper;

    @Autowired
    private KnowledgeTopicMapper knowledgeTopicMapper;

    /**
     * 构建知识点面包屑路径
     */
    public List<BreadcrumbItem> build(String domainId, String topicId, String knowledgePointId, String knowledgePointTitle) {
        List<BreadcrumbItem> path = new LinkedList<>();
        // 领域
        if (domainId != null) {
            Domain domain = domainMapper.selectById(domainId);
            if (domain != null) {
                path.add(new BreadcrumbItem("domain", domain.getDomainId(), domain.getDomainName()));
            }
        }
        // 主题链（从叶子到根，需正序：领域 → 主题 → 子主题）
        if (topicId != null) {
            LinkedList<BreadcrumbItem> topicChain = new LinkedList<>();
            KnowledgeTopic current = knowledgeTopicMapper.selectById(topicId);
            while (current != null) {
                topicChain.addFirst(new BreadcrumbItem("topic", current.getTopicId(), current.getTopicName()));
                current = current.getParentTopicId() != null
                        ? knowledgeTopicMapper.selectById(current.getParentTopicId())
                        : null;
            }
            path.addAll(topicChain);
        }
        // 知识点
        path.add(new BreadcrumbItem("knowledge_point", knowledgePointId, knowledgePointTitle));
        return path;
    }
}