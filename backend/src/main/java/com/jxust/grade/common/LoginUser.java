package com.jxust.grade.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录用户信息：从 JWT 中解析后放入 ThreadLocal
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {
    /** sys_user.id */
    private Long userId;
    /** 登录账号 */
    private String username;
    /** 真实姓名 */
    private String realName;
    /** 角色：ADMIN / TEACHER / STUDENT */
    private String role;
    /** 角色对应的业务ID：教师为 teacher.id，学生为 student.id，管理员为 null */
    private Long refId;
}