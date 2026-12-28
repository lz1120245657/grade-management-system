package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.CourseOffering;
import com.jxust.grade.entity.Semester;
import com.jxust.grade.mapper.CourseOfferingMapper;
import com.jxust.grade.mapper.SemesterMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 学期管理服务
 */
@Service
@RequiredArgsConstructor
public class SemesterService {

    private final SemesterMapper semesterMapper;
    private final CourseOfferingMapper offeringMapper;

    public List<Semester> list() {
        return semesterMapper.selectListWithCount();
    }

    @Transactional(rollbackFor = Exception.class)
    public void create(Semester semester) {
        checkUnique(semester, null);
        if (semester.getEndDate() != null && semester.getStartDate() != null
                && semester.getEndDate().isBefore(semester.getStartDate())) {
            throw new BusinessException("结束日期不能早于开始日期");
        }
        semester.setId(null);
        if (semester.getIsCurrent() != null && semester.getIsCurrent() == 1) {
            clearCurrent();
        } else {
            semester.setIsCurrent(0);
        }
        semesterMapper.insert(semester);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, Semester semester) {
        if (semesterMapper.selectById(id) == null) {
            throw new BusinessException("学期不存在");
        }
        checkUnique(semester, id);
        semester.setId(id);
        if (semester.getIsCurrent() != null && semester.getIsCurrent() == 1) {
            clearCurrent();
        }
        semesterMapper.updateById(semester);
    }

    public void delete(Long id) {
        Long cnt = offeringMapper.selectCount(new LambdaQueryWrapper<CourseOffering>()
                .eq(CourseOffering::getSemesterId, id));
        if (cnt > 0) {
            throw new BusinessException("该学期已存在开课记录，无法删除");
        }
        semesterMapper.deleteById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void setCurrent(Long id) {
        if (semesterMapper.selectById(id) == null) {
            throw new BusinessException("学期不存在");
        }
        clearCurrent();
        Semester update = new Semester();
        update.setId(id);
        update.setIsCurrent(1);
        semesterMapper.updateById(update);
    }

    private void clearCurrent() {
        semesterMapper.update(null, new LambdaUpdateWrapper<Semester>()
                .set(Semester::getIsCurrent, 0).eq(Semester::getIsCurrent, 1));
    }

    private void checkUnique(Semester semester, Long excludeId) {
        LambdaQueryWrapper<Semester> w = new LambdaQueryWrapper<Semester>()
                .eq(Semester::getSemesterCode, semester.getSemesterCode());
        if (excludeId != null) {
            w.ne(Semester::getId, excludeId);
        }
        if (semesterMapper.selectCount(w) > 0) {
            throw new BusinessException("学期编码已存在");
        }
    }
}