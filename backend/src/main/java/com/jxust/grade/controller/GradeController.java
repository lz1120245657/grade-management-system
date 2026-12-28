package com.jxust.grade.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jxust.grade.aspect.LogOperation;
import com.jxust.grade.common.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.dto.GradeSaveRequest;
import com.jxust.grade.dto.ReviewRequest;
import com.jxust.grade.service.GradeService;
import com.jxust.grade.vo.GradeRecordVO;
import com.jxust.grade.vo.StudentGradeVO;
import com.jxust.grade.vo.TranscriptVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 成绩管理接口：教师录入/提交、管理员审核/查询、学生查询成绩与成绩单
 */
@RestController
@RequestMapping("/api/grades")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService gradeService;

    /** 教师保存单个学生成绩 */
    @PostMapping("/save")
    @RequireRole("TEACHER")
    public Result<Void> save(@Valid @RequestBody GradeSaveRequest req) {
        gradeService.save(req);
        return Result.ok("成绩保存成功", null);
    }

    /** 教师批量保存成绩 */
    @PostMapping("/batch-save")
    @RequireRole("TEACHER")
    public Result<Void> batchSave(@RequestBody List<GradeSaveRequest> list) {
        gradeService.batchSave(list);
        return Result.ok("成绩批量保存成功", null);
    }

    /** 教师提交成绩审核 */
    @PostMapping("/submit/{offeringId}")
    @RequireRole("TEACHER")
    @LogOperation(module = "成绩管理", action = "提交审核")
    public Result<Void> submit(@PathVariable Long offeringId) {
        gradeService.submit(offeringId);
        return Result.ok("成绩已提交审核，请等待教务管理员审核", null);
    }

    /** 管理员审核成绩 */
    @PostMapping("/review")
    @RequireRole("ADMIN")
    @LogOperation(module = "成绩审核", action = "审核成绩")
    public Result<Void> review(@Valid @RequestBody ReviewRequest req) {
        gradeService.review(req);
        return Result.ok(Boolean.TRUE.equals(req.getApproved()) ? "审核通过，成绩已发布" : "成绩已驳回给任课教师", null);
    }

    /** 管理员撤回已发布成绩 */
    @PostMapping("/withdraw/{offeringId}")
    @RequireRole("ADMIN")
    @LogOperation(module = "成绩审核", action = "撤回发布")
    public Result<Void> withdraw(@PathVariable Long offeringId, @RequestParam(required = false) String reason) {
        gradeService.withdraw(offeringId, reason);
        return Result.ok("已撤回发布，成绩退回为草稿状态", null);
    }

    /** 管理员综合成绩查询 */
    @GetMapping("/query")
    @RequireRole("ADMIN")
    public Result<IPage<GradeRecordVO>> query(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              @RequestParam(required = false) Long semesterId,
                                              @RequestParam(required = false) Long deptId,
                                              @RequestParam(required = false) Long courseId,
                                              @RequestParam(required = false) Long teacherId,
                                              @RequestParam(required = false) Long classId,
                                              @RequestParam(required = false) String status,
                                              @RequestParam(required = false) String keyword) {
        return Result.ok(gradeService.query(page, size, semesterId, deptId, courseId, teacherId, classId, status, keyword));
    }

    /** 学生查询本人已发布成绩 */
    @GetMapping("/my")
    @RequireRole("STUDENT")
    public Result<List<StudentGradeVO>> my(@RequestParam(required = false) Long semesterId) {
        return Result.ok(gradeService.myGrades(semesterId));
    }

    /** 学生成绩单 */
    @GetMapping("/transcript")
    @RequireRole("STUDENT")
    public Result<TranscriptVO> transcript(@RequestParam(required = false) Long semesterId) {
        return Result.ok(gradeService.transcript(semesterId));
    }
}