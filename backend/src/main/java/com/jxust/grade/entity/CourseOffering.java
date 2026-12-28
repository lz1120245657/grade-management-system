package com.jxust.grade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 开课（教学班）实体
 */
@Data
@TableName("course_offering")
public class CourseOffering {
    @TableId(type = IdType.AUTO)
    private Long id;
    @NotNull(message = "课程不能为空")
    private Long courseId;
    @NotNull(message = "授课教师不能为空")
    private Long teacherId;
    @NotNull(message = "学期不能为空")
    private Long semesterId;
    private Integer capacity;
    private String location;
    private String schedule;
    private Integer status;
    private LocalDateTime createTime;

    /* ---------- 以下为关联查询字段 ---------- */
    @TableField(exist = false)
    private String courseCode;
    @TableField(exist = false)
    private String courseName;
    @TableField(exist = false)
    private BigDecimal credit;
    @TableField(exist = false)
    private Integer hours;
    @TableField(exist = false)
    private String courseType;
    @TableField(exist = false)
    private Long deptId;
    @TableField(exist = false)
    private String deptName;
    @TableField(exist = false)
    private String teacherNo;
    @TableField(exist = false)
    private String teacherName;
    @TableField(exist = false)
    private String semesterName;
    @TableField(exist = false)
    private String semesterCode;
    @TableField(exist = false)
    private Integer enrolledCount;
    @TableField(exist = false)
    private Integer gradedCount;
    @TableField(exist = false)
    private Integer enteredCount;
    @TableField(exist = false)
    private Integer submittedCount;
    @TableField(exist = false)
    private Integer publishedCount;
    @TableField(exist = false)
    private Integer rejectedCount;
    /** 教学班成绩状态：DRAFT / SUBMITTED / PUBLISHED / REJECTED */
    @TableField(exist = false)
    private String gradeStatus;
}