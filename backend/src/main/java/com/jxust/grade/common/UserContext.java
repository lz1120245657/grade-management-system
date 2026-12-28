package com.jxust.grade.common;

/**
 * 当前登录用户上下文（基于 ThreadLocal）
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long userId() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.getUserId();
    }

    public static String role() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.getRole();
    }

    public static Long refId() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.getRefId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}