package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.LoginUser;
import com.jxust.grade.common.UserContext;
import com.jxust.grade.entity.CourseOffering;
import com.jxust.grade.entity.Enrollment;
import com.jxust.grade.entity.Semester;
import com.jxust.grade.entity.Student;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.mapper.CourseOfferingMapper;
import com.jxust.grade.mapper.GradeMapper;
import com.jxust.grade.mapper.SemesterMapper;
import com.jxust.grade.mapper.StatsMapper;
import com.jxust.grade.mapper.StudentMapper;
import com.jxust.grade.mapper.TeacherMapper;
import com.jxust.grade.vo.AdminDashboardVO;
import com.jxust.grade.vo.ClassStatVO;
import com.jxust.grade.vo.CourseStatVO;
import com.jxust.grade.vo.DeptStatVO;
import com.jxust.grade.vo.DistVO;
import com.jxust.grade.vo.GradeSummaryVO;
import com.jxust.grade.vo.OfferingStatsVO;
import com.jxust.grade.vo.SemesterSummaryVO;
import com.jxust.grade.vo.StudentGradeVO;
import com.jxust.grade.vo.StudentOverviewVO;
import com.jxust.grade.vo.StudentRankPoolVO;
import com.jxust.grade.vo.TeacherDashboardVO;
import com.jxust.grade.vo.TeacherOfferingStatVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * 统计分析服务：管理员看板、教师看板、教学班统计、学生成绩概览与排名
 */
@Service
@RequiredArgsConstructor
public class StatsService {

    private final StatsMapper statsMapper;
    private final CourseOfferingMapper offeringMapper;
    private final SemesterMapper semesterMapper;
    private final TeacherMapper teacherMapper;
    private final StudentMapper studentMapper;
    private final GradeMapper gradeMapper;
    private final GradeService gradeService;

    /**
     * 教务管理员数据看板
     *
     * @param semesterId null=当前学期，0=全部学期，其它=指定学期
     */
    public AdminDashboardVO adminDashboard(Long semesterId) {
        Semester selected = null;
        Long querySemesterId;
        if (semesterId == null) {
            selected = currentSemester();
            querySemesterId = selected.getId();
        } else if (semesterId == 0) {
            querySemesterId = null;
        } else {
            selected = semesterMapper.selectById(semesterId);
            if (selected == null) {
                throw new BusinessException("学期不存在");
            }
            querySemesterId = selected.getId();
        }

        AdminDashboardVO vo = new AdminDashboardVO();
        vo.setSemesterId(querySemesterId);
        vo.setSemesterName(selected == null ? "全部学期" : selected.getName());

        Map<String, Object> counts = statsMapper.countBase();
        vo.setStudentCount(toInt(counts.get("studentCount")));
        vo.setTeacherCount(toInt(counts.get("teacherCount")));
        vo.setCourseCount(toInt(counts.get("courseCount")));
        vo.setClassCount(toInt(counts.get("classCount")));
        vo.setMajorCount(toInt(counts.get("majorCount")));

        List<CourseOffering> offerings = offeringMapper.selectOfferingPage(
                new Page<>(1, 500), querySemesterId, null, null, null, null).getRecords();
        vo.setOfferingCount(offerings.size());
        long pending = offerings.stream().filter(o -> "SUBMITTED".equals(o.getGradeStatus())).count();
        vo.setPendingReviewCount((int) pending);
        vo.setOfferings(offerings);

        GradeSummaryVO summary = statsMapper.selectGradeSummary(querySemesterId, null, true);
        if (summary == null || summary.getGradedCount() == null || summary.getGradedCount() == 0) {
            vo.setPublishedGradeCount(0);
            vo.setAvgScore(BigDecimal.ZERO);
            vo.setPassRate(BigDecimal.ZERO);
            vo.setExcellentRate(BigDecimal.ZERO);
        } else {
            vo.setPublishedGradeCount(summary.getGradedCount());
            vo.setAvgScore(nvl(summary.getAvgScore()));
            vo.setPassRate(nvl(summary.getPassRate()));
            vo.setExcellentRate(nvl(summary.getExcellentRate()));
        }

        List<DeptStatVO> deptStats = statsMapper.selectDeptStats(querySemesterId);
        vo.setDeptStats(deptStats);
        vo.setDistribution(statsMapper.selectScoreDistribution(querySemesterId, null, null, true));
        vo.setCourseStats(statsMapper.selectCourseStats(querySemesterId, 8));
        List<ClassStatVO> classStats = statsMapper.selectClassStats(querySemesterId);
        if (classStats.size() > 10) {
            classStats = new ArrayList<>(classStats.subList(0, 10));
        }
        vo.setClassStats(classStats);
        return vo;
    }

    /**
     * 教师工作台数据看板
     */
    public TeacherDashboardVO teacherDashboard(Long semesterId) {
        LoginUser user = UserContext.get();
        Long teacherId = user.getRefId();
        Teacher teacher = teacherMapper.selectTeacherDetail(teacherId);
        if (teacher == null) {
            throw new BusinessException("教师信息不存在");
        }
        Semester selected;
        Long querySemesterId;
        if (semesterId == null) {
            selected = currentSemester();
            querySemesterId = selected == null ? null : selected.getId();
        } else if (semesterId == 0) {
            selected = null;
            querySemesterId = null;
        } else {
            selected = semesterMapper.selectById(semesterId);
            if (selected == null) {
                throw new BusinessException("学期不存在");
            }
            querySemesterId = selected.getId();
        }

        TeacherDashboardVO vo = new TeacherDashboardVO();
        vo.setTeacherName(teacher.getName());
        vo.setDeptName(teacher.getDeptName());
        vo.setTitle(teacher.getTitle());
        vo.setSemesterId(querySemesterId);
        vo.setSemesterName(selected == null ? "全部学期" : selected.getName());

        List<CourseOffering> offerings = offeringMapper.selectOfferingPage(
                new Page<>(1, 500), querySemesterId, teacherId, null, null, null).getRecords();
        vo.setOfferings(offerings);
        vo.setOfferingCount(offerings.size());
        vo.setStudentCount(offerings.stream().mapToInt(o -> o.getEnrolledCount() == null ? 0 : o.getEnrolledCount()).sum());
        vo.setDraftCount((int) offerings.stream().filter(o -> "DRAFT".equals(o.getGradeStatus())).count());
        vo.setSubmittedCount((int) offerings.stream().filter(o -> "SUBMITTED".equals(o.getGradeStatus())).count());
        vo.setRejectedCount((int) offerings.stream().filter(o -> "REJECTED".equals(o.getGradeStatus())).count());
        vo.setPublishedCount((int) offerings.stream().filter(o -> "PUBLISHED".equals(o.getGradeStatus())).count());

        GradeSummaryVO summary = statsMapper.selectGradeSummary(querySemesterId, teacherId, false);
        if (summary == null || summary.getGradedCount() == null || summary.getGradedCount() == 0) {
            vo.setGradedCount(0);
            vo.setAvgScore(BigDecimal.ZERO);
            vo.setPassRate(BigDecimal.ZERO);
            vo.setExcellentRate(BigDecimal.ZERO);
        } else {
            vo.setGradedCount(summary.getGradedCount());
            vo.setAvgScore(nvl(summary.getAvgScore()));
            vo.setPassRate(nvl(summary.getPassRate()));
            vo.setExcellentRate(nvl(summary.getExcellentRate()));
        }
        vo.setDistribution(statsMapper.selectScoreDistribution(querySemesterId, null, teacherId, false));
        List<TeacherOfferingStatVO> offeringStats = statsMapper.selectTeacherOfferingStats(teacherId, querySemesterId);
        vo.setOfferingStats(offeringStats);
        return vo;
    }

    /**
     * 单个教学班成绩统计（管理员或授课教师可查看）
     */
    public OfferingStatsVO offeringStats(Long offeringId) {
        CourseOffering offering = offeringMapper.selectOfferingDetail(offeringId);
        if (offering == null) {
            throw new BusinessException("教学班不存在");
        }
        LoginUser user = UserContext.get();
        boolean admin = "ADMIN".equals(user.getRole());
        boolean owner = "TEACHER".equals(user.getRole()) && offering.getTeacherId().equals(user.getRefId());
        if (!admin && !owner) {
            throw new BusinessException(403, "无权查看该教学班统计");
        }
        List<Enrollment> rows = offeringMapper.selectOfferingStudents(offeringId);
        List<Enrollment> filled = new ArrayList<>();
        for (Enrollment row : rows) {
            if (row.getTotalScore() != null) {
                filled.add(row);
            }
        }
        filled.sort(Comparator.comparing(Enrollment::getTotalScore).reversed());

        OfferingStatsVO vo = new OfferingStatsVO();
        vo.setOffering(offering);
        vo.setGradedCount(filled.size());
        vo.setEnteredCount(filled.size());
        if (filled.isEmpty()) {
            vo.setAvgScore(BigDecimal.ZERO);
            vo.setMaxScore(BigDecimal.ZERO);
            vo.setMinScore(BigDecimal.ZERO);
            vo.setPassRate(BigDecimal.ZERO);
            vo.setExcellentRate(BigDecimal.ZERO);
            vo.setTopStudents(new ArrayList<>());
        } else {
            BigDecimal sum = BigDecimal.ZERO;
            BigDecimal max = filled.get(0).getTotalScore();
            BigDecimal min = filled.get(0).getTotalScore();
            int pass = 0;
            int excellent = 0;
            for (Enrollment r : filled) {
                sum = sum.add(r.getTotalScore());
                if (r.getTotalScore().compareTo(max) > 0) {
                    max = r.getTotalScore();
                }
                if (r.getTotalScore().compareTo(min) < 0) {
                    min = r.getTotalScore();
                }
                if (r.getTotalScore().doubleValue() >= 60) {
                    pass++;
                }
                if (r.getTotalScore().doubleValue() >= 90) {
                    excellent++;
                }
            }
            int n = filled.size();
            vo.setAvgScore(sum.divide(BigDecimal.valueOf(n), 1, RoundingMode.HALF_UP));
            vo.setMaxScore(max);
            vo.setMinScore(min);
            vo.setPassRate(BigDecimal.valueOf(pass * 100.0 / n).setScale(1, RoundingMode.HALF_UP));
            vo.setExcellentRate(BigDecimal.valueOf(excellent * 100.0 / n).setScale(1, RoundingMode.HALF_UP));
            vo.setTopStudents(filled.subList(0, Math.min(5, n)));
        }
        vo.setDistribution(statsMapper.selectScoreDistribution(null, offeringId, null, false));
        return vo;
    }

    /**
     * 学生成绩概览：GPA、加权平均分、学分、班级/专业排名、学期趋势、分数分布
     */
    public StudentOverviewVO studentOverview() {
        Long studentId = UserContext.refId();
        Student student = studentMapper.selectStudentDetail(studentId);
        if (student == null) {
            throw new BusinessException("学生信息不存在");
        }
        List<StudentGradeVO> grades = gradeMapper.selectStudentGrades(studentId, null);
        SemesterSummaryVO overall = gradeService.summarize(null, null, "累计", grades);

        StudentOverviewVO vo = new StudentOverviewVO();
        vo.setStudentNo(student.getStudentNo());
        vo.setName(student.getName());
        vo.setGender(student.getGender());
        vo.setClassName(student.getClassName());
        vo.setMajorName(student.getMajorName());
        vo.setDeptName(student.getDeptName());
        vo.setEnrollmentYear(student.getEnrollmentYear());
        vo.setStatus(student.getStatus());
        vo.setGpa(overall.getGpa());
        vo.setWeightedAvg(overall.getWeightedAvg());
        vo.setTotalCredits(overall.getTotalCredits());
        vo.setEarnedCredits(overall.getEarnedCredits());
        vo.setCourseCount(overall.getCourseCount());
        vo.setFailCount(overall.getFailCount());
        vo.setPassedCourseCount(overall.getCourseCount() - overall.getFailCount());

        // 学期趋势
        Map<Long, List<StudentGradeVO>> grouped = new LinkedHashMap<>();
        for (StudentGradeVO g : grades) {
            grouped.computeIfAbsent(g.getSemesterId(), k -> new ArrayList<>()).add(g);
        }
        List<SemesterSummaryVO> trend = new ArrayList<>();
        for (Map.Entry<Long, List<StudentGradeVO>> entry : grouped.entrySet()) {
            StudentGradeVO first = entry.getValue().get(0);
            trend.add(gradeService.summarize(entry.getKey(), first.getSemesterCode(), first.getSemesterName(), entry.getValue()));
        }
        vo.setTrend(trend);

        // 本人成绩分数段分布
        DistVO dist = new DistVO();
        int fail = 0, pass = 0, average = 0, good = 0, excellent = 0;
        for (StudentGradeVO g : grades) {
            double t = g.getTotalScore() == null ? 0 : g.getTotalScore().doubleValue();
            if (t < 60) {
                fail++;
            } else if (t < 70) {
                pass++;
            } else if (t < 80) {
                average++;
            } else if (t < 90) {
                good++;
            } else {
                excellent++;
            }
        }
        dist.setFailCount(fail);
        dist.setPassCount(pass);
        dist.setAverageCount(average);
        dist.setGoodCount(good);
        dist.setExcellentCount(excellent);
        vo.setDistribution(dist);

        // 班级排名与专业排名（按累计加权平均分）
        List<StudentRankPoolVO> pool = statsMapper.selectStudentRankPool(null);
        int[] classRank = calcRank(pool, p -> p.getClassId().equals(student.getClassId()), studentId);
        int[] majorRank = calcRank(pool, p -> p.getMajorId().equals(student.getMajorId()), studentId);
        vo.setClassRank(classRank[0]);
        vo.setClassTotal(classRank[1]);
        vo.setMajorRank(majorRank[0]);
        vo.setMajorTotal(majorRank[1]);
        return vo;
    }

    private int[] calcRank(List<StudentRankPoolVO> pool, Predicate<StudentRankPoolVO> group, Long selfId) {
        List<StudentRankPoolVO> peers = new ArrayList<>();
        for (StudentRankPoolVO p : pool) {
            if (group.test(p) && p.getWa() != null) {
                peers.add(p);
            }
        }
        peers.sort(Comparator.comparing(StudentRankPoolVO::getWa).reversed());
        int rank = 0;
        for (int i = 0; i < peers.size(); i++) {
            if (peers.get(i).getStudentId().equals(selfId)) {
                rank = i + 1;
                break;
            }
        }
        return new int[]{rank, peers.size()};
    }

    private Semester currentSemester() {
        Semester semester = semesterMapper.selectOne(new LambdaQueryWrapper<Semester>()
                .eq(Semester::getIsCurrent, 1).last("LIMIT 1"));
        if (semester == null) {
            semester = semesterMapper.selectOne(new LambdaQueryWrapper<Semester>()
                    .orderByDesc(Semester::getStartDate).last("LIMIT 1"));
        }
        if (semester == null) {
            throw new BusinessException("系统尚未配置学期信息");
        }
        return semester;
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private int toInt(Object value) {
        return value == null ? 0 : ((Number) value).intValue();
    }
}