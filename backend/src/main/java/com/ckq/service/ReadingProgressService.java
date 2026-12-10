package com.ckq.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ckq.common.exception.AuthenticationException;
import com.ckq.common.security.SecurityContext;
import com.ckq.common.util.IdUtil;
import com.ckq.dto.ReadingProgressDTO;
import com.ckq.entity.ReadingProgress;
import com.ckq.mapper.ReadingProgressMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 阅读进度服务：记录与恢复，按用户+著作 upsert 持久化
 * FR-03.5
 */
@Service
public class ReadingProgressService {

    @Autowired
    private ReadingProgressMapper readingProgressMapper;

    @Autowired
    private BookChapterService bookChapterService;

    /**
     * 查询当前用户该著作的阅读进度
     */
    public ReadingProgressDTO getProgress(String bookId) {
        String userId = SecurityContext.getCurrentUserId();
        if (userId == null) {
            return null;
        }
        LambdaQueryWrapper<ReadingProgress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReadingProgress::getUserId, userId)
                .eq(ReadingProgress::getBookId, bookId);
        ReadingProgress rp = readingProgressMapper.selectOne(wrapper);
        if (rp == null) {
            return null;
        }
        return toDTO(rp);
    }

    /**
     * 记录/更新阅读进度（upsert 幂等），返回记录标识
     */
    public String updateProgress(String bookId, String lastChapterId) {
        String userId = SecurityContext.getCurrentUserId();
        if (userId == null) {
            throw new AuthenticationException("请先登录");
        }
        // 校验章节存在且属于该著作
        bookChapterService.getChapter(bookId, lastChapterId);

        LambdaQueryWrapper<ReadingProgress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReadingProgress::getUserId, userId)
                .eq(ReadingProgress::getBookId, bookId);
        ReadingProgress existing = readingProgressMapper.selectOne(wrapper);
        if (existing != null) {
            existing.setLastChapterId(lastChapterId);
            existing.setUpdatedAt(LocalDateTime.now());
            readingProgressMapper.updateById(existing);
            return existing.getRecordId();
        } else {
            ReadingProgress rp = new ReadingProgress();
            rp.setRecordId(IdUtil.generateId());
            rp.setUserId(userId);
            rp.setBookId(bookId);
            rp.setLastChapterId(lastChapterId);
            rp.setUpdatedAt(LocalDateTime.now());
            readingProgressMapper.insert(rp);
            return rp.getRecordId();
        }
    }

    private ReadingProgressDTO toDTO(ReadingProgress rp) {
        ReadingProgressDTO dto = new ReadingProgressDTO();
        dto.setRecordId(rp.getRecordId());
        dto.setUserId(rp.getUserId());
        dto.setBookId(rp.getBookId());
        dto.setLastChapterId(rp.getLastChapterId());
        dto.setUpdatedAt(rp.getUpdatedAt() != null ? rp.getUpdatedAt().toString() : null);
        return dto;
    }
}