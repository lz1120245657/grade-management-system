package com.jxust.grade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学生实体
 */
@Data
@TableName("student")
public class Student {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    @NotBlank(message = "学号不能为空")
    @Pattern(regexp = "^\\d{8,12}$", message = "学号应为8-12位数字")
    private String studentNo;
    @NotBlank(message = "姓名不能为空")
    private String name;
    private String gender;
    @NotNull(message = "所属班级不能为空")
    private Long classId;
    private Integer enrollmentYear;
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    private String email;
    private String status;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String className;
    @TableField(exist = false)
    private Integer grade;
    @TableField(exist = false)
    private Long majorId;
    @TableField(exist = false)
    private String majorName;
    @TableField(exist = false)
    private Long deptId;
    @TableField(exist = false)
    private String deptName;
}