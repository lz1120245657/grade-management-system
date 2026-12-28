package com.jxust.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.entity.CourseOffering;
import com.jxust.grade.entity.Enrollment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CourseOfferingMapper extends BaseMapper<CourseOffering> {

    IPage<CourseOffering> selectOfferingPage(Page<CourseOffering> page, @Param("semesterId") Long semesterId,
                                             @Param("teacherId") Long teacherId, @Param("deptId") Long deptId,
                                             @Param("keyword") String keyword, @Param("gradeStatus") String gradeStatus);

    CourseOffering selectOfferingDetail(@Param("id") Long id);

    /** 查询教学班学生名单及对应成绩（成绩单行） */
    List<Enrollment> selectOfferingStudents(@Param("offeringId") Long offeringId);
}