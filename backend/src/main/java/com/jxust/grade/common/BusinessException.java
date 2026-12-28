package com.jxust.grade.common;

import lombok.Getter;

/**
 * 业务异常：用于service层向前端返回可读的错误提示
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}