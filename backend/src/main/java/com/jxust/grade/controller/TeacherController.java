package com.jxust.grade.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jxust.grade.aspect.LogOperation;
import com.jxust.grade.common.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.service.TeacherService;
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

import java.util.List;

/**
 * 教师管理接口
 */
@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
@RequireRole("ADMIN")
public class TeacherController {

    private final TeacherService teacherService;

    @GetMapping
    public Result<IPage<Teacher>> page(@RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Long deptId) {
        return Result.ok(teacherService.page(page, size, keyword, deptId));
    }

    @GetMapping("/options")
    public Result<List<Teacher>> options() {
        return Result.ok(teacherService.options());
    }

    @PostMapping
    @LogOperation(module = "教师管理", action = "新增教师")
    public Result<Void> create(@Valid @RequestBody Teacher teacher) {
        teacherService.create(teacher);
        return Result.ok("教师新增成功，初始密码为 123456", null);
    }

    @PutMapping("/{id}")
    @LogOperation(module = "教师管理", action = "修改教师")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody Teacher teacher) {
        teacherService.update(id, teacher);
        return Result.ok("教师信息修改成功", null);
    }

    @DeleteMapping("/{id}")
    @LogOperation(module = "教师管理", action = "删除教师")
    public Result<Void> delete(@PathVariable Long id) {
        teacherService.delete(id);
        return Result.ok("教师删除成功", null);
    }

    @PostMapping("/{id}/reset-password")
    @LogOperation(module = "教师管理", action = "重置密码")
    public Result<Void> resetPassword(@PathVariable Long id) {
        teacherService.resetPassword(id);
        return Result.ok("密码已重置为 123456", null);
    }
}