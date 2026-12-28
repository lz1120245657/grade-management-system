package com.jxust.grade.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 学期成绩汇总 VO（用于学生趋势、成绩单）
 */
@Data
public class SemesterSummaryVO {
    private Long semesterId;
    private String semesterCode;
    private String semesterName;
    private Integer courseCount;
    private BigDecimal gpa;
    private BigDecimal weightedAvg;
    private BigDecimal totalCredits;
    private BigDecimal earnedCredits;
    private Integer failCount;
}