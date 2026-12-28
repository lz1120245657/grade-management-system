package com.jxust.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.entity.Teacher;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TeacherMapper extends BaseMapper<Teacher> {

    IPage<Teacher> selectTeacherPage(Page<Teacher> page, @Param("keyword") String keyword, @Param("deptId") Long deptId);

    List<Teacher> selectOptions();

    Teacher selectTeacherDetail(@Param("id") Long id);
}