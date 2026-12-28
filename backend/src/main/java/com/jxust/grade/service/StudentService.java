package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.ClassInfo;
import com.jxust.grade.entity.Enrollment;
import com.jxust.grade.entity.Grade;
import com.jxust.grade.entity.Student;
import com.jxust.grade.entity.SysUser;
import com.jxust.grade.mapper.ClassInfoMapper;
import com.jxust.grade.mapper.EnrollmentMapper;
import com.jxust.grade.mapper.GradeMapper;
import com.jxust.grade.mapper.StudentMapper;
import com.jxust.grade.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 学生管理服务
 */
@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentMapper studentMapper;
    private final SysUserMapper userMapper;
    private final ClassInfoMapper classInfoMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final GradeMapper gradeMapper;
    private final PasswordEncoder passwordEncoder;

    public IPage<Student> page(int page, int size, String keyword, Long classId, Long majorId, Long deptId, String status) {
        return studentMapper.selectStudentPage(new Page<>(page, size), keyword, classId, majorId, deptId, status);
    }

    @Transactional(rollbackFor = Exception.class)
    public void create(Student student) {
        ClassInfo clazz = classInfoMapper.selectById(student.getClassId());
        if (clazz == null) {
            throw new BusinessException("所属班级不存在");
        }
        Long userCount = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, student.getStudentNo()));
        Long stuCount = studentMapper.selectCount(new LambdaQueryWrapper<Student>()
                .eq(Student::getStudentNo, student.getStudentNo()));
        if (userCount > 0 || stuCount > 0) {
            throw new BusinessException("该学号已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(student.getStudentNo());
        user.setPassword(passwordEncoder.encode(UserService.DEFAULT_PASSWORD));
        user.setRealName(student.getName());
        user.setRole("STUDENT");
        user.setPhone(student.getPhone());
        user.setEmail(StringUtils.hasText(student.getEmail()) ? student.getEmail() : student.getStudentNo() + "@stu.jxust.edu.cn");
        user.setStatus(1);
        userMapper.insert(user);

        student.setId(null);
        student.setUserId(user.getId());
        student.setEnrollmentYear(clazz.getGrade());
        if (!StringUtils.hasText(student.getGender())) {
            student.setGender("男");
        }
        if (!StringUtils.hasText(student.getStatus())) {
            student.setStatus("在读");
        }
        student.setEmail(user.getEmail());
        studentMapper.insert(student);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, Student student) {
        Student old = studentMapper.selectById(id);
        if (old == null) {
            throw new BusinessException("学生不存在");
        }
        if (classInfoMapper.selectById(student.getClassId()) == null) {
            throw new BusinessException("所属班级不存在");
        }
        old.setName(student.getName());
        old.setGender(student.getGender());
        old.setClassId(student.getClassId());
        old.setPhone(student.getPhone());
        old.setEmail(student.getEmail());
        old.setStatus(student.getStatus());
        studentMapper.updateById(old);

        SysUser user = new SysUser();
        user.setId(old.getUserId());
        user.setRealName(student.getName());
        user.setPhone(student.getPhone());
        user.setEmail(student.getEmail());
        userMapper.updateById(user);
    }

    public void delete(Long id) {
        Student old = studentMapper.selectById(id);
        if (old == null) {
            throw new BusinessException("学生不存在");
        }
        Long gradeCount = gradeMapper.selectCount(new LambdaQueryWrapper<Grade>().eq(Grade::getStudentId, id));
        Long enrollCount = enrollmentMapper.selectCount(new LambdaQueryWrapper<Enrollment>().eq(Enrollment::getStudentId, id));
        if (gradeCount > 0 || enrollCount > 0) {
            throw new BusinessException("该学生存在选课或成绩记录，无法删除，可将其学籍状态改为休学或毕业");
        }
        studentMapper.deleteById(id);
        userMapper.deleteById(old.getUserId());
    }

    public void resetPassword(Long id) {
        Student old = studentMapper.selectById(id);
        if (old == null) {
            throw new BusinessException("学生不存在");
        }
        SysUser user = new SysUser();
        user.setId(old.getUserId());
        user.setPassword(passwordEncoder.encode(UserService.DEFAULT_PASSWORD));
        userMapper.updateById(user);
    }
}