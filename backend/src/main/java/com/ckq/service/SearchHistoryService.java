package com.ckq.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ckq.common.util.IdUtil;
import com.ckq.dto.SearchHistoryDTO;
import com.ckq.entity.SearchHistory;
import com.ckq.mapper.SearchHistoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 搜索历史服务：记录、去重、截断至最近 10 条
 * FR-04.8
 */
@Service
public class SearchHistoryService {

    @Autowired
    private SearchHistoryMapper searchHistoryMapper;

    /**
     * 记录搜索历史（同一用户同一关键词去重，仅保留最近时间；截断至 10 条）
     * 匿名用户不记录
     */
    public void recordSearch(String userId, String keyword) {
        if (userId == null || keyword == null || keyword.isBlank()) {
            return;
        }
        LambdaQueryWrapper<SearchHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SearchHistory::getUserId, userId)
                .eq(SearchHistory::getKeyword, keyword);
        SearchHistory existing = searchHistoryMapper.selectOne(wrapper);
        if (existing != null) {
            existing.setSearchedAt(LocalDateTime.now());
            searchHistoryMapper.updateById(existing);
        } else {
            SearchHistory sh = new SearchHistory();
            sh.setRecordId(IdUtil.generateId());
            sh.setUserId(userId);
            sh.setKeyword(keyword);
            sh.setSearchedAt(LocalDateTime.now());
            searchHistoryMapper.insert(sh);
        }
        truncateToLimit(userId);
    }

    /**
     * 查询当前用户最近 10 条搜索历史
     */
    public List<SearchHistoryDTO> getHistory(String userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        List<SearchHistory> list = searchHistoryMapper.selectList(
                new LambdaQueryWrapper<SearchHistory>()
                        .eq(SearchHistory::getUserId, userId)
                        .orderByDesc(SearchHistory::getSearchedAt)
                        .last("LIMIT 10"));
        return list.stream().map(this::toDTO).collect(Collectors.toList());
    }

    private void truncateToLimit(String userId) {
        List<SearchHistory> recent = searchHistoryMapper.selectList(
                new LambdaQueryWrapper<SearchHistory>()
                        .eq(SearchHistory::getUserId, userId)
                        .orderByDesc(SearchHistory::getSearchedAt)
                        .last("LIMIT 10"));
        if (recent.isEmpty()) {
            return;
        }
        Set<String> keepIds = recent.stream()
                .map(SearchHistory::getRecordId)
                .collect(Collectors.toSet());
        LambdaQueryWrapper<SearchHistory> delWrapper = new LambdaQueryWrapper<>();
        delWrapper.eq(SearchHistory::getUserId, userId)
                .notIn(SearchHistory::getRecordId, keepIds);
        searchHistoryMapper.delete(delWrapper);
    }

    private SearchHistoryDTO toDTO(SearchHistory sh) {
        SearchHistoryDTO dto = new SearchHistoryDTO();
        dto.setRecordId(sh.getRecordId());
        dto.setUserId(sh.getUserId());
        dto.setKeyword(sh.getKeyword());
        dto.setSearchedAt(sh.getSearchedAt() != null ? sh.getSearchedAt().toString() : null);
        return dto;
    }
}