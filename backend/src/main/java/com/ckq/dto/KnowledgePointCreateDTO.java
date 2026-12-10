package com.ckq.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 知识点创建 DTO（FR-06.1/FR-06.4）
 */
@Data
public class KnowledgePointCreateDTO {

    @NotBlank(message = "知识点标题不能为空")
    @Size(max = 100, message = "知识点标题长度不能超过 100 字符")
    private String title;

    @NotBlank(message = "所属领域标识不能为空")
    private String domainId;

    private String courseId;

    private String topicId;

    @NotBlank(message = "知识内容正文不能为空")
    @Size(max = 50000, message = "知识内容正文长度不能超过 50000 字符")
    private String content;

    @Size(max = 20, message = "核心概念标签数量不能超过 20 个")
    private List<String> conceptTags;

    private List<String> relatedKnowledgePointIds;

    private String status;
}