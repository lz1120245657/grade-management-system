package com.jxust.grade.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 成绩保存请求参数（单条）
 */
@Data
public class GradeSaveRequest {
    @NotNull(message = "教学班不能为空")
    private Long offeringId;
    @NotNull(message = "学生不能为空")
    private Long studentId;
    @NotNull(message = "平时成绩不能为空")
    @DecimalMin(value = "0", message = "平时成绩不能小于0")
    @DecimalMax(value = "100", message = "平时成绩不能大于100")
    private BigDecimal usualScore;
    @NotNull(message = "期末成绩不能为空")
    @DecimalMin(value = "0", message = "期末成绩不能小于0")
    @DecimalMax(value = "100", message = "期末成绩不能大于100")
    private BigDecimal examScore;
}