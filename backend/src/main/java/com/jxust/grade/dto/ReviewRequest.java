package com.jxust.grade.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 成绩审核请求参数
 */
@Data
public class ReviewRequest {
    @NotNull(message = "教学班不能为空")
    private Long offeringId;
    @NotNull(message = "审核结果不能为空")
    private Boolean approved;
    private String comment;
}