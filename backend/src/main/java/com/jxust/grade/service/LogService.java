package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.entity.OperationLog;
import com.jxust.grade.mapper.OperationLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 操作日志查询服务
 */
@Service
@RequiredArgsConstructor
public class LogService {

    private final OperationLogMapper logMapper;

    public IPage<OperationLog> page(int page, int size, String keyword, String module) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(OperationLog::getRealName, keyword)
                    .or().like(OperationLog::getUsername, keyword)
                    .or().like(OperationLog::getDetail, keyword));
        }
        wrapper.eq(StringUtils.hasText(module), OperationLog::getModule, module);
        wrapper.orderByDesc(OperationLog::getCreateTime).orderByDesc(OperationLog::getId);
        return logMapper.selectPage(new Page<>(page, size), wrapper);
    }
}