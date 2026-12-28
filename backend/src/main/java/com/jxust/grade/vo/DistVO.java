package com.jxust.grade.vo;

import lombok.Data;

/**
 * 成绩分数段分布 VO
 */
@Data
public class DistVO {
    /** 不及格（<60） */
    private Integer failCount;
    /** 及格（60-69） */
    private Integer passCount;
    /** 中等（70-79） */
    private Integer averageCount;
    /** 良好（80-89） */
    private Integer goodCount;
    /** 优秀（90-100） */
    private Integer excellentCount;
}