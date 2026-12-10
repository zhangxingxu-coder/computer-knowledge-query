package com.ckq.service;

import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.dto.CourseChapterNode;
import com.ckq.entity.CourseChapter;
import com.ckq.mapper.CourseChapterMapper;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * CourseChapterService 单元测试（FR-02.3）
 * 覆盖课程章节树构建、课程存在性校验
 */
@ExtendWith(MockitoExtension.class)
public class CourseChapterServiceTest {

    @Mock
    private CourseChapterMapper courseChapterMapper;

    @Mock
    private CourseService courseService;

    @InjectMocks
    private CourseChapterService courseChapterService;

    private CourseChapter ch1;
    private CourseChapter ch2;

    @BeforeEach
    void setUp() {
        ch1 = new CourseChapter();
        ch1.setChapterId("CH-001");
        ch1.setCourseId("C-001");
        ch1.setTitle("线性表");
        ch1.setLevel(1);
        ch1.setParentChapterId(null);
        ch1.setContent("线性表正文");
        ch1.setSortOrder(1);

        ch2 = new CourseChapter();
        ch2.setChapterId("CH-002");
        ch2.setCourseId("C-001");
        ch2.setTitle("顺序表");
        ch2.setLevel(2);
        ch2.setParentChapterId("CH-001");
        ch2.setContent("顺序表正文");
        ch2.setSortOrder(1);
    }

    // 测试场景：构建课程章节树，子章节挂载到父章节并携带正文
    @Test
    void shouldBuildChapterTree_whenCourseExists() {
        when(courseService.getCourse("C-001")).thenReturn(new com.ckq.entity.Course());
        when(courseChapterMapper.selectList(any())).thenReturn(Arrays.asList(ch1, ch2));

        List<CourseChapterNode> roots = courseChapterService.buildChapterTree("C-001");

        assertEquals(1, roots.size());
        assertEquals("CH-001", roots.get(0).getChapterId());
        assertEquals("线性表正文", roots.get(0).getContent());

        assertEquals(1, roots.get(0).getChildren().size());
        assertEquals("CH-002", roots.get(0).getChildren().get(0).getChapterId());
        assertEquals("顺序表正文", roots.get(0).getChildren().get(0).getContent());

        verify(courseService).getCourse("C-001");
        verify(courseChapterMapper).selectList(any());
    }

    // 测试场景：课程不存在时抛出 404，不查询章节
    @Test
    void shouldThrowResourceNotFound_whenCourseNotExists() {
        when(courseService.getCourse("C-999")).thenThrow(new ResourceNotFoundException("课程不存在"));

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> courseChapterService.buildChapterTree("C-999"));

        assertEquals("课程不存在", ex.getMessage());
        verify(courseChapterMapper, never()).selectList(any());
    }

    // 测试场景：父章节不存在时子章节提升为根节点
    @Test
    void shouldPromoteChildToRoot_whenParentNotFound() {
        CourseChapter orphan = new CourseChapter();
        orphan.setChapterId("CH-003");
        orphan.setCourseId("C-001");
        orphan.setTitle("孤儿章节");
        orphan.setLevel(2);
        orphan.setParentChapterId("CH-999");
        orphan.setContent("孤儿正文");
        orphan.setSortOrder(1);

        when(courseService.getCourse("C-001")).thenReturn(new com.ckq.entity.Course());
        when(courseChapterMapper.selectList(any())).thenReturn(Arrays.asList(ch1, orphan));

        List<CourseChapterNode> roots = courseChapterService.buildChapterTree("C-001");

        assertEquals(2, roots.size());
        assertEquals("CH-001", roots.get(0).getChapterId());
        assertEquals("CH-003", roots.get(1).getChapterId());
    }

    // 测试场景：课程下无章节时返回空根列表
    @Test
    void shouldReturnEmptyRoots_whenNoChapters() {
        when(courseService.getCourse("C-001")).thenReturn(new com.ckq.entity.Course());
        when(courseChapterMapper.selectList(any())).thenReturn(Collections.emptyList());

        List<CourseChapterNode> roots = courseChapterService.buildChapterTree("C-001");

        assertTrue(roots.isEmpty());
    }
}