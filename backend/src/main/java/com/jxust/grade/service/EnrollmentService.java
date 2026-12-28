package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.dto.EnrollmentRequest;
import com.jxust.grade.entity.CourseOffering;
import com.jxust.grade.entity.Enrollment;
import com.jxust.grade.entity.Grade;
import com.jxust.grade.entity.Student;
import com.jxust.grade.mapper.CourseOfferingMapper;
import com.jxust.grade.mapper.EnrollmentMapper;
import com.jxust.grade.mapper.GradeMapper;
import com.jxust.grade.mapper.StudentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 选课名单（教学班学生）管理服务
 */
@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentMapper enrollmentMapper;
    private final GradeMapper gradeMapper;
    private final CourseOfferingMapper offeringMapper;
    private final StudentMapper studentMapper;

    /**
     * 单个添加学生到教学班
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(EnrollmentRequest req) {
        if (req.getStudentId() == null) {
            throw new BusinessException("请选择要添加的学生");
        }
        CourseOffering offering = getMutableOffering(req.getOfferingId());
        Student student = studentMapper.selectById(req.getStudentId());
        if (student == null) {
            throw new BusinessException("学生不存在");
        }
        if (countEnrollment(offering.getId(), student.getId()) > 0) {
            throw new BusinessException("该学生已在本教学班名单中");
        }
        if (offering.getEnrolledCount() >= offering.getCapacity()) {
            throw new BusinessException("教学班容量已满（容量 " + offering.getCapacity() + " 人）");
        }
        insertEnrollmentWithGrade(offering.getId(), student.getId());
    }

    /**
     * 按班级批量导入学生到教学班
     *
     * @return 实际导入人数
     */
    @Transactional(rollbackFor = Exception.class)
    public int batchAddByClass(Long offeringId, Long classId) {
        if (classId == null) {
            throw new BusinessException("请选择班级");
        }
        CourseOffering offering = getMutableOffering(offeringId);
        List<Student> students = studentMapper.selectByClassId(classId);
        if (students.isEmpty()) {
            throw new BusinessException("该班级暂无在读学生");
        }
        int added = 0;
        for (Student student : students) {
            if (countEnrollment(offeringId, student.getId()) > 0) {
                continue;
            }
            if (offering.getEnrolledCount() + added >= offering.getCapacity()) {
                throw new BusinessException("教学班容量不足，无法全部导入（容量 " + offering.getCapacity() + " 人）");
            }
            insertEnrollmentWithGrade(offeringId, student.getId());
            added++;
        }
        if (added == 0) {
            throw new BusinessException("该班级学生已全部在本教学班名单中");
        }
        return added;
    }

    /**
     * 从教学班移除学生
     */
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long enrollmentId) {
        Enrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new BusinessException("选课记录不存在");
        }
        getMutableOffering(enrollment.getOfferingId());
        Grade grade = gradeMapper.selectOne(new LambdaQueryWrapper<Grade>()
                .eq(Grade::getOfferingId, enrollment.getOfferingId())
                .eq(Grade::getStudentId, enrollment.getStudentId()));
        if (grade != null && grade.getTotalScore() != null) {
            throw new BusinessException("该学生已录入成绩，无法移出名单");
        }
        if (grade != null) {
            gradeMapper.deleteById(grade.getId());
        }
        enrollmentMapper.deleteById(enrollmentId);
    }

    private CourseOffering getMutableOffering(Long offeringId) {
        CourseOffering offering = offeringMapper.selectOfferingDetail(offeringId);
        if (offering == null) {
            throw new BusinessException("教学班不存在");
        }
        if ("SUBMITTED".equals(offering.getGradeStatus()) || "PUBLISHED".equals(offering.getGradeStatus())) {
            throw new BusinessException("该教学班成绩已提交或已发布，不能调整学生名单");
        }
        return offering;
    }

    private long countEnrollment(Long offeringId, Long studentId) {
        return enrollmentMapper.selectCount(new LambdaQueryWrapper<Enrollment>()
                .eq(Enrollment::getOfferingId, offeringId)
                .eq(Enrollment::getStudentId, studentId));
    }

    private void insertEnrollmentWithGrade(Long offeringId, Long studentId) {
        Enrollment enrollment = new Enrollment();
        enrollment.setOfferingId(offeringId);
        enrollment.setStudentId(studentId);
        enrollment.setEnrollTime(LocalDateTime.now());
        enrollmentMapper.insert(enrollment);

        Grade grade = new Grade();
        grade.setOfferingId(offeringId);
        grade.setStudentId(studentId);
        grade.setStatus("DRAFT");
        gradeMapper.insert(grade);
    }
}