package com.ckq.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.entity.Major;
import com.ckq.mapper.MajorMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 专业服务：专业列表与详情查询
 * FR-02.1 / FR-02.6
 */
@Service
public class MajorService {

    @Autowired
    private MajorMapper majorMapper;

    /**
     * 查询专业列表
     */
    public List<Major> listMajors() {
        LambdaQueryWrapper<Major> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Major::getSortOrder);
        return majorMapper.selectList(wrapper);
    }

    /**
     * 获取专业详情，不存在抛出 404
     */
    public Major getMajor(String majorId) {
        Major major = majorMapper.selectById(majorId);
        if (major == null) {
            throw new ResourceNotFoundException("专业不存在");
        }
        return major;
    }

    /**
     * 校验专业存在性
     */
    public void checkMajorExists(String majorId) {
        Major major = majorMapper.selectById(majorId);
        if (major == null) {
            throw new ResourceNotFoundException("专业不存在");
        }
    }
}