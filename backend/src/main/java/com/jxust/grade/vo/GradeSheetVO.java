package com.jxust.grade.vo;

import com.jxust.grade.entity.CourseOffering;
import com.jxust.grade.entity.Enrollment;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 教学班成绩录入单 VO
 */
@Data
public class GradeSheetVO {
    private CourseOffering offering;
    private List<Enrollment> students;
    /** 当前用户是否可编辑成绩（仅授课教师，且状态为草稿或已驳回） */
    private Boolean canEdit;
    /** 当前用户是否为该教学班授课教师 */
    private Boolean owner;
    /** 本课程平时成绩占比（%） */
    private BigDecimal usualRatio;
    /** 本课程期末成绩占比（%） */
    private BigDecimal examRatio;
}
