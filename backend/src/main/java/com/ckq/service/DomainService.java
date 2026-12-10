package com.ckq.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.entity.Domain;
import com.ckq.enums.Status;
import com.ckq.mapper.DomainMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 领域服务：领域列表查询、详情查询、存在性与上架状态校验
 * FR-01.1 / FR-01.6
 */
@Service
public class DomainService {

    @Autowired
    private DomainMapper domainMapper;

    /**
     * 查询上架领域列表（下架领域对普通用户不可见）
     */
    public List<Domain> listVisibleDomains() {
        LambdaQueryWrapper<Domain> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Domain::getStatus, Status.上架)
                .orderByAsc(Domain::getSortOrder);
        return domainMapper.selectList(wrapper);
    }

    /**
     * 获取领域详情，不存在抛出 404
     */
    public Domain getDomain(String domainId) {
        Domain domain = domainMapper.selectById(domainId);
        if (domain == null) {
            throw new ResourceNotFoundException("领域不存在");
        }
        return domain;
    }

    /**
     * 校验领域存在性
     */
    public void checkDomainExists(String domainId) {
        Domain domain = domainMapper.selectById(domainId);
        if (domain == null) {
            throw new ResourceNotFoundException("领域不存在");
        }
    }
}