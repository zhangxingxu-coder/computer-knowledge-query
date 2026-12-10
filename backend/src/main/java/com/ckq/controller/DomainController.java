package com.ckq.controller;

import com.ckq.common.PageResult;
import com.ckq.common.util.PaginationUtil;
import com.ckq.dto.DomainDTO;
import com.ckq.dto.KnowledgePointDetailDTO;
import com.ckq.dto.KnowledgeTopicNode;
import com.ckq.entity.Domain;
import com.ckq.service.DomainService;
import com.ckq.service.KnowledgePointService;
import com.ckq.service.KnowledgeTopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 领域知识 Controller
 * FR-01.1 ~ FR-01.6
 */
@RestController
@RequestMapping("/api/v1")
public class DomainController {

    @Autowired
    private DomainService domainService;

    @Autowired
    private KnowledgeTopicService knowledgeTopicService;

    @Autowired
    private KnowledgePointService knowledgePointService;

    /**
     * GET /api/v1/domains — 领域列表
     */
    @GetMapping("/domains")
    public PageResult<DomainDTO> listDomains(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int pageSize) {
        List<Domain> all = domainService.listVisibleDomains();
        List<DomainDTO> dtoList = all.stream().map(this::toDTO).collect(Collectors.toList());
        return PageResult.of((long) dtoList.size(),
                PaginationUtil.paginate(dtoList, page, pageSize));
    }

    /**
     * GET /api/v1/domains/{domainId} — 领域详情
     */
    @GetMapping("/domains/{domainId}")
    public DomainDTO getDomain(@PathVariable String domainId) {
        return toDTO(domainService.getDomain(domainId));
    }

    /**
     * GET /api/v1/domains/{domainId}/topics — 领域知识主题树
     */
    @GetMapping("/domains/{domainId}/topics")
    public List<KnowledgeTopicNode> getTopicTree(@PathVariable String domainId) {
        domainService.checkDomainExists(domainId);
        return knowledgeTopicService.buildTopicTree(domainId);
    }

    /**
     * GET /api/v1/knowledge-points/{knowledgePointId} — 知识点详情
     * FR-01.3 / FR-01.4 / FR-01.5
     */
    @GetMapping("/knowledge-points/{knowledgePointId}")
    public KnowledgePointDetailDTO getKnowledgePoint(@PathVariable String knowledgePointId) {
        return knowledgePointService.getDetail(knowledgePointId);
    }

    private DomainDTO toDTO(Domain d) {
        DomainDTO dto = new DomainDTO();
        dto.setDomainId(d.getDomainId());
        dto.setDomainName(d.getDomainName());
        dto.setDescription(d.getDescription());
        dto.setSortOrder(d.getSortOrder());
        dto.setStatus(d.getStatus() != null ? d.getStatus().getValue() : null);
        return dto;
    }
}