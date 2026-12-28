package com.jxust.grade.controller;

import com.jxust.grade.aspect.LogOperation;
import com.jxust.grade.common.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Department;
import com.jxust.grade.service.DepartmentService;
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
 * 学院管理接口
 */
@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
@RequireRole("ADMIN")
public class DepartmentController {

    private final DepartmentService departmentService;

    @GetMapping
    public Result<List<Department>> list(@RequestParam(required = false) String keyword) {
        return Result.ok(departmentService.list(keyword));
    }

    @PostMapping
    @LogOperation(module = "学院管理", action = "新增学院")
    public Result<Void> create(@RequestBody Department department) {
        departmentService.create(department);
        return Result.ok("学院新增成功", null);
    }

    @PutMapping("/{id}")
    @LogOperation(module = "学院管理", action = "修改学院")
    public Result<Void> update(@PathVariable Long id, @RequestBody Department department) {
        departmentService.update(id, department);
        return Result.ok("学院修改成功", null);
    }

    @DeleteMapping("/{id}")
    @LogOperation(module = "学院管理", action = "删除学院")
    public Result<Void> delete(@PathVariable Long id) {
        departmentService.delete(id);
        return Result.ok("学院删除成功", null);
    }
}