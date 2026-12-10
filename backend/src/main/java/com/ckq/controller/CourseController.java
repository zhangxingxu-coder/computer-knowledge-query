package com.ckq.controller;

import com.ckq.common.PageResult;
import com.ckq.common.util.PaginationUtil;
import com.ckq.dto.CourseDTO;
import com.ckq.dto.CourseChapterNode;
import com.ckq.dto.CourseSearchResultDTO;
import com.ckq.dto.MajorDTO;
import com.ckq.entity.Course;
import com.ckq.entity.Major;
import com.ckq.service.CourseChapterService;
import com.ckq.service.CourseSearchService;
import com.ckq.service.CourseService;
import com.ckq.service.MajorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程 Controller
 * FR-02.1 ~ FR-02.6
 */
@RestController
@RequestMapping("/api/v1")
public class CourseController {

    @Autowired
    private MajorService majorService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private CourseChapterService courseChapterService;

    @Autowired
    private CourseSearchService courseSearchService;

    /**
     * GET /api/v1/majors — 专业列表
     */
    @GetMapping("/majors")
    public PageResult<MajorDTO> listMajors(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int pageSize) {
        List<Major> all = majorService.listMajors();
        List<MajorDTO> dtoList = all.stream().map(this::toMajorDTO).collect(Collectors.toList());
        return PageResult.of((long) dtoList.size(),
                PaginationUtil.paginate(dtoList, page, pageSize));
    }

    /**
     * GET /api/v1/majors/{majorId}/courses — 专业课程列表
     */
    @GetMapping("/majors/{majorId}/courses")
    public PageResult<CourseDTO> listCourses(
            @PathVariable String majorId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int pageSize) {
        List<Course> all = courseService.listCourses(majorId);
        List<CourseDTO> dtoList = all.stream().map(this::toCourseDTO).collect(Collectors.toList());
        return PageResult.of((long) dtoList.size(),
                PaginationUtil.paginate(dtoList, page, pageSize));
    }

    /**
     * GET /api/v1/courses/{courseId} — 课程章节树
     */
    @GetMapping("/courses/{courseId}")
    public List<CourseChapterNode> getChapterTree(@PathVariable String courseId) {
        return courseChapterService.buildChapterTree(courseId);
    }

    /**
     * GET /api/v1/courses/{courseId}/search — 课程内检索
     */
    @GetMapping("/courses/{courseId}/search")
    public PageResult<CourseSearchResultDTO> search(
            @PathVariable String courseId,
            @RequestParam("q") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        List<CourseSearchResultDTO> all = courseSearchService.search(courseId, keyword);
        return PageResult.of((long) all.size(),
                PaginationUtil.paginate(all, page, pageSize));
    }

    private MajorDTO toMajorDTO(Major m) {
        MajorDTO dto = new MajorDTO();
        dto.setMajorId(m.getMajorId());
        dto.setMajorName(m.getMajorName());
        dto.setDescription(m.getDescription());
        dto.setSortOrder(m.getSortOrder());
        return dto;
    }

    private CourseDTO toCourseDTO(Course c) {
        CourseDTO dto = new CourseDTO();
        dto.setCourseId(c.getCourseId());
        dto.setCourseName(c.getCourseName());
        dto.setMajorId(c.getMajorId());
        dto.setDescription(c.getDescription());
        dto.setSortOrder(c.getSortOrder());
        return dto;
    }
}