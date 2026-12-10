package com.ckq.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ckq.common.AppConstants;
import com.ckq.common.EsIndices;
import com.ckq.common.exception.ValidationFailedException;
import com.ckq.common.util.IdUtil;
import com.ckq.common.util.JsonUtil;
import com.ckq.dto.BookChapterCreateDTO;
import com.ckq.dto.BookCreateDTO;
import com.ckq.dto.KnowledgePointCreateDTO;
import com.ckq.dto.KnowledgePointUpdateDTO;
import com.ckq.entity.*;
import com.ckq.enums.Status;
import com.ckq.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 内容管理服务：知识点/领域/课程/著作/章节的录入/编辑/上下架编排
 * 字段校验失败返回 400 不写入数据库；上下架同步触发 ES 索引更新；审计日志记录
 * FR-06.1 ~ FR-06.4 / NFR-03.4 / R-01
 */
@Service
@Transactional
public class ContentAdminService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private KnowledgePointMapper knowledgePointMapper;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private BookChapterMapper bookChapterMapper;

    @Autowired
    private DomainMapper domainMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private IndexSyncMessageMapper indexSyncMessageMapper;

    @Autowired
    private AuditLogMapper auditLogMapper;

    @Autowired
    private AuditLogger auditLogger;

    @Autowired
    private FieldValidator fieldValidator;

    // ---------- 知识点 ----------

    /**
     * 知识点录入
     */
    public String createKnowledgePoint(KnowledgePointCreateDTO dto) {
        List<String> missing = fieldValidator.validateKnowledgePoint(dto);
        if (!missing.isEmpty()) {
            throw new ValidationFailedException("字段完整性校验失败，缺失字段: " + String.join(",", missing), missing);
        }
        KnowledgePoint kp = new KnowledgePoint();
        kp.setKnowledgePointId(IdUtil.generateId());
        fillKnowledgePoint(kp, dto);
        kp.setCreatedAt(LocalDateTime.now());
        kp.setUpdatedAt(LocalDateTime.now());
        knowledgePointMapper.insert(kp);
        writeSyncMessage(AppConstants.SYNC_OP_INDEX, AppConstants.ENTITY_KNOWLEDGE_POINT,
                kp.getKnowledgePointId(), JsonUtil.toJson(buildKnowledgePointDocument(kp)));
        auditLogger.log("知识点录入", "录入知识点: " + kp.getTitle() + "(" + kp.getKnowledgePointId() + ")");
        return kp.getKnowledgePointId();
    }

    /**
     * 知识点编辑
     */
    public void updateKnowledgePoint(String knowledgePointId, KnowledgePointUpdateDTO dto) {
        KnowledgePoint kp = knowledgePointMapper.selectById(knowledgePointId);
        if (kp == null) {
            throw new com.ckq.common.exception.ResourceNotFoundException("知识点不存在");
        }
        List<String> missing = fieldValidator.validateKnowledgePoint(toCreateDto(dto));
        if (!missing.isEmpty()) {
            throw new ValidationFailedException("字段完整性校验失败，缺失字段: " + String.join(",", missing), missing);
        }
        fillKnowledgePoint(kp, dto);
        kp.setUpdatedAt(LocalDateTime.now());
        knowledgePointMapper.updateById(kp);
        writeSyncMessage(AppConstants.SYNC_OP_INDEX, AppConstants.ENTITY_KNOWLEDGE_POINT,
                kp.getKnowledgePointId(), JsonUtil.toJson(buildKnowledgePointDocument(kp)));
        auditLogger.log("知识点编辑", "编辑知识点: " + kp.getTitle() + "(" + kp.getKnowledgePointId() + ")");
    }

    /**
     * 知识点上下架
     */
    public void updateKnowledgePointStatus(String knowledgePointId, String status) {
        KnowledgePoint kp = knowledgePointMapper.selectById(knowledgePointId);
        if (kp == null) {
            throw new com.ckq.common.exception.ResourceNotFoundException("知识点不存在");
        }
        Status newStatus = resolveStatus(status);
        kp.setStatus(newStatus);
        kp.setUpdatedAt(LocalDateTime.now());
        knowledgePointMapper.updateById(kp);
        if (newStatus == Status.下架) {
            // 下架：从可检索索引移除
            writeSyncMessage(AppConstants.SYNC_OP_DELETE, AppConstants.ENTITY_KNOWLEDGE_POINT,
                    kp.getKnowledgePointId(), null);
        } else {
            writeSyncMessage(AppConstants.SYNC_OP_INDEX, AppConstants.ENTITY_KNOWLEDGE_POINT,
                    kp.getKnowledgePointId(), JsonUtil.toJson(buildKnowledgePointDocument(kp)));
        }
        auditLogger.log("知识点上下架",
                "知识点 " + kp.getTitle() + "(" + kp.getKnowledgePointId() + ") 状态变更为: " + newStatus.getValue());
    }

    // ---------- 著作 ----------

    /**
     * 著作录入
     */
    public String createBook(BookCreateDTO dto) {
        Book book = new Book();
        book.setBookId(IdUtil.generateId());
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setSummary(dto.getSummary());
        book.setDomainId(dto.getDomainId());
        book.setCoverImageId(dto.getCoverImageId());
        book.setStatus(resolveStatus(dto.getStatus()));
        book.setCreatedAt(LocalDateTime.now());
        bookMapper.insert(book);
        auditLogger.log("著作录入", "录入著作: " + book.getTitle() + "(" + book.getBookId() + ")");
        return book.getBookId();
    }

    /**
     * 著作上下架
     */
    public void updateBookStatus(String bookId, String status) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new com.ckq.common.exception.ResourceNotFoundException("著作不存在");
        }
        Status newStatus = resolveStatus(status);
        book.setStatus(newStatus);
        bookMapper.updateById(book);
        // 上下架同步 ES 索引（下架移除该著作所有章节）
        if (newStatus == Status.下架) {
            writeSyncMessage(AppConstants.SYNC_OP_DELETE, AppConstants.ENTITY_BOOK_CHAPTER,
                    bookId, null);
        } else {
            // 上架：重新索引该著作所有章节
            reindexBookChapters(bookId);
        }
        auditLogger.log("著作上下架",
                "著作 " + book.getTitle() + "(" + book.getBookId() + ") 状态变更为: " + newStatus.getValue());
    }

    /**
     * 章节录入
     */
    public void createBookChapter(String bookId, BookChapterCreateDTO dto) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new com.ckq.common.exception.ResourceNotFoundException("著作不存在");
        }
        BookChapter chapter = new BookChapter();
        chapter.setChapterId(IdUtil.generateId());
        chapter.setBookId(bookId);
        chapter.setTitle(dto.getTitle());
        chapter.setLevel(dto.getLevel());
        chapter.setParentChapterId(dto.getParentChapterId());
        chapter.setContent(dto.getContent());
        chapter.setSortOrder(dto.getSortOrder());
        bookChapterMapper.insert(chapter);
        writeSyncMessage(AppConstants.SYNC_OP_INDEX, AppConstants.ENTITY_BOOK_CHAPTER,
                chapter.getChapterId(), JsonUtil.toJson(buildBookChapterDocument(chapter, book)));
        auditLogger.log("章节录入", "录入章节: " + chapter.getTitle() + "(" + chapter.getChapterId() + ")");
    }

    // ---------- 审计日志 ----------

    /**
     * 查询审计日志（只追加不可删改）
     */
    public List<AuditLog> getAuditLogs() {
        LambdaQueryWrapper<AuditLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(AuditLog::getOperatedAt);
        return auditLogMapper.selectList(wrapper);
    }

    // ---------- 内部方法 ----------

    private void fillKnowledgePoint(KnowledgePoint kp, KnowledgePointCreateDTO dto) {
        kp.setTitle(dto.getTitle());
        kp.setDomainId(dto.getDomainId());
        kp.setCourseId(dto.getCourseId());
        kp.setTopicId(dto.getTopicId());
        kp.setContent(dto.getContent());
        kp.setConceptTags(JsonUtil.toJson(dto.getConceptTags()));
        kp.setRelatedKnowledgePointIds(JsonUtil.toJson(dto.getRelatedKnowledgePointIds()));
        kp.setStatus(resolveStatus(dto.getStatus()));
    }

    private KnowledgePointCreateDTO toCreateDto(KnowledgePointUpdateDTO dto) {
        KnowledgePointCreateDTO create = new KnowledgePointCreateDTO();
        create.setTitle(dto.getTitle());
        create.setDomainId(dto.getDomainId());
        create.setCourseId(dto.getCourseId());
        create.setTopicId(dto.getTopicId());
        create.setContent(dto.getContent());
        create.setConceptTags(dto.getConceptTags());
        create.setRelatedKnowledgePointIds(dto.getRelatedKnowledgePointIds());
        create.setStatus(dto.getStatus());
        return create;
    }

    private Status resolveStatus(String status) {
        return AppConstants.STATUS_OFF.equals(status) ? Status.下架 : Status.上架;
    }

    private void writeSyncMessage(String operationType, String entityType, String entityId, String payload) {
        IndexSyncMessage msg = new IndexSyncMessage();
        msg.setMessageId(IdUtil.generateId());
        msg.setOperationType(operationType);
        msg.setEntityType(entityType);
        msg.setEntityId(entityId);
        msg.setPayload(payload);
        msg.setStatus(AppConstants.SYNC_STATUS_PENDING);
        msg.setRetryCount(0);
        msg.setCreatedAt(LocalDateTime.now());
        msg.setUpdatedAt(LocalDateTime.now());
        indexSyncMessageMapper.insert(msg);
    }

    private void reindexBookChapters(String bookId) {
        List<BookChapter> chapters = bookChapterMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BookChapter>()
                        .eq(BookChapter::getBookId, bookId));
        Book book = bookMapper.selectById(bookId);
        for (BookChapter c : chapters) {
            writeSyncMessage(AppConstants.SYNC_OP_INDEX, AppConstants.ENTITY_BOOK_CHAPTER,
                    c.getChapterId(), JsonUtil.toJson(buildBookChapterDocument(c, book)));
        }
    }

    private Map<String, Object> buildKnowledgePointDocument(KnowledgePoint kp) {
        Map<String, Object> doc = new LinkedHashMap<>();
        doc.put("knowledge_point_id", kp.getKnowledgePointId());
        doc.put("title", kp.getTitle());
        doc.put("content", kp.getContent());
        doc.put("domain_id", kp.getDomainId());
        doc.put("domain_name", domainName(kp.getDomainId()));
        doc.put("course_id", kp.getCourseId());
        doc.put("course_name", courseName(kp.getCourseId()));
        doc.put("type", AppConstants.TYPE_KNOWLEDGE_POINT);
        doc.put("status", kp.getStatus().getValue());
        doc.put("updated_at", LocalDateTime.now().format(DATE_FORMATTER));
        return doc;
    }

    private Map<String, Object> buildBookChapterDocument(BookChapter c, Book book) {
        Map<String, Object> doc = new LinkedHashMap<>();
        doc.put("chapter_id", c.getChapterId());
        doc.put("book_id", c.getBookId());
        doc.put("book_title", book != null ? book.getTitle() : null);
        doc.put("title", c.getTitle());
        doc.put("content", c.getContent());
        doc.put("domain_id", book != null ? book.getDomainId() : null);
        doc.put("domain_name", domainName(book != null ? book.getDomainId() : null));
        doc.put("level", c.getLevel());
        doc.put("parent_chapter_id", c.getParentChapterId());
        doc.put("sort_order", c.getSortOrder());
        doc.put("type", AppConstants.TYPE_BOOK_CHAPTER);
        doc.put("status", book != null ? book.getStatus().getValue() : AppConstants.STATUS_ON);
        doc.put("updated_at", LocalDateTime.now().format(DATE_FORMATTER));
        return doc;
    }

    private String domainName(String domainId) {
        if (domainId == null) {
            return null;
        }
        Domain d = domainMapper.selectById(domainId);
        return d != null ? d.getDomainName() : null;
    }

    private String courseName(String courseId) {
        if (courseId == null) {
            return null;
        }
        Course c = courseMapper.selectById(courseId);
        return c != null ? c.getCourseName() : null;
    }
}