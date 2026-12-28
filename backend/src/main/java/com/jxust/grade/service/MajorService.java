package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.ClassInfo;
import com.jxust.grade.entity.Major;
import com.jxust.grade.mapper.ClassInfoMapper;
import com.jxust.grade.mapper.DepartmentMapper;
import com.jxust.grade.mapper.MajorMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 专业管理服务
 */
@Service
@RequiredArgsConstructor
public class MajorService {

    private final MajorMapper majorMapper;
    private final DepartmentMapper departmentMapper;
    private final ClassInfoMapper classInfoMapper;

    public IPage<Major> page(int page, int size, String keyword, Long deptId) {
        return majorMapper.selectMajorPage(new Page<>(page, size), keyword, deptId);
    }

    public List<Major> options(Long deptId) {
        return majorMapper.selectOptions(deptId);
    }

    public void create(Major major) {
        checkDept(major.getDeptId());
        checkUnique(major, null);
        major.setId(null);
        if (major.getDuration() == null) {
            major.setDuration(4);
        }
        majorMapper.insert(major);
    }

    public void update(Long id, Major major) {
        if (majorMapper.selectById(id) == null) {
            throw new BusinessException("专业不存在");
        }
        checkDept(major.getDeptId());
        checkUnique(major, id);
        major.setId(id);
        majorMapper.updateById(major);
    }

    public void delete(Long id) {
        Long classCount = classInfoMapper.selectCount(new LambdaQueryWrapper<ClassInfo>().eq(ClassInfo::getMajorId, id));
        if (classCount > 0) {
            throw new BusinessException("该专业下存在班级，无法删除");
        }
        majorMapper.deleteById(id);
    }

    private void checkDept(Long deptId) {
        if (deptId == null || departmentMapper.selectById(deptId) == null) {
            throw new BusinessException("所属学院不存在");
        }
    }

    private void checkUnique(Major major, Long excludeId) {
        LambdaQueryWrapper<Major> w = new LambdaQueryWrapper<Major>()
                .eq(Major::getMajorCode, major.getMajorCode());
        if (excludeId != null) {
            w.ne(Major::getId, excludeId);
        }
        if (majorMapper.selectCount(w) > 0) {
            throw new BusinessException("专业编码已存在");
        }
        LambdaQueryWrapper<Major> w2 = new LambdaQueryWrapper<Major>()
                .eq(Major::getMajorName, major.getMajorName());
        if (excludeId != null) {
            w2.ne(Major::getId, excludeId);
        }
        if (majorMapper.selectCount(w2) > 0) {
            throw new BusinessException("专业名称已存在");
        }
    }
}