package com.ckq.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.entity.Course;
import com.ckq.mapper.CourseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 课程服务：课程列表查询、课程详情查询
 * FR-02.2 / FR-02.5 / FR-02.6
 */
@Service
public class CourseService {

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private MajorService majorService;

    /**
     * 查询专业下的课程列表（专业不存在抛出 404）
     */
    public List<Course> listCourses(String majorId) {
        majorService.checkMajorExists(majorId);
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getMajorId, majorId)
                .orderByAsc(Course::getSortOrder);
        return courseMapper.selectList(wrapper);
    }

    /**
     * 获取课程详情，不存在抛出 404
     */
    public Course getCourse(String courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new ResourceNotFoundException("课程不存在");
        }
        return course;
    }
}