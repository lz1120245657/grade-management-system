package com.jxust.grade.aspect;

import com.jxust.grade.common.LoginUser;
import com.jxust.grade.common.UserContext;
import com.jxust.grade.entity.OperationLog;
import com.jxust.grade.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 操作日志切面：在标注了 @LogOperation 的方法成功执行后，自动写入 operation_log 表
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogMapper operationLogMapper;

    @AfterReturning(pointcut = "@annotation(logOperation)")
    public void afterReturning(JoinPoint joinPoint, LogOperation logOperation) {
        try {
            LoginUser user = UserContext.get();
            if (user == null) {
                return;
            }
            OperationLog logRecord = new OperationLog();
            logRecord.setUserId(user.getUserId());
            logRecord.setUsername(user.getUsername());
            logRecord.setRealName(user.getRealName());
            logRecord.setRole(user.getRole());
            logRecord.setModule(logOperation.module());
            logRecord.setAction(logOperation.action());

            String args = Arrays.stream(joinPoint.getArgs())
                    .filter(a -> !(a instanceof HttpServletRequest))
                    .map(a -> a == null ? "null" : a.toString())
                    .reduce((a, b) -> a + ", " + b).orElse("");
            if (args.length() > 300) {
                args = args.substring(0, 300) + "...";
            }
            logRecord.setDetail("参数: [" + args + "]");
            HttpServletRequest request = currentRequest();
            if (request != null) {
                logRecord.setIp(clientIp(request));
            }
            logRecord.setCreateTime(LocalDateTime.now());
            operationLogMapper.insert(logRecord);
        } catch (Exception e) {
            log.warn("记录操作日志失败: {}", e.getMessage());
        }
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            return attrs.getRequest();
        }
        return null;
    }

    private String clientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isBlank() && !"unknown".equalsIgnoreCase(ip)) {
            return ip.split(",")[0].trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (ip != null && !ip.isBlank() && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        return request.getRemoteAddr();
    }
}