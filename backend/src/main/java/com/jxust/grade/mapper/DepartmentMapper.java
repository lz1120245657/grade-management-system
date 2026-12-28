package com.jxust.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxust.grade.entity.Department;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DepartmentMapper extends BaseMapper<Department> {

    /** 查询学院列表并统计专业数、学生数 */
    List<Department> selectListWithStats(@Param("keyword") String keyword);
}