package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.ClassInfo;
import com.jxust.grade.entity.Student;
import com.jxust.grade.mapper.ClassInfoMapper;
import com.jxust.grade.mapper.MajorMapper;
import com.jxust.grade.mapper.StudentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 班级管理服务
 */
@Service
@RequiredArgsConstructor
public class ClassService {

    private final ClassInfoMapper classInfoMapper;
    private final MajorMapper majorMapper;
    private final StudentMapper studentMapper;

    public IPage<ClassInfo> page(int page, int size, String keyword, Long majorId, Long deptId, Integer grade) {
        return classInfoMapper.selectClassPage(new Page<>(page, size), keyword, majorId, deptId, grade);
    }

    public List<ClassInfo> options(Long majorId, Integer grade) {
        return classInfoMapper.selectOptions(majorId, grade);
    }

    public void create(ClassInfo clazz) {
        checkMajor(clazz.getMajorId());
        checkUnique(clazz, null);
        clazz.setId(null);
        classInfoMapper.insert(clazz);
    }

    public void update(Long id, ClassInfo clazz) {
        if (classInfoMapper.selectById(id) == null) {
            throw new BusinessException("班级不存在");
        }
        checkMajor(clazz.getMajorId());
        checkUnique(clazz, id);
        clazz.setId(id);
        classInfoMapper.updateById(clazz);
    }

    public void delete(Long id) {
        Long count = studentMapper.selectCount(new LambdaQueryWrapper<Student>().eq(Student::getClassId, id));
        if (count > 0) {
            throw new BusinessException("该班级下存在学生，无法删除");
        }
        classInfoMapper.deleteById(id);
    }

    private void checkMajor(Long majorId) {
        if (majorId == null || majorMapper.selectById(majorId) == null) {
            throw new BusinessException("所属专业不存在");
        }
    }

    private void checkUnique(ClassInfo clazz, Long excludeId) {
        LambdaQueryWrapper<ClassInfo> w = new LambdaQueryWrapper<ClassInfo>()
                .eq(ClassInfo::getClassCode, clazz.getClassCode());
        if (excludeId != null) {
            w.ne(ClassInfo::getId, excludeId);
        }
        if (classInfoMapper.selectCount(w) > 0) {
            throw new BusinessException("班级编码已存在");
        }
    }
}