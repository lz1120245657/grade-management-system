package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.Course;
import com.jxust.grade.entity.CourseOffering;
import com.jxust.grade.mapper.CourseMapper;
import com.jxust.grade.mapper.CourseOfferingMapper;
import com.jxust.grade.mapper.DepartmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 课程管理服务
 */
@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseMapper courseMapper;
    private final DepartmentMapper departmentMapper;
    private final CourseOfferingMapper offeringMapper;

    public IPage<Course> page(int page, int size, String keyword, Long deptId, String courseType) {
        return courseMapper.selectCoursePage(new Page<>(page, size), keyword, deptId, courseType);
    }

    public List<Course> options() {
        return courseMapper.selectOptions();
    }

    public void create(Course course) {
        if (departmentMapper.selectById(course.getDeptId()) == null) {
            throw new BusinessException("开课学院不存在");
        }
        checkUnique(course, null);
        course.setId(null);
        if (course.getHours() == null) {
            course.setHours(48);
        }
        if (course.getCourseType() == null) {
            course.setCourseType("必修");
        }
        courseMapper.insert(course);
    }

    public void update(Long id, Course course) {
        if (courseMapper.selectById(id) == null) {
            throw new BusinessException("课程不存在");
        }
        if (departmentMapper.selectById(course.getDeptId()) == null) {
            throw new BusinessException("开课学院不存在");
        }
        checkUnique(course, id);
        course.setId(id);
        courseMapper.updateById(course);
    }

    public void delete(Long id) {
        Long offeringCount = offeringMapper.selectCount(new LambdaQueryWrapper<CourseOffering>()
                .eq(CourseOffering::getCourseId, id));
        if (offeringCount > 0) {
            throw new BusinessException("该课程已有开课记录，无法删除");
        }
        courseMapper.deleteById(id);
    }

    private void checkUnique(Course course, Long excludeId) {
        LambdaQueryWrapper<Course> w = new LambdaQueryWrapper<Course>()
                .eq(Course::getCourseCode, course.getCourseCode());
        if (excludeId != null) {
            w.ne(Course::getId, excludeId);
        }
        if (courseMapper.selectCount(w) > 0) {
            throw new BusinessException("课程编码已存在");
        }
    }
}