package com.ckq.controller;

import com.ckq.dto.BookChapterCreateDTO;
import com.ckq.dto.BookCreateDTO;
import com.ckq.dto.IdResponse;
import com.ckq.dto.KnowledgePointCreateDTO;
import com.ckq.dto.KnowledgePointUpdateDTO;
import com.ckq.dto.StatusUpdateRequest;
import com.ckq.dto.SuccessResponse;
import com.ckq.entity.AuditLog;
import com.ckq.service.ContentAdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 内容管理 Controller（需内容管理员/系统管理员权限，RbacInterceptor 校验）
 * FR-06.1 ~ FR-06.4 / NFR-03.4
 */
@RestController
@RequestMapping("/api/v1")
public class ContentAdminController {

    @Autowired
    private ContentAdminService contentAdminService;

    /**
     * POST /api/v1/admin/knowledge-points — 知识点录入
     */
    @PostMapping("/admin/knowledge-points")
    public IdResponse createKnowledgePoint(@Valid @RequestBody KnowledgePointCreateDTO dto) {
        return new IdResponse(contentAdminService.createKnowledgePoint(dto));
    }

    /**
     * PUT /api/v1/admin/knowledge-points/{knowledgePointId} — 知识点编辑
     */
    @PutMapping("/admin/knowledge-points/{knowledgePointId}")
    public SuccessResponse updateKnowledgePoint(
            @PathVariable String knowledgePointId,
            @Valid @RequestBody KnowledgePointUpdateDTO dto) {
        contentAdminService.updateKnowledgePoint(knowledgePointId, dto);
        return new SuccessResponse(true);
    }

    /**
     * PATCH /api/v1/admin/knowledge-points/{knowledgePointId}/status — 知识点上下架
     */
    @PatchMapping("/admin/knowledge-points/{knowledgePointId}/status")
    public SuccessResponse updateKnowledgePointStatus(
            @PathVariable String knowledgePointId,
            @Valid @RequestBody StatusUpdateRequest request) {
        contentAdminService.updateKnowledgePointStatus(knowledgePointId, request.getStatus());
        return new SuccessResponse(true);
    }

    /**
     * POST /api/v1/admin/books — 著作录入
     */
    @PostMapping("/admin/books")
    public IdResponse createBook(@Valid @RequestBody BookCreateDTO dto) {
        return new IdResponse(contentAdminService.createBook(dto));
    }

    /**
     * POST /api/v1/admin/books/{bookId}/chapters — 章节录入
     */
    @PostMapping("/admin/books/{bookId}/chapters")
    public SuccessResponse createBookChapter(
            @PathVariable String bookId,
            @Valid @RequestBody BookChapterCreateDTO dto) {
        contentAdminService.createBookChapter(bookId, dto);
        return new SuccessResponse(true);
    }

    /**
     * PATCH /api/v1/admin/books/{bookId}/status — 著作上下架
     */
    @PatchMapping("/admin/books/{bookId}/status")
    public SuccessResponse updateBookStatus(
            @PathVariable String bookId,
            @Valid @RequestBody StatusUpdateRequest request) {
        contentAdminService.updateBookStatus(bookId, request.getStatus());
        return new SuccessResponse(true);
    }

    /**
     * GET /api/v1/admin/audit-logs — 审计日志查询（需系统管理员）
     */
    @GetMapping("/admin/audit-logs")
    public List<AuditLog> getAuditLogs() {
        return contentAdminService.getAuditLogs();
    }
}