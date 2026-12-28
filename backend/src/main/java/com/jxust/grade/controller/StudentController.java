package com.jxust.grade.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jxust.grade.aspect.LogOperation;
import com.jxust.grade.common.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Student;
import com.jxust.grade.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 学生管理接口
 */
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@RequireRole("ADMIN")
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    public Result<IPage<Student>> page(@RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Long classId,
                                       @RequestParam(required = false) Long majorId,
                                       @RequestParam(required = false) Long deptId,
                                       @RequestParam(required = false) String status) {
        return Result.ok(studentService.page(page, size, keyword, classId, majorId, deptId, status));
    }

    @PostMapping
    @LogOperation(module = "学生管理", action = "新增学生")
    public Result<Void> create(@Valid @RequestBody Student student) {
        studentService.create(student);
        return Result.ok("学生新增成功，初始密码为 123456", null);
    }

    @PutMapping("/{id}")
    @LogOperation(module = "学生管理", action = "修改学生")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody Student student) {
        studentService.update(id, student);
        return Result.ok("学生信息修改成功", null);
    }

    @DeleteMapping("/{id}")
    @LogOperation(module = "学生管理", action = "删除学生")
    public Result<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return Result.ok("学生删除成功", null);
    }

    @PostMapping("/{id}/reset-password")
    @LogOperation(module = "学生管理", action = "重置密码")
    public Result<Void> resetPassword(@PathVariable Long id) {
        studentService.resetPassword(id);
        return Result.ok("密码已重置为 123456", null);
    }
}