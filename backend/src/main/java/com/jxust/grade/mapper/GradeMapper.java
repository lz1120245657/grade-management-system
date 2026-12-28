package com.jxust.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.entity.Grade;
import com.jxust.grade.vo.GradeRecordVO;
import com.jxust.grade.vo.StudentGradeVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface GradeMapper extends BaseMapper<Grade> {

    /** 管理员综合成绩查询（多条件分页） */
    IPage<GradeRecordVO> selectGradeQuery(Page<GradeRecordVO> page, @Param("semesterId") Long semesterId,
                                          @Param("deptId") Long deptId, @Param("courseId") Long courseId,
                                          @Param("teacherId") Long teacherId, @Param("classId") Long classId,
                                          @Param("status") String status, @Param("keyword") String keyword);

    /** 学生查询本人已发布成绩 */
    List<StudentGradeVO> selectStudentGrades(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId);
}