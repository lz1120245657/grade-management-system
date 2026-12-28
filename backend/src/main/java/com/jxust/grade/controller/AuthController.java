package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.dto.LoginRequest;
import com.jxust.grade.dto.PasswordRequest;
import com.jxust.grade.dto.ProfileRequest;
import com.jxust.grade.dto.RegisterRequest;
import com.jxust.grade.entity.ClassInfo;
import com.jxust.grade.service.AuthService;
import com.jxust.grade.service.ClassService;
import com.jxust.grade.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 认证与个人中心接口
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final ClassService classService;

    /** 登录 */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest req) {
        return Result.ok("登录成功", authService.login(req));
    }

    /** 学生自主注册 */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest req) {
        authService.register(req);
        return Result.ok("注册成功，请使用学号和密码登录", null);
    }

    /** 获取当前登录用户信息 */
    @GetMapping("/me")
    public Result<LoginVO> me() {
        return Result.ok(authService.currentUser());
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordRequest req) {
        authService.changePassword(req);
        return Result.ok("密码修改成功，请重新登录", null);
    }

    /** 修改个人资料 */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody ProfileRequest req) {
        authService.updateProfile(req);
        return Result.ok("个人资料保存成功", null);
    }

    /** 注册页获取班级下拉选项（无需登录） */
    @GetMapping("/classes")
    public Result<List<ClassInfo>> classes() {
        return Result.ok(classService.options(null, null));
    }
}