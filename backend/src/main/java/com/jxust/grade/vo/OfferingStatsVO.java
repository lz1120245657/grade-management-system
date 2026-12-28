package com.jxust.grade.vo;

import com.jxust.grade.entity.CourseOffering;
import com.jxust.grade.entity.Enrollment;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 单个教学班成绩统计 VO
 */
@Data
public class OfferingStatsVO {
    private CourseOffering offering;
    private Integer gradedCount;
    private Integer enteredCount;
    private BigDecimal avgScore;
    private BigDecimal maxScore;
    private BigDecimal minScore;
    private BigDecimal passRate;
    private BigDecimal excellentRate;
    private DistVO distribution;
    private List<Enrollment> topStudents;
}