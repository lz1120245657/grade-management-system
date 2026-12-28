package com.jxust.grade.mapper;

import com.jxust.grade.vo.ClassStatVO;
import com.jxust.grade.vo.CourseStatVO;
import com.jxust.grade.vo.DeptStatVO;
import com.jxust.grade.vo.DistVO;
import com.jxust.grade.vo.GradeSummaryVO;
import com.jxust.grade.vo.StudentRankPoolVO;
import com.jxust.grade.vo.TeacherOfferingStatVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 统计分析 Mapper
 */
public interface StatsMapper {

    /** 基础数量统计：学生、教师、课程、班级、专业、教学班数量 */
    Map<String, Object> countBase();

    /** 按学院统计已发布成绩：平均分、及格率、优秀率、挂科率 */
    List<DeptStatVO> selectDeptStats(@Param("semesterId") Long semesterId);

    /** 成绩分数段分布 */
    DistVO selectScoreDistribution(@Param("semesterId") Long semesterId, @Param("offeringId") Long offeringId,
                                   @Param("teacherId") Long teacherId, @Param("publishedOnly") boolean publishedOnly);

    /** 按课程统计成绩 */
    List<CourseStatVO> selectCourseStats(@Param("semesterId") Long semesterId, @Param("limit") int limit);

    /** 按班级统计成绩 */
    List<ClassStatVO> selectClassStats(@Param("semesterId") Long semesterId);

    /** 成绩汇总指标 */
    GradeSummaryVO selectGradeSummary(@Param("semesterId") Long semesterId, @Param("teacherId") Long teacherId,
                                      @Param("publishedOnly") boolean publishedOnly);

    /** 教师各教学班成绩统计 */
    List<TeacherOfferingStatVO> selectTeacherOfferingStats(@Param("teacherId") Long teacherId,
                                                           @Param("semesterId") Long semesterId);

    /** 学生累计加权平均分池（用于班级/专业排名） */
    List<StudentRankPoolVO> selectStudentRankPool(@Param("semesterId") Long semesterId);
}