package com.ckq.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ckq.dto.CourseChapterNode;
import com.ckq.entity.CourseChapter;
import com.ckq.mapper.CourseChapterMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 课程章节服务：课程章节树构建、章节内容查询
 * FR-02.3
 */
@Service
public class CourseChapterService {

    @Autowired
    private CourseChapterMapper courseChapterMapper;

    @Autowired
    private CourseService courseService;

    /**
     * 构建课程章节树（含章节内容）
     */
    public List<CourseChapterNode> buildChapterTree(String courseId) {
        courseService.getCourse(courseId);
        List<CourseChapter> chapters = courseChapterMapper.selectList(
                new LambdaQueryWrapper<CourseChapter>()
                        .eq(CourseChapter::getCourseId, courseId)
                        .orderByAsc(CourseChapter::getLevel)
                        .orderByAsc(CourseChapter::getSortOrder));

        Map<String, CourseChapterNode> nodeMap = new HashMap<>();
        for (CourseChapter c : chapters) {
            CourseChapterNode node = new CourseChapterNode();
            node.setChapterId(c.getChapterId());
            node.setTitle(c.getTitle());
            node.setLevel(c.getLevel());
            node.setContent(c.getContent());
            node.setChildren(new ArrayList<>());
            nodeMap.put(c.getChapterId(), node);
        }

        List<CourseChapterNode> roots = new ArrayList<>();
        for (CourseChapter c : chapters) {
            CourseChapterNode node = nodeMap.get(c.getChapterId());
            if (c.getParentChapterId() == null) {
                roots.add(node);
            } else {
                CourseChapterNode parent = nodeMap.get(c.getParentChapterId());
                if (parent != null) {
                    parent.getChildren().add(node);
                } else {
                    roots.add(node);
                }
            }
        }
        return roots;
    }
}