package com.jxust.grade.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 学生排名计算用 VO（累计加权平均分）
 */
@Data
public class StudentRankPoolVO {
    private Long studentId;
    private Long classId;
    private Long majorId;
    private BigDecimal wa;
}