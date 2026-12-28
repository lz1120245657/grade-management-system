package com.jxust.grade.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 学生视角的成绩记录 VO（仅已发布成绩）
 */
@Data
public class StudentGradeVO {
    private Long gradeId;
    private Long offeringId;
    private Long semesterId;
    private String semesterCode;
    private String semesterName;
    private String courseCode;
    private String courseName;
    private String courseType;
    private BigDecimal credit;
    private String deptName;
    private String teacherName;
    private BigDecimal usualScore;
    private BigDecimal examScore;
    private BigDecimal totalScore;
    private BigDecimal gradePoint;
    private String gradeLevel;
}