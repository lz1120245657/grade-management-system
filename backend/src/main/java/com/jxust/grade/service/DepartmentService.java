package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.Course;
import com.jxust.grade.entity.Department;
import com.jxust.grade.entity.Major;
import com.jxust.grade.mapper.CourseMapper;
import com.jxust.grade.mapper.DepartmentMapper;
import com.jxust.grade.mapper.MajorMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 学院管理服务
 */
@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentMapper departmentMapper;
    private final MajorMapper majorMapper;
    private final CourseMapper courseMapper;

    public List<Department> list(String keyword) {
        return departmentMapper.selectListWithStats(keyword);
    }

    public void create(Department dept) {
        checkUnique(dept, null);
        dept.setId(null);
        if (!StringUtils.hasText(dept.getDeptCode()) || !StringUtils.hasText(dept.getDeptName())) {
            throw new BusinessException("学院编码和学院名称不能为空");
        }
        departmentMapper.insert(dept);
    }

    public void update(Long id, Department dept) {
        if (departmentMapper.selectById(id) == null) {
            throw new BusinessException("学院不存在");
        }
        checkUnique(dept, id);
        dept.setId(id);
        departmentMapper.updateById(dept);
    }

    public void delete(Long id) {
        Long majorCount = majorMapper.selectCount(new LambdaQueryWrapper<Major>().eq(Major::getDeptId, id));
        if (majorCount > 0) {
            throw new BusinessException("该学院下存在专业，无法删除");
        }
        Long courseCount = courseMapper.selectCount(new LambdaQueryWrapper<Course>().eq(Course::getDeptId, id));
        if (courseCount > 0) {
            throw new BusinessException("该学院下存在课程，无法删除");
        }
        departmentMapper.deleteById(id);
    }

    private void checkUnique(Department dept, Long excludeId) {
        LambdaQueryWrapper<Department> w = new LambdaQueryWrapper<Department>()
                .eq(Department::getDeptCode, dept.getDeptCode());
        if (excludeId != null) {
            w.ne(Department::getId, excludeId);
        }
        if (departmentMapper.selectCount(w) > 0) {
            throw new BusinessException("学院编码已存在");
        }
    }
}