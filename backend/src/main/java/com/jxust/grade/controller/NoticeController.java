package com.jxust.grade.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jxust.grade.aspect.LogOperation;
import com.jxust.grade.common.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.common.UserContext;
import com.jxust.grade.entity.SysNotice;
import com.jxust.grade.service.NoticeService;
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
 * 系统公告接口
 */
@RestController
@RequestMapping("/api/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    /** 分页查询当前角色可见的公告 */
    @GetMapping
    public Result<IPage<SysNotice>> page(@RequestParam(defaultValue = "1") int page,
                                         @RequestParam(defaultValue = "5") int size) {
        return Result.ok(noticeService.page(page, size, UserContext.role()));
    }

    @PostMapping
    @RequireRole("ADMIN")
    @LogOperation(module = "公告管理", action = "发布公告")
    public Result<Void> create(@Valid @RequestBody SysNotice notice) {
        noticeService.create(notice);
        return Result.ok("公告发布成功", null);
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    @LogOperation(module = "公告管理", action = "修改公告")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody SysNotice notice) {
        noticeService.update(id, notice);
        return Result.ok("公告修改成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    @LogOperation(module = "公告管理", action = "删除公告")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.delete(id);
        return Result.ok("公告删除成功", null);
    }
}