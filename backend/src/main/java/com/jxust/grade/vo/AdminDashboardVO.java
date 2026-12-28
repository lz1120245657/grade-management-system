package com.jxust.grade.vo;

import com.jxust.grade.entity.CourseOffering;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 教务管理员数据看板 VO
 */
@Data
public class AdminDashboardVO {
    private String semesterName;
    private Long semesterId;
    private Integer studentCount;
    private Integer teacherCount;
    private Integer courseCount;
    private Integer classCount;
    private Integer majorCount;
    private Integer offeringCount;
    /** 待审核教学班数 */
    private Integer pendingReviewCount;
    /** 已发布成绩记录数（所选学期） */
    private Integer publishedGradeCount;
    /** 已发布成绩平均分 */
    private BigDecimal avgScore;
    private BigDecimal passRate;
    private BigDecimal excellentRate;

    private List<DeptStatVO> deptStats;
    private DistVO distribution;
    private List<CourseStatVO> courseStats;
    private List<ClassStatVO> classStats;
    /** 所选学期教学班进度列表 */
    private List<CourseOffering> offerings;
}