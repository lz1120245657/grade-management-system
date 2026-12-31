package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.LoginUser;
import com.jxust.grade.common.ScoreUtil;
import com.jxust.grade.common.UserContext;
import com.jxust.grade.dto.GradeSaveRequest;
import com.jxust.grade.dto.ReviewRequest;
import com.jxust.grade.entity.Course;
import com.jxust.grade.entity.CourseOffering;
import com.jxust.grade.entity.Enrollment;
import com.jxust.grade.entity.Grade;
import com.jxust.grade.mapper.CourseMapper;
import com.jxust.grade.mapper.CourseOfferingMapper;
import com.jxust.grade.mapper.GradeMapper;
import com.jxust.grade.vo.GradeRecordVO;
import com.jxust.grade.vo.GradeSheetVO;
import com.jxust.grade.vo.SemesterGradesVO;
import com.jxust.grade.vo.SemesterSummaryVO;
import com.jxust.grade.vo.StudentGradeVO;
import com.jxust.grade.vo.TranscriptVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 成绩管理服务：成绩录入、提交审核、审核发布、撤回、查询与成绩单
 * <p>
 * 成绩状态流转：DRAFT(草稿) → SUBMITTED(待审核) → PUBLISHED(已发布)
 *                                       ↘ REJECTED(已驳回) → 教师修改 → SUBMITTED
 *               PUBLISHED(已发布) → 管理员撤回发布 → DRAFT(草稿)
 */
@Service
@RequiredArgsConstructor
public class GradeService {

    private final GradeMapper gradeMapper;
    private final CourseOfferingMapper offeringMapper;
    private final CourseMapper courseMapper;

    /**
     * 查询教学班成绩录入单（含学生名单与成绩）
     */
    public GradeSheetVO getSheet(Long offeringId) {
        CourseOffering offering = offeringMapper.selectOfferingDetail(offeringId);
        if (offering == null) {
            throw new BusinessException("教学班不存在");
        }
        LoginUser user = UserContext.get();
        boolean admin = "ADMIN".equals(user.getRole());
        boolean owner = "TEACHER".equals(user.getRole()) && offering.getTeacherId().equals(user.getRefId());
        if (!admin && !owner) {
            throw new BusinessException(403, "无权查看该教学班成绩");
        }
        Course course = requireCourse(offering.getCourseId());
        List<Enrollment> students = offeringMapper.selectOfferingStudents(offeringId);
        GradeSheetVO vo = new GradeSheetVO();
        vo.setOffering(offering);
        vo.setStudents(students);
        vo.setOwner(owner);
        vo.setUsualRatio(course.getUsualRatio());
        vo.setExamRatio(course.getExamRatio());
        boolean editableStatus = "DRAFT".equals(offering.getGradeStatus()) || "REJECTED".equals(offering.getGradeStatus());
        vo.setCanEdit(owner && editableStatus);
        return vo;
    }

    /**
     * 保存单个学生成绩（草稿/驳回后修改）
     */
    @Transactional(rollbackFor = Exception.class)
    public void save(GradeSaveRequest req) {
        saveInternal(req);
    }

    /**
     * 批量保存成绩
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchSave(List<GradeSaveRequest> list) {
        if (list == null || list.isEmpty()) {
            throw new BusinessException("保存的成绩列表不能为空");
        }
        Long offeringId = list.get(0).getOfferingId();
        if (offeringId == null) {
            throw new BusinessException("教学班不能为空");
        }
        CourseOffering offering = offeringMapper.selectOfferingDetail(offeringId);
        if (offering == null) {
            throw new BusinessException("教学班不存在");
        }
        checkTeacherEditable(offering);
        Course course = requireCourse(offering.getCourseId());
        for (GradeSaveRequest req : list) {
            req.setOfferingId(offeringId);
            updateGrade(req, course.getUsualRatio(), course.getExamRatio());
        }
    }

    /**
     * 教师提交成绩审核：要求全部学生成绩已录入完整
     */
    @Transactional(rollbackFor = Exception.class)
    public void submit(Long offeringId) {
        CourseOffering offering = offeringMapper.selectOfferingDetail(offeringId);
        if (offering == null) {
            throw new BusinessException("教学班不存在");
        }
        checkTeacherEditable(offering);
        List<Enrollment> students = offeringMapper.selectOfferingStudents(offeringId);
        if (students.isEmpty()) {
            throw new BusinessException("教学班暂无学生名单，无法提交成绩");
        }
        int missing = 0;
        for (Enrollment row : students) {
            if (row.getUsualScore() == null || row.getExamScore() == null) {
                missing++;
            }
        }
        if (missing > 0) {
            throw new BusinessException("还有 " + missing + " 名学生未录入完整成绩，请全部录入后再提交");
        }
        LambdaUpdateWrapper<Grade> update = new LambdaUpdateWrapper<Grade>()
                .eq(Grade::getOfferingId, offeringId)
                .set(Grade::getStatus, "SUBMITTED")
                .set(Grade::getSubmitTime, LocalDateTime.now())
                .set(Grade::getReviewTime, null)
                .set(Grade::getReviewerId, null)
                .set(Grade::getReviewComment, null);
        gradeMapper.update(null, update);
    }

    /**
     * 管理员审核成绩：通过则发布，不通过则驳回并填写原因
     */
    @Transactional(rollbackFor = Exception.class)
    public void review(ReviewRequest req) {
        CourseOffering offering = offeringMapper.selectOfferingDetail(req.getOfferingId());
        if (offering == null) {
            throw new BusinessException("教学班不存在");
        }
        if (!"SUBMITTED".equals(offering.getGradeStatus())) {
            throw new BusinessException("该教学班当前不在待审核状态，无法审核");
        }
        boolean approved = Boolean.TRUE.equals(req.getApproved());
        String comment = req.getComment();
        if (!approved && !StringUtils.hasText(comment)) {
            throw new BusinessException("驳回成绩时必须填写驳回原因");
        }
        LambdaUpdateWrapper<Grade> update = new LambdaUpdateWrapper<Grade>()
                .eq(Grade::getOfferingId, req.getOfferingId())
                .eq(Grade::getStatus, "SUBMITTED")
                .set(Grade::getStatus, approved ? "PUBLISHED" : "REJECTED")
                .set(Grade::getReviewTime, LocalDateTime.now())
                .set(Grade::getReviewerId, UserContext.userId())
                .set(Grade::getReviewComment, StringUtils.hasText(comment) ? comment.trim()
                        : (approved ? "审核通过" : "审核驳回"));
        gradeMapper.update(null, update);
    }

    /**
     * 管理员撤回已发布成绩：状态回到草稿，教师可修改后重新提交
     */
    @Transactional(rollbackFor = Exception.class)
    public void withdraw(Long offeringId, String reason) {
        CourseOffering offering = offeringMapper.selectOfferingDetail(offeringId);
        if (offering == null) {
            throw new BusinessException("教学班不存在");
        }
        if (!"PUBLISHED".equals(offering.getGradeStatus())) {
            throw new BusinessException("只有已发布的成绩才允许撤回");
        }
        String comment = "管理员撤回发布" + (StringUtils.hasText(reason) ? "：" + reason.trim() : "");
        LambdaUpdateWrapper<Grade> update = new LambdaUpdateWrapper<Grade>()
                .eq(Grade::getOfferingId, offeringId)
                .set(Grade::getStatus, "DRAFT")
                .set(Grade::getReviewTime, LocalDateTime.now())
                .set(Grade::getReviewerId, UserContext.userId())
                .set(Grade::getReviewComment, comment);
        gradeMapper.update(null, update);
    }

    /**
     * 管理员综合成绩查询
     */
    public IPage<GradeRecordVO> query(int page, int size, Long semesterId, Long deptId, Long courseId,
                                      Long teacherId, Long classId, String status, String keyword) {
        return gradeMapper.selectGradeQuery(new Page<>(page, size), semesterId, deptId, courseId,
                teacherId, classId, status, keyword);
    }

    /**
     * 学生查询本人已发布成绩
     */
    public List<StudentGradeVO> myGrades(Long semesterId) {
        return gradeMapper.selectStudentGrades(UserContext.refId(), semesterId);
    }

    /**
     * 学生成绩单（按学期分组 + 累计汇总）
     */
    public TranscriptVO transcript(Long semesterId) {
        List<StudentGradeVO> grades = gradeMapper.selectStudentGrades(UserContext.refId(), semesterId);
        Map<Long, List<StudentGradeVO>> grouped = new LinkedHashMap<>();
        for (StudentGradeVO g : grades) {
            grouped.computeIfAbsent(g.getSemesterId(), k -> new ArrayList<>()).add(g);
        }
        List<SemesterGradesVO> semesters = new ArrayList<>();
        for (Map.Entry<Long, List<StudentGradeVO>> entry : grouped.entrySet()) {
            List<StudentGradeVO> list = entry.getValue();
            StudentGradeVO first = list.get(0);
            SemesterSummaryVO summary = summarize(entry.getKey(), first.getSemesterCode(), first.getSemesterName(), list);
            SemesterGradesVO sem = new SemesterGradesVO();
            sem.setSemesterId(summary.getSemesterId());
            sem.setSemesterCode(summary.getSemesterCode());
            sem.setSemesterName(summary.getSemesterName());
            sem.setCourseCount(summary.getCourseCount());
            sem.setGpa(summary.getGpa());
            sem.setWeightedAvg(summary.getWeightedAvg());
            sem.setTotalCredits(summary.getTotalCredits());
            sem.setEarnedCredits(summary.getEarnedCredits());
            sem.setFailCount(summary.getFailCount());
            sem.setCourses(list);
            semesters.add(sem);
        }
        TranscriptVO vo = new TranscriptVO();
        vo.setSemesters(semesters);
        vo.setOverall(summarize(null, null, "累计", grades));
        return vo;
    }

    /**
     * 对一组已发布成绩进行加权汇总
     */
    public SemesterSummaryVO summarize(Long semesterId, String code, String name, List<StudentGradeVO> list) {
        BigDecimal totalCredits = BigDecimal.ZERO;
        BigDecimal earnedCredits = BigDecimal.ZERO;
        BigDecimal gpWeighted = BigDecimal.ZERO;
        BigDecimal scoreWeighted = BigDecimal.ZERO;
        int fail = 0;
        int count = 0;
        for (StudentGradeVO g : list) {
            if (g.getCredit() == null || g.getTotalScore() == null) {
                continue;
            }
            BigDecimal credit = g.getCredit();
            totalCredits = totalCredits.add(credit);
            scoreWeighted = scoreWeighted.add(g.getTotalScore().multiply(credit));
            gpWeighted = gpWeighted.add((g.getGradePoint() == null ? BigDecimal.ZERO : g.getGradePoint()).multiply(credit));
            if (g.getTotalScore().doubleValue() >= 60) {
                earnedCredits = earnedCredits.add(credit);
            } else {
                fail++;
            }
            count++;
        }
        SemesterSummaryVO vo = new SemesterSummaryVO();
        vo.setSemesterId(semesterId);
        vo.setSemesterCode(code);
        vo.setSemesterName(name);
        vo.setCourseCount(count);
        vo.setTotalCredits(totalCredits.setScale(1, RoundingMode.HALF_UP));
        vo.setEarnedCredits(earnedCredits.setScale(1, RoundingMode.HALF_UP));
        vo.setFailCount(fail);
        if (totalCredits.signum() > 0) {
            vo.setGpa(gpWeighted.divide(totalCredits, 2, RoundingMode.HALF_UP));
            vo.setWeightedAvg(scoreWeighted.divide(totalCredits, 1, RoundingMode.HALF_UP));
        } else {
            vo.setGpa(BigDecimal.ZERO.setScale(2));
            vo.setWeightedAvg(BigDecimal.ZERO.setScale(1));
        }
        return vo;
    }

    /* ------------------------------------------------------------------ */

    private void saveInternal(GradeSaveRequest req) {
        CourseOffering offering = offeringMapper.selectOfferingDetail(req.getOfferingId());
        if (offering == null) {
            throw new BusinessException("教学班不存在");
        }
        checkTeacherEditable(offering);
        Course course = requireCourse(offering.getCourseId());
        updateGrade(req, course.getUsualRatio(), course.getExamRatio());
    }

    private Course requireCourse(Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        if (course.getUsualRatio() == null || course.getExamRatio() == null) {
            throw new BusinessException("课程成绩比例尚未配置，请联系教务管理员");
        }
        return course;
    }

    private void checkTeacherEditable(CourseOffering offering) {
        LoginUser user = UserContext.get();
        if (!"TEACHER".equals(user.getRole()) || !offering.getTeacherId().equals(user.getRefId())) {
            throw new BusinessException(403, "只有该教学班的授课教师可以录入和提交成绩");
        }
        if ("SUBMITTED".equals(offering.getGradeStatus())) {
            throw new BusinessException("成绩已提交，正在等待教务审核，暂不能修改");
        }
        if ("PUBLISHED".equals(offering.getGradeStatus())) {
            throw new BusinessException("成绩已发布，如需修改请联系教务管理员撤回");
        }
    }

    private void updateGrade(GradeSaveRequest req, BigDecimal usualRatio, BigDecimal examRatio) {
        Grade grade = gradeMapper.selectOne(new LambdaQueryWrapper<Grade>()
                .eq(Grade::getOfferingId, req.getOfferingId())
                .eq(Grade::getStudentId, req.getStudentId()));
        if (grade == null) {
            throw new BusinessException("该学生不在教学班名单中，无法录入成绩");
        }
        if (!"DRAFT".equals(grade.getStatus()) && !"REJECTED".equals(grade.getStatus())) {
            throw new BusinessException("成绩当前状态不允许修改");
        }
        BigDecimal total = ScoreUtil.calcTotal(req.getUsualScore(), req.getExamScore(), usualRatio, examRatio);
        grade.setUsualScore(req.getUsualScore());
        grade.setExamScore(req.getExamScore());
        grade.setTotalScore(total);
        grade.setGradePoint(ScoreUtil.calcGradePoint(total));
        grade.setGradeLevel(ScoreUtil.calcLevel(total));
        grade.setUpdateBy(UserContext.userId());
        gradeMapper.updateById(grade);
    }
}