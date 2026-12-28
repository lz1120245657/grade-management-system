package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.CourseOffering;
import com.jxust.grade.entity.SysUser;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.mapper.CourseOfferingMapper;
import com.jxust.grade.mapper.DepartmentMapper;
import com.jxust.grade.mapper.SysUserMapper;
import com.jxust.grade.mapper.TeacherMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 教师管理服务
 */
@Service
@RequiredArgsConstructor
public class TeacherService {

    private final TeacherMapper teacherMapper;
    private final SysUserMapper userMapper;
    private final DepartmentMapper departmentMapper;
    private final CourseOfferingMapper offeringMapper;
    private final PasswordEncoder passwordEncoder;

    public IPage<Teacher> page(int page, int size, String keyword, Long deptId) {
        return teacherMapper.selectTeacherPage(new Page<>(page, size), keyword, deptId);
    }

    public List<Teacher> options() {
        return teacherMapper.selectOptions();
    }

    @Transactional(rollbackFor = Exception.class)
    public void create(Teacher teacher) {
        if (departmentMapper.selectById(teacher.getDeptId()) == null) {
            throw new BusinessException("所属学院不存在");
        }
        Long userCount = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, teacher.getTeacherNo()));
        Long tCount = teacherMapper.selectCount(new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getTeacherNo, teacher.getTeacherNo()));
        if (userCount > 0 || tCount > 0) {
            throw new BusinessException("该工号已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(teacher.getTeacherNo());
        user.setPassword(passwordEncoder.encode(UserService.DEFAULT_PASSWORD));
        user.setRealName(teacher.getName());
        user.setRole("TEACHER");
        user.setPhone(teacher.getPhone());
        user.setEmail(StringUtils.hasText(teacher.getEmail()) ? teacher.getEmail() : teacher.getTeacherNo() + "@jxust.edu.cn");
        user.setStatus(1);
        userMapper.insert(user);

        teacher.setId(null);
        teacher.setUserId(user.getId());
        if (!StringUtils.hasText(teacher.getGender())) {
            teacher.setGender("男");
        }
        if (!StringUtils.hasText(teacher.getTitle())) {
            teacher.setTitle("讲师");
        }
        teacher.setEmail(user.getEmail());
        teacherMapper.insert(teacher);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, Teacher teacher) {
        Teacher old = teacherMapper.selectById(id);
        if (old == null) {
            throw new BusinessException("教师不存在");
        }
        if (departmentMapper.selectById(teacher.getDeptId()) == null) {
            throw new BusinessException("所属学院不存在");
        }
        old.setName(teacher.getName());
        old.setGender(teacher.getGender());
        old.setDeptId(teacher.getDeptId());
        old.setTitle(teacher.getTitle());
        old.setPhone(teacher.getPhone());
        old.setEmail(teacher.getEmail());
        teacherMapper.updateById(old);

        SysUser user = new SysUser();
        user.setId(old.getUserId());
        user.setRealName(teacher.getName());
        user.setPhone(teacher.getPhone());
        user.setEmail(teacher.getEmail());
        userMapper.updateById(user);
    }

    public void delete(Long id) {
        if (teacherMapper.selectById(id) == null) {
            throw new BusinessException("教师不存在");
        }
        Long offeringCount = offeringMapper.selectCount(new LambdaQueryWrapper<CourseOffering>()
                .eq(CourseOffering::getTeacherId, id));
        if (offeringCount > 0) {
            throw new BusinessException("该教师存在授课记录，无法删除");
        }
        Teacher old = teacherMapper.selectById(id);
        teacherMapper.deleteById(id);
        userMapper.deleteById(old.getUserId());
    }

    public void resetPassword(Long id) {
        Teacher old = teacherMapper.selectById(id);
        if (old == null) {
            throw new BusinessException("教师不存在");
        }
        SysUser user = new SysUser();
        user.setId(old.getUserId());
        user.setPassword(passwordEncoder.encode(UserService.DEFAULT_PASSWORD));
        userMapper.updateById(user);
    }
}