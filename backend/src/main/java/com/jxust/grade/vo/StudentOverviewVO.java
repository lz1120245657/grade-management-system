package com.jxust.grade.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 学生成绩概览 VO（GPA、排名、趋势、分布）
 */
@Data
public class StudentOverviewVO {
    private String studentNo;
    private String name;
    private String gender;
    private String className;
    private String majorName;
    private String deptName;
    private Integer enrollmentYear;
    private String status;

    private BigDecimal gpa;
    private BigDecimal weightedAvg;
    private BigDecimal totalCredits;
    private BigDecimal earnedCredits;
    private Integer courseCount;
    private Integer failCount;
    private Integer passedCourseCount;

    private Integer classRank;
    private Integer classTotal;
    private Integer majorRank;
    private Integer majorTotal;

    private List<SemesterSummaryVO> trend;
    private DistVO distribution;
}