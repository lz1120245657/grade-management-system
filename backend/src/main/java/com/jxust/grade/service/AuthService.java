package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.JwtUtil;
import com.jxust.grade.common.LoginUser;
import com.jxust.grade.common.UserContext;
import com.jxust.grade.dto.LoginRequest;
import com.jxust.grade.dto.PasswordRequest;
import com.jxust.grade.dto.ProfileRequest;
import com.jxust.grade.dto.RegisterRequest;
import com.jxust.grade.entity.ClassInfo;
import com.jxust.grade.entity.Department;
import com.jxust.grade.entity.Major;
import com.jxust.grade.entity.Student;
import com.jxust.grade.entity.SysUser;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.mapper.ClassInfoMapper;
import com.jxust.grade.mapper.DepartmentMapper;
import com.jxust.grade.mapper.MajorMapper;
import com.jxust.grade.mapper.StudentMapper;
import com.jxust.grade.mapper.SysUserMapper;
import com.jxust.grade.mapper.TeacherMapper;
import com.jxust.grade.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 认证服务：登录、注册、当前用户信息、修改密码、修改资料
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final ClassInfoMapper classInfoMapper;
    private final MajorMapper majorMapper;
    private final DepartmentMapper departmentMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * 登录：校验账号状态与密码，生成 JWT 令牌
     */
    public LoginVO login(LoginRequest req) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getUsername()));
        if (user == null) {
            throw new BusinessException("账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用，请联系教务处");
        }
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        LocalDateTime now = LocalDateTime.now();
        user.setLastLoginTime(now);
        userMapper.updateById(user);

        LoginVO vo = buildLoginVO(user);
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRealName(), user.getRole(), vo.getRefId());
        vo.setToken(jwtUtil.generate(loginUser));
        return vo;
    }

    /**
     * 学生自主注册：创建登录账号与学生档案
     */
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest req) {
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getStudentNo()));
        if (exists > 0) {
            throw new BusinessException("该学号已注册账号，请直接登录");
        }
        Long stuExists = studentMapper.selectCount(new LambdaQueryWrapper<Student>()
                .eq(Student::getStudentNo, req.getStudentNo()));
        if (stuExists > 0) {
            throw new BusinessException("该学号已存在于学生名册中，请联系教务处处理");
        }
        ClassInfo clazz = classInfoMapper.selectById(req.getClassId());
        if (clazz == null) {
            throw new BusinessException("所选班级不存在");
        }
        SysUser user = new SysUser();
        user.setUsername(req.getStudentNo());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRealName(req.getName());
        user.setRole("STUDENT");
        user.setPhone(StringUtils.hasText(req.getPhone()) ? req.getPhone() : null);
        user.setEmail(req.getStudentNo() + "@stu.jxust.edu.cn");
        user.setStatus(1);
        userMapper.insert(user);

        Student stu = new Student();
        stu.setUserId(user.getId());
        stu.setStudentNo(req.getStudentNo());
        stu.setName(req.getName());
        stu.setGender("男");
        stu.setClassId(req.getClassId());
        stu.setEnrollmentYear(clazz.getGrade());
        stu.setPhone(user.getPhone());
        stu.setEmail(user.getEmail());
        stu.setStatus("在读");
        studentMapper.insert(stu);
    }

    /**
     * 获取当前登录用户的最新信息
     */
    public LoginVO currentUser() {
        SysUser user = userMapper.selectById(UserContext.userId());
        if (user == null) {
            throw new BusinessException(401, "用户不存在或已被删除");
        }
        return buildLoginVO(user);
    }

    /**
     * 修改登录密码
     */
    public void changePassword(PasswordRequest req) {
        SysUser user = userMapper.selectById(UserContext.userId());
        if (!passwordEncoder.matches(req.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (req.getOldPassword().equals(req.getNewPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        SysUser update = new SysUser();
        update.setId(user.getId());
        update.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userMapper.updateById(update);
    }

    /**
     * 修改个人联系方式
     */
    public void updateProfile(ProfileRequest req) {
        Long userId = UserContext.userId();
        SysUser user = userMapper.selectById(userId);
        SysUser update = new SysUser();
        update.setId(userId);
        update.setPhone(req.getPhone());
        update.setEmail(req.getEmail());
        userMapper.updateById(update);

        if ("STUDENT".equals(user.getRole())) {
            Student stu = studentMapper.selectOne(new LambdaQueryWrapper<Student>().eq(Student::getUserId, userId));
            if (stu != null) {
                stu.setPhone(req.getPhone());
                stu.setEmail(req.getEmail());
                studentMapper.updateById(stu);
            }
        } else if ("TEACHER".equals(user.getRole())) {
            Teacher teacher = teacherMapper.selectOne(new LambdaQueryWrapper<Teacher>().eq(Teacher::getUserId, userId));
            if (teacher != null) {
                teacher.setPhone(req.getPhone());
                teacher.setEmail(req.getEmail());
                teacherMapper.updateById(teacher);
            }
        }
    }

    private LoginVO buildLoginVO(SysUser user) {
        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setLastLoginTime(user.getLastLoginTime());
        if ("STUDENT".equals(user.getRole())) {
            Student stu = studentMapper.selectOne(new LambdaQueryWrapper<Student>().eq(Student::getUserId, user.getId()));
            if (stu != null) {
                vo.setRefId(stu.getId());
                vo.setStudentNo(stu.getStudentNo());
                ClassInfo clazz = classInfoMapper.selectById(stu.getClassId());
                if (clazz != null) {
                    vo.setClassName(clazz.getClassName());
                    Major major = majorMapper.selectById(clazz.getMajorId());
                    if (major != null) {
                        vo.setMajorName(major.getMajorName());
                        Department dept = departmentMapper.selectById(major.getDeptId());
                        if (dept != null) {
                            vo.setDeptName(dept.getDeptName());
                        }
                    }
                }
            }
        } else if ("TEACHER".equals(user.getRole())) {
            Teacher teacher = teacherMapper.selectOne(new LambdaQueryWrapper<Teacher>().eq(Teacher::getUserId, user.getId()));
            if (teacher != null) {
                vo.setRefId(teacher.getId());
                vo.setTeacherNo(teacher.getTeacherNo());
                vo.setTitle(teacher.getTitle());
                Department dept = departmentMapper.selectById(teacher.getDeptId());
                if (dept != null) {
                    vo.setDeptName(dept.getDeptName());
                }
            }
        }
        return vo;
    }
}