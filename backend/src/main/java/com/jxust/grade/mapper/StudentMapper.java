package com.jxust.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.entity.Student;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface StudentMapper extends BaseMapper<Student> {

    IPage<Student> selectStudentPage(Page<Student> page, @Param("keyword") String keyword,
                                     @Param("classId") Long classId, @Param("majorId") Long majorId,
                                     @Param("deptId") Long deptId, @Param("status") String status);

    Student selectStudentDetail(@Param("id") Long id);

    List<Student> selectByClassId(@Param("classId") Long classId);
}