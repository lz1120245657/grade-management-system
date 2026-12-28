package com.jxust.grade.vo;

import com.jxust.grade.entity.CourseOffering;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 教师工作台数据 VO
 */
@Data
public class TeacherDashboardVO {
    private String teacherName;
    private String deptName;
    private String title;
    private String semesterName;
    private Long semesterId;

    private Integer offeringCount;
    private Integer studentCount;
    private Integer draftCount;
    private Integer submittedCount;
    private Integer rejectedCount;
    private Integer publishedCount;

    private Integer gradedCount;
    private BigDecimal avgScore;
    private BigDecimal passRate;
    private BigDecimal excellentRate;

    private DistVO distribution;
    private List<CourseOffering> offerings;
    private List<TeacherOfferingStatVO> offeringStats;
}