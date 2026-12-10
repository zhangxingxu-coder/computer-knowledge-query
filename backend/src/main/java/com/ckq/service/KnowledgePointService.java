package com.ckq.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ckq.common.util.JsonUtil;
import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.dto.KnowledgePointDetailDTO;
import com.ckq.dto.KnowledgePointRefDTO;
import com.ckq.entity.Domain;
import com.ckq.entity.KnowledgePoint;
import com.ckq.enums.Status;
import com.ckq.mapper.DomainMapper;
import com.ckq.mapper.KnowledgePointMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 知识点服务：详情查询、关联知识点推荐（≥3 条，不足同领域补充）
 * FR-01.3 / FR-01.5
 */
@Service
public class KnowledgePointService {

    @Autowired
    private KnowledgePointMapper knowledgePointMapper;

    @Autowired
    private DomainMapper domainMapper;

    @Autowired
    private BreadcrumbBuilder breadcrumbBuilder;

    /**
     * 获取知识点详情（含面包屑与关联推荐）
     */
    public KnowledgePointDetailDTO getDetail(String knowledgePointId) {
        KnowledgePoint kp = knowledgePointMapper.selectById(knowledgePointId);
        if (kp == null) {
            throw new ResourceNotFoundException("知识点不存在");
        }
        // 下架知识点对普通用户不可见
        if (kp.getStatus() == Status.下架) {
            throw new ResourceNotFoundException("知识点不存在");
        }
        Domain domain = domainMapper.selectById(kp.getDomainId());
        // 下架领域下知识点对普通用户不可见
        if (domain != null && domain.getStatus() == Status.下架) {
            throw new ResourceNotFoundException("知识点不存在");
        }

        KnowledgePointDetailDTO dto = new KnowledgePointDetailDTO();
        dto.setKnowledgePointId(kp.getKnowledgePointId());
        dto.setTitle(kp.getTitle());
        dto.setDomainId(kp.getDomainId());
        dto.setDomainName(domain != null ? domain.getDomainName() : null);
        dto.setCourseId(kp.getCourseId());
        dto.setContent(kp.getContent());
        dto.setConceptTags(JsonUtil.toList(kp.getConceptTags()));
        dto.setBreadcrumbPath(breadcrumbBuilder.build(
                kp.getDomainId(), kp.getTopicId(), kp.getKnowledgePointId(), kp.getTitle()));
        dto.setRelatedKnowledgePoints(buildRelated(kp));
        return dto;
    }

    /**
     * 关联推荐：优先关联知识点标识列表，不足 3 条时按同领域补充至 ≥3
     */
    private List<KnowledgePointRefDTO> buildRelated(KnowledgePoint kp) {
        List<KnowledgePointRefDTO> related = new ArrayList<>();
        Set<String> existing = new HashSet<>();
        List<String> relatedIds = JsonUtil.toList(kp.getRelatedKnowledgePointIds());
        for (String id : relatedIds) {
            KnowledgePoint r = knowledgePointMapper.selectById(id);
            if (r != null && r.getStatus() == Status.上架) {
                related.add(toRef(r));
                existing.add(r.getKnowledgePointId());
            }
        }
        if (related.size() < 3) {
            List<KnowledgePoint> sameDomain = knowledgePointMapper.selectList(
                    new LambdaQueryWrapper<KnowledgePoint>()
                            .eq(KnowledgePoint::getDomainId, kp.getDomainId())
                            .eq(KnowledgePoint::getStatus, Status.上架)
                            .ne(KnowledgePoint::getKnowledgePointId, kp.getKnowledgePointId())
                            .last("LIMIT 20"));
            for (KnowledgePoint r : sameDomain) {
                if (related.size() >= 3) {
                    break;
                }
                if (existing.contains(r.getKnowledgePointId())) {
                    continue;
                }
                related.add(toRef(r));
                existing.add(r.getKnowledgePointId());
            }
        }
        return related;
    }

    private KnowledgePointRefDTO toRef(KnowledgePoint kp) {
        KnowledgePointRefDTO ref = new KnowledgePointRefDTO();
        ref.setKnowledgePointId(kp.getKnowledgePointId());
        ref.setTitle(kp.getTitle());
        ref.setDomainId(kp.getDomainId());
        Domain d = domainMapper.selectById(kp.getDomainId());
        ref.setDomainName(d != null ? d.getDomainName() : null);
        return ref;
    }
}