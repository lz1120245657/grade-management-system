package com.jxust.grade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 选课（教学班名单）实体
 */
@Data
@TableName("enrollment")
public class Enrollment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long offeringId;
    private Long studentId;
    private LocalDateTime enrollTime;

    /* ---------- 成绩单视角的关联字段 ---------- */
    @TableField(exist = false)
    private Long gradeId;
    @TableField(exist = false)
    private String studentNo;
    @TableField(exist = false)
    private String studentName;
    @TableField(exist = false)
    private String gender;
    @TableField(exist = false)
    private String className;
    @TableField(exist = false)
    private BigDecimal usualScore;
    @TableField(exist = false)
    private BigDecimal examScore;
    @TableField(exist = false)
    private BigDecimal totalScore;
    @TableField(exist = false)
    private BigDecimal gradePoint;
    @TableField(exist = false)
    private String gradeLevel;
    @TableField(exist = false)
    private String gradeStatus;
    @TableField(exist = false)
    private String reviewComment;
    @TableField(exist = false)
    private LocalDateTime updateTime;
}