package com.ckq.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ckq.dto.RelatedDomainDTO;
import com.ckq.dto.SuggestResult;
import com.ckq.entity.Domain;
import com.ckq.enums.Status;
import com.ckq.mapper.DomainMapper;
import com.ckq.mapper.SearchHistoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 搜索推荐服务：无结果时推荐热门搜索词与相关领域
 * FR-04.6
 */
@Service
public class SearchSuggestService {

    @Autowired
    private SearchHistoryMapper searchHistoryMapper;

    @Autowired
    private DomainMapper domainMapper;

    private static final List<String> DEFAULT_HOT_KEYWORDS = List.of(
            "死锁", "进程调度", "二叉树", "数据结构", "操作系统",
            "计算机网络", "算法", "数据库", "编译原理", "人工智能");

    /**
     * 获取推荐结果
     */
    public SuggestResult suggest() {
        SuggestResult result = new SuggestResult();
        List<String> hotKeywords = searchHistoryMapper.selectPopularKeywords(10);
        if (hotKeywords == null || hotKeywords.isEmpty()) {
            hotKeywords = DEFAULT_HOT_KEYWORDS;
        }
        result.setHotKeywords(hotKeywords);

        List<Domain> domains = domainMapper.selectList(
                new LambdaQueryWrapper<Domain>()
                        .eq(Domain::getStatus, Status.上架)
                        .orderByAsc(Domain::getSortOrder));
        result.setRelatedDomains(domains.stream().map(d -> {
            RelatedDomainDTO dto = new RelatedDomainDTO();
            dto.setDomainId(d.getDomainId());
            dto.setDomainName(d.getDomainName());
            return dto;
        }).collect(Collectors.toList()));
        return result;
    }
}