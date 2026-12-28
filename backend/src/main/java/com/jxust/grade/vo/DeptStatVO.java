package com.jxust.grade.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 学院成绩统计 VO
 */
@Data
public class DeptStatVO {
    private Long deptId;
    private String deptName;
    private Integer gradeCount;
    private BigDecimal avgScore;
    private BigDecimal passRate;
    private BigDecimal excellentRate;
    private BigDecimal failRate;
}