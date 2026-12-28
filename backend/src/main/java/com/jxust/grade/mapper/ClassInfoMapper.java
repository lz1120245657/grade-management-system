package com.jxust.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.entity.ClassInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ClassInfoMapper extends BaseMapper<ClassInfo> {

    IPage<ClassInfo> selectClassPage(Page<ClassInfo> page, @Param("keyword") String keyword,
                                     @Param("majorId") Long majorId, @Param("deptId") Long deptId,
                                     @Param("grade") Integer grade);

    List<ClassInfo> selectOptions(@Param("majorId") Long majorId, @Param("grade") Integer grade);
}