package com.jxust.grade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成绩实体
 * status: DRAFT-草稿 / SUBMITTED-待审核 / PUBLISHED-已发布 / REJECTED-已驳回
 */
@Data
@TableName("grade")
public class Grade {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long offeringId;
    private Long studentId;
    private BigDecimal usualScore;
    private BigDecimal examScore;
    private BigDecimal totalScore;
    private BigDecimal gradePoint;
    private String gradeLevel;
    private String status;
    private LocalDateTime submitTime;
    private LocalDateTime reviewTime;
    private Long reviewerId;
    private String reviewComment;
    private Long updateBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}