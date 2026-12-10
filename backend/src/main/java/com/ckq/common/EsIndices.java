package com.ckq.common;

/**
 * Elasticsearch 索引名称常量（design.md 4.4 节）
 */
public final class EsIndices {

    private EsIndices() {
    }

    /** 知识点索引 */
    public static final String KNOWLEDGE_POINT = "knowledge_point_index";

    /** 著作章节索引 */
    public static final String BOOK_CHAPTER = "book_chapter_index";

    /** 课程章节索引 */
    public static final String COURSE_CHAPTER = "course_chapter_index";
}