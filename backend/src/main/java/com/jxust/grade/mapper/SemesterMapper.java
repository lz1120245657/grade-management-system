package com.jxust.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxust.grade.entity.Semester;

import java.util.List;

public interface SemesterMapper extends BaseMapper<Semester> {

    /** 查询学期列表并统计各学期教学班数量 */
    List<Semester> selectListWithCount();
}