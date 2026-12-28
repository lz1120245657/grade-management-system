package com.jxust.grade.aspect;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解：标注在 Controller 方法上，由 AOP 切面自动记录日志
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogOperation {
    /** 操作模块，如“学生管理”“成绩审核” */
    String module();

    /** 操作动作，如“新增”“审核通过” */
    String action();
}