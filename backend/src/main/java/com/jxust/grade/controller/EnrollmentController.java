package com.jxust.grade.controller;

import com.jxust.grade.aspect.LogOperation;
import com.jxust.grade.common.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.dto.EnrollmentRequest;
import com.jxust.grade.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 选课名单管理接口（仅管理员）
 */
@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
@RequireRole("ADMIN")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    /** 单个添加学生 */
    @PostMapping
    @LogOperation(module = "教学班管理", action = "添加选课学生")
    public Result<Void> add(@Valid @RequestBody EnrollmentRequest req) {
        enrollmentService.add(req);
        return Result.ok("学生添加成功", null);
    }

    /** 按班级批量导入学生 */
    @PostMapping("/batch-class")
    @LogOperation(module = "教学班管理", action = "按班级导入名单")
    public Result<Integer> batchAddByClass(@Valid @RequestBody EnrollmentRequest req) {
        int added = enrollmentService.batchAddByClass(req.getOfferingId(), req.getClassId());
        return Result.ok("成功导入 " + added + " 名学生", added);
    }

    /** 从教学班移除学生 */
    @DeleteMapping("/{id}")
    @LogOperation(module = "教学班管理", action = "移除选课学生")
    public Result<Void> remove(@PathVariable Long id) {
        enrollmentService.remove(id);
        return Result.ok("学生已移出教学班", null);
    }
}