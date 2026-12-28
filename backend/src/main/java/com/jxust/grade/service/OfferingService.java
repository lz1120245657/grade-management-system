package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.UserContext;
import com.jxust.grade.entity.Course;
import com.jxust.grade.entity.CourseOffering;
import com.jxust.grade.entity.Enrollment;
import com.jxust.grade.entity.Semester;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.mapper.CourseMapper;
import com.jxust.grade.mapper.CourseOfferingMapper;
import com.jxust.grade.mapper.EnrollmentMapper;
import com.jxust.grade.mapper.SemesterMapper;
import com.jxust.grade.mapper.TeacherMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 开课（教学班）管理服务
 */
@Service
@RequiredArgsConstructor
public class OfferingService {

    private final CourseOfferingMapper offeringMapper;
    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;
    private final SemesterMapper semesterMapper;
    private final EnrollmentMapper enrollmentMapper;

    public IPage<CourseOffering> page(int page, int size, Long semesterId, Long teacherId, Long deptId,
                                      String keyword, String gradeStatus) {
        return offeringMapper.selectOfferingPage(new Page<>(page, size), semesterId, teacherId, deptId, keyword, gradeStatus);
    }

    /** 教师查询自己的教学班 */
    public IPage<CourseOffering> myPage(int page, int size, Long semesterId, String gradeStatus) {
        Long teacherId = UserContext.refId();
        return offeringMapper.selectOfferingPage(new Page<>(page, size), semesterId, teacherId, null, null, gradeStatus);
    }

    public CourseOffering detail(Long id) {
        CourseOffering offering = offeringMapper.selectOfferingDetail(id);
        if (offering == null) {
            throw new BusinessException("教学班不存在");
        }
        return offering;
    }

    public void create(CourseOffering offering) {
        Course course = courseMapper.selectById(offering.getCourseId());
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        if (teacherMapper.selectById(offering.getTeacherId()) == null) {
            throw new BusinessException("授课教师不存在");
        }
        if (semesterMapper.selectById(offering.getSemesterId()) == null) {
            throw new BusinessException("学期不存在");
        }
        Long dup = offeringMapper.selectCount(new LambdaQueryWrapper<CourseOffering>()
                .eq(CourseOffering::getCourseId, offering.getCourseId())
                .eq(CourseOffering::getTeacherId, offering.getTeacherId())
                .eq(CourseOffering::getSemesterId, offering.getSemesterId()));
        if (dup > 0) {
            throw new BusinessException("该教师在该学期已开设此课程，请勿重复创建");
        }
        offering.setId(null);
        if (offering.getCapacity() == null) {
            offering.setCapacity(60);
        }
        if (offering.getStatus() == null) {
            offering.setStatus(1);
        }
        offeringMapper.insert(offering);
    }

    public void update(Long id, CourseOffering offering) {
        CourseOffering old = detail(id);
        if (courseMapper.selectById(offering.getCourseId()) == null) {
            throw new BusinessException("课程不存在");
        }
        if (teacherMapper.selectById(offering.getTeacherId()) == null) {
            throw new BusinessException("授课教师不存在");
        }
        if (semesterMapper.selectById(offering.getSemesterId()) == null) {
            throw new BusinessException("学期不存在");
        }
        boolean gradeStarted = (old.getSubmittedCount() != null && old.getSubmittedCount() > 0)
                || (old.getPublishedCount() != null && old.getPublishedCount() > 0);
        if (gradeStarted && (!old.getTeacherId().equals(offering.getTeacherId())
                || !old.getCourseId().equals(offering.getCourseId())
                || !old.getSemesterId().equals(offering.getSemesterId()))) {
            throw new BusinessException("该教学班成绩已提交或已发布，不能更换课程、教师或学期");
        }
        if (offering.getCapacity() != null && old.getEnrolledCount() != null && offering.getCapacity() < old.getEnrolledCount()) {
            throw new BusinessException("容量不能小于当前已选人数（" + old.getEnrolledCount() + "人）");
        }
        offering.setId(id);
        offeringMapper.updateById(offering);
    }

    public void delete(Long id) {
        detail(id);
        Long cnt = enrollmentMapper.selectCount(new LambdaQueryWrapper<Enrollment>().eq(Enrollment::getOfferingId, id));
        if (cnt > 0) {
            throw new BusinessException("该教学班已有选课名单，请先移除学生后再删除");
        }
        offeringMapper.deleteById(id);
    }
}