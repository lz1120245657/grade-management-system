package com.jxust.grade.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 班级成绩统计 VO
 */
@Data
public class ClassStatVO {
    private Long classId;
    private String className;
    private String majorName;
    private String deptName;
    private Integer studentCount;
    private BigDecimal avgScore;
    private BigDecimal passRate;
}