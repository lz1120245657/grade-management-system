package com.jxust.grade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程实体
 */
@Data
@TableName("course")
public class Course {
    @TableId(type = IdType.AUTO)
    private Long id;
    @NotBlank(message = "课程编码不能为空")
    private String courseCode;
    @NotBlank(message = "课程名称不能为空")
    private String courseName;
    @NotNull(message = "开课学院不能为空")
    private Long deptId;
    @NotNull(message = "学分不能为空")
    @DecimalMin(value = "0.5", message = "学分不能小于0.5")
    @DecimalMax(value = "10.0", message = "学分不能大于10")
    private BigDecimal credit;
    @DecimalMin(value = "0", message = "平时成绩比例不能小于0")
    @DecimalMax(value = "100", message = "平时成绩比例不能大于100")
    private BigDecimal usualRatio;
    @DecimalMin(value = "0", message = "期末成绩比例不能小于0")
    @DecimalMax(value = "100", message = "期末成绩比例不能大于100")
    private BigDecimal examRatio;
    private Integer hours;
    private String courseType;
    private String description;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String deptName;
    @TableField(exist = false)
    private Long offeringCount;
}