package com.jxust.grade.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jxust.grade.aspect.LogOperation;
import com.jxust.grade.common.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.CourseOffering;
import com.jxust.grade.service.OfferingService;
import com.jxust.grade.vo.GradeSheetVO;
import com.jxust.grade.service.GradeService;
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
 * 开课（教学班）管理接口
 */
@RestController
@RequestMapping("/api/offerings")
@RequiredArgsConstructor
public class OfferingController {

    private final OfferingService offeringService;
    private final GradeService gradeService;

    /** 管理员分页查询教学班 */
    @GetMapping
    @RequireRole("ADMIN")
    public Result<IPage<CourseOffering>> page(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              @RequestParam(required = false) Long semesterId,
                                              @RequestParam(required = false) Long teacherId,
                                              @RequestParam(required = false) Long deptId,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) String gradeStatus) {
        return Result.ok(offeringService.page(page, size, semesterId, teacherId, deptId, keyword, gradeStatus));
    }

    /** 教师分页查询自己的教学班 */
    @GetMapping("/my")
    @RequireRole("TEACHER")
    public Result<IPage<CourseOffering>> my(@RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size,
                                            @RequestParam(required = false) Long semesterId,
                                            @RequestParam(required = false) String gradeStatus) {
        return Result.ok(offeringService.myPage(page, size, semesterId, gradeStatus));
    }

    @GetMapping("/{id}")
    @RequireRole({"ADMIN", "TEACHER"})
    public Result<CourseOffering> detail(@PathVariable Long id) {
        return Result.ok(offeringService.detail(id));
    }

    /** 教学班成绩录入单（管理员或授课教师） */
    @GetMapping("/{id}/students")
    @RequireRole({"ADMIN", "TEACHER"})
    public Result<GradeSheetVO> students(@PathVariable Long id) {
        return Result.ok(gradeService.getSheet(id));
    }

    @PostMapping
    @RequireRole("ADMIN")
    @LogOperation(module = "教学班管理", action = "新增开课")
    public Result<Void> create(@RequestBody CourseOffering offering) {
        offeringService.create(offering);
        return Result.ok("教学班创建成功", null);
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    @LogOperation(module = "教学班管理", action = "修改开课")
    public Result<Void> update(@PathVariable Long id, @RequestBody CourseOffering offering) {
        offeringService.update(id, offering);
        return Result.ok("教学班修改成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    @LogOperation(module = "教学班管理", action = "删除开课")
    public Result<Void> delete(@PathVariable Long id) {
        offeringService.delete(id);
        return Result.ok("教学班删除成功", null);
    }
}