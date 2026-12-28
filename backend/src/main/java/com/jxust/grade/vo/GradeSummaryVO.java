package com.jxust.grade.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 成绩汇总指标 VO
 */
@Data
public class GradeSummaryVO {
    private Integer gradedCount;
    private BigDecimal avgScore;
    private BigDecimal passRate;
    private BigDecimal excellentRate;
    private BigDecimal maxScore;
    private BigDecimal minScore;
}