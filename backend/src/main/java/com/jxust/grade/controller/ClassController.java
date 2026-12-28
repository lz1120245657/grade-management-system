package com.jxust.grade.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jxust.grade.aspect.LogOperation;
import com.jxust.grade.common.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.ClassInfo;
import com.jxust.grade.service.ClassService;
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
 * 班级管理接口
 */
@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
@RequireRole("ADMIN")
public class ClassController {

    private final ClassService classService;

    @GetMapping
    public Result<IPage<ClassInfo>> page(@RequestParam(defaultValue = "1") int page,
                                         @RequestParam(defaultValue = "10") int size,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) Long majorId,
                                         @RequestParam(required = false) Long deptId,
                                         @RequestParam(required = false) Integer grade) {
        return Result.ok(classService.page(page, size, keyword, majorId, deptId, grade));
    }

    @GetMapping("/options")
    public Result<List<ClassInfo>> options(@RequestParam(required = false) Long majorId,
                                           @RequestParam(required = false) Integer grade) {
        return Result.ok(classService.options(majorId, grade));
    }

    @PostMapping
    @LogOperation(module = "班级管理", action = "新增班级")
    public Result<Void> create(@Valid @RequestBody ClassInfo classInfo) {
        classService.create(classInfo);
        return Result.ok("班级新增成功", null);
    }

    @PutMapping("/{id}")
    @LogOperation(module = "班级管理", action = "修改班级")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ClassInfo classInfo) {
        classService.update(id, classInfo);
        return Result.ok("班级修改成功", null);
    }

    @DeleteMapping("/{id}")
    @LogOperation(module = "班级管理", action = "删除班级")
    public Result<Void> delete(@PathVariable Long id) {
        classService.delete(id);
        return Result.ok("班级删除成功", null);
    }
}