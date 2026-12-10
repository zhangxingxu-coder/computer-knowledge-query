package com.ckq.service;

import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.entity.Course;
import com.ckq.mapper.CourseMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * CourseService 单元测试（FR-02.2 / FR-02.5 / FR-02.6）
 * 覆盖课程列表查询（专业存在性校验）、课程详情查询
 */
@ExtendWith(MockitoExtension.class)
public class CourseServiceTest {

    @Mock
    private CourseMapper courseMapper;

    @Mock
    private MajorService majorService;

    @InjectMocks
    private CourseService courseService;

    private Course course1;
    private Course course2;

    @BeforeEach
    void setUp() {
        course1 = new Course();
        course1.setCourseId("C-001");
        course1.setCourseName("数据结构");
        course1.setMajorId("M-001");
        course1.setDescription("数据结构课程");
        course1.setSortOrder(1);

        course2 = new Course();
        course2.setCourseId("C-002");
        course2.setCourseName("操作系统");
        course2.setMajorId("M-001");
        course2.setDescription("操作系统课程");
        course2.setSortOrder(2);
    }

    // 测试场景：专业存在时返回该专业课程列表
    @Test
    void shouldReturnCourses_whenMajorExists() {
        doNothing().when(majorService).checkMajorExists("M-001");
        when(courseMapper.selectList(any())).thenReturn(Arrays.asList(course1, course2));

        List<Course> result = courseService.listCourses("M-001");

        assertEquals(2, result.size());
        assertEquals("C-001", result.get(0).getCourseId());
        assertEquals("C-002", result.get(1).getCourseId());
        verify(majorService).checkMajorExists("M-001");
        verify(courseMapper).selectList(any());
    }

    // 测试场景：专业不存在时抛出 404，不查询课程
    @Test
    void shouldThrowResourceNotFound_whenMajorNotExists() {
        doThrow(new ResourceNotFoundException("专业不存在")).when(majorService).checkMajorExists("M-999");

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> courseService.listCourses("M-999"));

        assertEquals("专业不存在", ex.getMessage());
        verify(courseMapper, never()).selectList(any());
    }

    // 测试场景：课程存在时返回课程详情
    @Test
    void shouldReturnCourse_whenGetCourseExists() {
        when(courseMapper.selectById("C-001")).thenReturn(course1);

        Course result = courseService.getCourse("C-001");

        assertEquals("C-001", result.getCourseId());
        assertEquals("数据结构", result.getCourseName());
        verify(courseMapper).selectById("C-001");
    }

    // 测试场景：课程不存在时抛出 404
    @Test
    void shouldThrowResourceNotFound_whenGetCourseNotFound() {
        when(courseMapper.selectById("C-999")).thenReturn(null);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> courseService.getCourse("C-999"));

        assertEquals("课程不存在", ex.getMessage());
    }
}