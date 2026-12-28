package com.jxust.grade.controller;

import com.jxust.grade.common.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.service.StatsService;
import com.jxust.grade.vo.AdminDashboardVO;
import com.jxust.grade.vo.OfferingStatsVO;
import com.jxust.grade.vo.StudentOverviewVO;
import com.jxust.grade.vo.TeacherDashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 统计分析接口
 */
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    /** 管理员数据看板 */
    @GetMapping("/admin/dashboard")
    @RequireRole("ADMIN")
    public Result<AdminDashboardVO> adminDashboard(@RequestParam(required = false) Long semesterId) {
        return Result.ok(statsService.adminDashboard(semesterId));
    }

    /** 教师工作台看板 */
    @GetMapping("/teacher/dashboard")
    @RequireRole("TEACHER")
    public Result<TeacherDashboardVO> teacherDashboard(@RequestParam(required = false) Long semesterId) {
        return Result.ok(statsService.teacherDashboard(semesterId));
    }

    /** 单个教学班成绩统计 */
    @GetMapping("/offering/{offeringId}")
    @RequireRole({"ADMIN", "TEACHER"})
    public Result<OfferingStatsVO> offeringStats(@PathVariable Long offeringId) {
        return Result.ok(statsService.offeringStats(offeringId));
    }

    /** 学生成绩概览 */
    @GetMapping("/student/overview")
    @RequireRole("STUDENT")
    public Result<StudentOverviewVO> studentOverview() {
        return Result.ok(statsService.studentOverview());
    }
}