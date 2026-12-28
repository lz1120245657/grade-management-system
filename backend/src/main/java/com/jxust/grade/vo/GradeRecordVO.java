package com.jxust.grade.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成绩查询记录 VO（管理员成绩查询 / 审核明细）
 */
@Data
public class GradeRecordVO {
    private Long id;
    private Long offeringId;
    private Long studentId;
    private String studentNo;
    private String studentName;
    private String className;
    private String majorName;
    private String deptName;
    private String courseCode;
    private String courseName;
    private BigDecimal credit;
    private String teacherName;
    private String semesterCode;
    private String semesterName;
    private BigDecimal usualScore;
    private BigDecimal examScore;
    private BigDecimal totalScore;
    private BigDecimal gradePoint;
    private String gradeLevel;
    private String status;
    private String reviewComment;
    private LocalDateTime submitTime;
    private LocalDateTime reviewTime;
    private LocalDateTime updateTime;
}