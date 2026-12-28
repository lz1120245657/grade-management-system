package com.jxust.grade.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 选课名单操作请求参数
 */
@Data
public class EnrollmentRequest {
    @NotNull(message = "教学班不能为空")
    private Long offeringId;
    @NotNull(message = "请选择学生或班级")
    private Long classId;
    /** 单个添加学生时使用 */
    private Long studentId;
}