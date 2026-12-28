package com.jxust.grade.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jxust.grade.common.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.OperationLog;
import com.jxust.grade.service.LogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志接口（仅管理员）
 */
@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
@RequireRole("ADMIN")
public class LogController {

    private final LogService logService;

    @GetMapping
    public Result<IPage<OperationLog>> page(@RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String module) {
        return Result.ok(logService.page(page, size, keyword, module));
    }
}