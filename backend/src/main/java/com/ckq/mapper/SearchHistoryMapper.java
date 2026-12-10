package com.ckq.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ckq.entity.SearchHistory;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * SearchHistory Mapper
 */
public interface SearchHistoryMapper extends BaseMapper<SearchHistory> {

    /**
     * 查询热门搜索关键词（按出现频次降序）
     */
    @Select("SELECT keyword FROM search_history WHERE user_id IS NOT NULL GROUP BY keyword ORDER BY COUNT(*) DESC, MAX(searched_at) DESC LIMIT #{limit}")
    List<String> selectPopularKeywords(@Param("limit") int limit);
}
