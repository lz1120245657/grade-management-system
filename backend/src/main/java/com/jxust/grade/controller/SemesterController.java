package com.jxust.grade.controller;

import com.jxust.grade.aspect.LogOperation;
import com.jxust.grade.common.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Semester;
import com.jxust.grade.service.SemesterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 学期管理接口
 */
@RestController
@RequestMapping("/api/semesters")
@RequiredArgsConstructor
public class SemesterController {

    private final SemesterService semesterService;

    /** 所有登录用户均可查询学期列表（用于下拉筛选） */
    @GetMapping
    public Result<List<Semester>> list() {
        return Result.ok(semesterService.list());
    }

    @PostMapping
    @RequireRole("ADMIN")
    @LogOperation(module = "学期管理", action = "新增学期")
    public Result<Void> create(@Valid @RequestBody Semester semester) {
        semesterService.create(semester);
        return Result.ok("学期新增成功", null);
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    @LogOperation(module = "学期管理", action = "修改学期")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody Semester semester) {
        semesterService.update(id, semester);
        return Result.ok("学期修改成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    @LogOperation(module = "学期管理", action = "删除学期")
    public Result<Void> delete(@PathVariable Long id) {
        semesterService.delete(id);
        return Result.ok("学期删除成功", null);
    }

    @PutMapping("/{id}/current")
    @RequireRole("ADMIN")
    @LogOperation(module = "学期管理", action = "设为当前学期")
    public Result<Void> setCurrent(@PathVariable Long id) {
        semesterService.setCurrent(id);
        return Result.ok("已设为当前学期", null);
    }
}