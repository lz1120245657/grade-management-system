package com.jxust.grade.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jxust.grade.aspect.LogOperation;
import com.jxust.grade.common.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Course;
import com.jxust.grade.service.CourseService;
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
 * 课程管理接口
 */
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@RequireRole("ADMIN")
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    public Result<IPage<Course>> page(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Long deptId,
                                      @RequestParam(required = false) String courseType) {
        return Result.ok(courseService.page(page, size, keyword, deptId, courseType));
    }

    @GetMapping("/options")
    public Result<List<Course>> options() {
        return Result.ok(courseService.options());
    }

    @PostMapping
    @LogOperation(module = "课程管理", action = "新增课程")
    public Result<Void> create(@Valid @RequestBody Course course) {
        courseService.create(course);
        return Result.ok("课程新增成功", null);
    }

    @PutMapping("/{id}")
    @LogOperation(module = "课程管理", action = "修改课程")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody Course course) {
        courseService.update(id, course);
        return Result.ok("课程修改成功", null);
    }

    @DeleteMapping("/{id}")
    @LogOperation(module = "课程管理", action = "删除课程")
    public Result<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return Result.ok("课程删除成功", null);
    }
}