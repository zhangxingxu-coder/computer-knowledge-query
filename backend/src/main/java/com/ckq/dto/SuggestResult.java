package com.ckq.dto;

import lombok.Data;

import java.util.List;

/**
 * 搜索推荐结果（无结果时推荐热门词与相关领域）
 * FR-04.6
 */
@Data
public class SuggestResult {

    private List<String> hotKeywords;
    private List<RelatedDomainDTO> relatedDomains;
}