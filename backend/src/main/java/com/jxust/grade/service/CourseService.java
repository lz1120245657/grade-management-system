package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.ScoreUtil;
import com.jxust.grade.entity.Course;
import com.jxust.grade.entity.CourseOffering;
import com.jxust.grade.entity.Grade;
import com.jxust.grade.mapper.CourseMapper;
import com.jxust.grade.mapper.CourseOfferingMapper;
import com.jxust.grade.mapper.DepartmentMapper;
import com.jxust.grade.mapper.GradeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 课程管理服务
 */
@Service
@RequiredArgsConstructor
public class CourseService {

    private static final BigDecimal DEFAULT_USUAL_RATIO = new BigDecimal("30");
    private static final BigDecimal DEFAULT_EXAM_RATIO = new BigDecimal("70");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final CourseMapper courseMapper;
    private final DepartmentMapper departmentMapper;
    private final CourseOfferingMapper offeringMapper;
    private final GradeMapper gradeMapper;

    public IPage<Course> page(int page, int size, String keyword, Long deptId, String courseType) {
        return courseMapper.selectCoursePage(new Page<>(page, size), keyword, deptId, courseType);
    }

    public List<Course> options() {
        return courseMapper.selectOptions();
    }

    @Transactional(rollbackFor = Exception.class)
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
        fillDefaultRatios(course, null);
        validateRatios(course);
        courseMapper.insert(course);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, Course course) {
        Course existing = courseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("课程不存在");
        }
        if (departmentMapper.selectById(course.getDeptId()) == null) {
            throw new BusinessException("开课学院不存在");
        }
        checkUnique(course, id);
        fillDefaultRatios(course, existing);
        validateRatios(course);
        course.setId(id);
        courseMapper.updateById(course);
        recalculateEditableGrades(id, course.getUsualRatio(), course.getExamRatio());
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

    private void fillDefaultRatios(Course course, Course existing) {
        BigDecimal usual = course.getUsualRatio();
        BigDecimal exam = course.getExamRatio();
        if (usual == null && exam == null) {
            usual = existing != null && existing.getUsualRatio() != null ? existing.getUsualRatio() : DEFAULT_USUAL_RATIO;
            exam = existing != null && existing.getExamRatio() != null ? existing.getExamRatio() : DEFAULT_EXAM_RATIO;
        } else if (usual == null) {
            usual = HUNDRED.subtract(exam);
        } else if (exam == null) {
            exam = HUNDRED.subtract(usual);
        }
        course.setUsualRatio(usual);
        course.setExamRatio(exam);
    }

    private void validateRatios(Course course) {
        BigDecimal usual = course.getUsualRatio();
        BigDecimal exam = course.getExamRatio();
        if (usual == null || exam == null) {
            throw new BusinessException("请填写平时成绩比例和期末成绩比例");
        }
        if (usual.compareTo(BigDecimal.ZERO) < 0 || usual.compareTo(HUNDRED) > 0
                || exam.compareTo(BigDecimal.ZERO) < 0 || exam.compareTo(HUNDRED) > 0) {
            throw new BusinessException("成绩比例必须在 0% 到 100% 之间");
        }
        if (usual.add(exam).compareTo(HUNDRED) != 0) {
            throw new BusinessException("平时成绩比例与期末成绩比例之和必须等于 100%");
        }
    }

    /**
     * 课程比例修改后，重新计算该课程尚未提交审核的成绩（草稿、已驳回），
     * 已提交与已发布成绩保持原口径，避免审核中或历史成绩发生变化。
     */
    private void recalculateEditableGrades(Long courseId, BigDecimal usualRatio, BigDecimal examRatio) {
        List<CourseOffering> offerings = offeringMapper.selectList(new LambdaQueryWrapper<CourseOffering>()
                .eq(CourseOffering::getCourseId, courseId));
        if (offerings.isEmpty()) {
            return;
        }
        List<Long> offeringIds = offerings.stream().map(CourseOffering::getId).toList();
        List<Grade> grades = gradeMapper.selectList(new LambdaQueryWrapper<Grade>()
                .in(Grade::getOfferingId, offeringIds)
                .in(Grade::getStatus, List.of("DRAFT", "REJECTED"))
                .isNotNull(Grade::getUsualScore)
                .isNotNull(Grade::getExamScore));
        for (Grade grade : grades) {
            BigDecimal total = ScoreUtil.calcTotal(grade.getUsualScore(), grade.getExamScore(), usualRatio, examRatio);
            grade.setTotalScore(total);
            grade.setGradePoint(ScoreUtil.calcGradePoint(total));
            grade.setGradeLevel(ScoreUtil.calcLevel(total));
            gradeMapper.updateById(grade);
        }
    }
}
