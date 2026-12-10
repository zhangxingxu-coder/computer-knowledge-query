package com.ckq.dto;

import lombok.Data;

import java.util.List;

/**
 * 搜索历史列表响应
 */
@Data
public class SearchHistoryListDTO {

    private List<SearchHistoryDTO> list;

    public SearchHistoryListDTO() {
    }

    public SearchHistoryListDTO(List<SearchHistoryDTO> list) {
        this.list = list;
    }
}