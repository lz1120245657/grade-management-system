package com.jxust.grade.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 登录成功返回信息
 */
@Data
public class LoginVO {
    private String token;
    private Long userId;
    private String username;
    private String realName;
    private String role;
    private Long refId;
    private String phone;
    private String email;
    private LocalDateTime lastLoginTime;

    /** 学生扩展信息 */
    private String studentNo;
    private String className;
    private String majorName;
    private String deptName;
    /** 教师扩展信息 */
    private String teacherNo;
    private String title;
}