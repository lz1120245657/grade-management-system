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
 * 专业实体
 */
@Data
@TableName("major")
public class Major {
    @TableId(type = IdType.AUTO)
    private Long id;
    @NotBlank(message = "专业编码不能为空")
    private String majorCode;
    @NotBlank(message = "专业名称不能为空")
    private String majorName;
    @NotNull(message = "所属学院不能为空")
    private Long deptId;
    private Integer duration;
    private String degree;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String deptName;
    @TableField(exist = false)
    private Long classCount;
    @TableField(exist = false)
    private Long studentCount;
}