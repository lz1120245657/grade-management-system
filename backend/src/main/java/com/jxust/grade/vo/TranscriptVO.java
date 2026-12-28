package com.jxust.grade.vo;

import lombok.Data;

import java.util.List;

/**
 * 学生成绩单 VO
 */
@Data
public class TranscriptVO {
    private List<SemesterGradesVO> semesters;
    /** 累计汇总（全部已发布成绩） */
    private SemesterSummaryVO overall;
}