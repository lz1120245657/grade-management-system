package com.jxust.grade.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 课程成绩统计 VO
 */
@Data
public class CourseStatVO {
    private Long courseId;
    private String courseCode;
    private String courseName;
    private BigDecimal credit;
    private String deptName;
    private Integer studentCount;
    private BigDecimal avgScore;
    private BigDecimal passRate;
    private BigDecimal excellentRate;
    private BigDecimal maxScore;
    private BigDecimal minScore;
}