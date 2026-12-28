package com.jxust.grade.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 教师教学班成绩统计 VO
 */
@Data
public class TeacherOfferingStatVO {
    private Long offeringId;
    private String courseName;
    private String semesterName;
    private String semesterCode;
    private Integer gradedCount;
    private BigDecimal avgScore;
    private BigDecimal passRate;
    private BigDecimal excellentRate;
    private BigDecimal maxScore;
    private BigDecimal minScore;
}