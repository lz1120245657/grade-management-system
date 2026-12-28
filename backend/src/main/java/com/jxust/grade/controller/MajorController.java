package com.jxust.grade.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jxust.grade.aspect.LogOperation;
import com.jxust.grade.common.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Major;
import com.jxust.grade.service.MajorService;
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
 * 专业管理接口
 */
@RestController
@RequestMapping("/api/majors")
@RequiredArgsConstructor
@RequireRole("ADMIN")
public class MajorController {

    private final MajorService majorService;

    @GetMapping
    public Result<IPage<Major>> page(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) Long deptId) {
        return Result.ok(majorService.page(page, size, keyword, deptId));
    }

    @GetMapping("/options")
    public Result<List<Major>> options(@RequestParam(required = false) Long deptId) {
        return Result.ok(majorService.options(deptId));
    }

    @PostMapping
    @LogOperation(module = "专业管理", action = "新增专业")
    public Result<Void> create(@Valid @RequestBody Major major) {
        majorService.create(major);
        return Result.ok("专业新增成功", null);
    }

    @PutMapping("/{id}")
    @LogOperation(module = "专业管理", action = "修改专业")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody Major major) {
        majorService.update(id, major);
        return Result.ok("专业修改成功", null);
    }

    @DeleteMapping("/{id}")
    @LogOperation(module = "专业管理", action = "删除专业")
    public Result<Void> delete(@PathVariable Long id) {
        majorService.delete(id);
        return Result.ok("专业删除成功", null);
    }
}