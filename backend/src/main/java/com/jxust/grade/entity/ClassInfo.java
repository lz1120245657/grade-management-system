package com.jxust.grade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 班级实体
 */
@Data
@TableName("class_info")
public class ClassInfo {
    @TableId(type = IdType.AUTO)
    private Long id;
    @NotBlank(message = "班级编码不能为空")
    private String classCode;
    @NotBlank(message = "班级名称不能为空")
    private String className;
    @NotNull(message = "所属专业不能为空")
    private Long majorId;
    @NotNull(message = "年级不能为空")
    private Integer grade;
    private String counselor;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String majorName;
    @TableField(exist = false)
    private String deptName;
    @TableField(exist = false)
    private Long studentCount;
}