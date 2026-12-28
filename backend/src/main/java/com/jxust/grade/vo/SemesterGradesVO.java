package com.jxust.grade.vo;

import lombok.Data;

import java.util.List;

/**
 * 学期成绩单 VO：一个学期 + 该学期课程成绩明细
 */
@Data
public class SemesterGradesVO {
    private Long semesterId;
    private String semesterCode;
    private String semesterName;
    private Integer courseCount;
    private java.math.BigDecimal gpa;
    private java.math.BigDecimal weightedAvg;
    private java.math.BigDecimal totalCredits;
    private java.math.BigDecimal earnedCredits;
    private Integer failCount;
    private List<StudentGradeVO> courses;
}