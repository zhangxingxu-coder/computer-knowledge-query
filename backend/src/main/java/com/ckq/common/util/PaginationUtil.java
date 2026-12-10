package com.ckq.common.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 分页工具：Controller 层对全量结果进行分页
 */
public final class PaginationUtil {

    private PaginationUtil() {
    }

    /**
     * 对列表进行分页
     */
    public static <T> List<T> paginate(List<T> list, int page, int pageSize) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1) {
            pageSize = 10;
        }
        int from = (page - 1) * pageSize;
        if (from >= list.size()) {
            return Collections.emptyList();
        }
        int to = Math.min(from + pageSize, list.size());
        return new ArrayList<>(list.subList(from, to));
    }
}