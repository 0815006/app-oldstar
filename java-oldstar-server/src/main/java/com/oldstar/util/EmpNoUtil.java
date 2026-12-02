package com.oldstar.util;

import java.util.regex.Pattern;

/**
 * 7 位工号解析与校验工具类
 *
 * 约定（对齐 aicode-v1 模式）：前端在 HTTP Header 的 token 字段中携带
 * 当前操作人的 7 位工号（纯 7 位数字），用于标记"是谁在操作"。
 * token header 的语义就是工号本身，不是 JWT/Session 凭证，不做签名校验。
 *
 * 所有 Controller 接收后必须经 {@link #resolveEmpNo(String)} 校验：
 * trim + 7 位数字正则白名单，非法返回 null 并拒绝业务请求（防止注入/路径穿越）。
 */
public final class EmpNoUtil {

    /** 7 位纯数字工号白名单 */
    private static final Pattern EMP_NO_PATTERN = Pattern.compile("^\\d{7}$");

    private EmpNoUtil() {
    }

    /**
     * 从 token header 解析工号，仅接受 7 位数字。
     *
     * @param token 请求头 token 字段的原始值（即工号）
     * @return 合法工号（trim 后）；非法返回 null
     */
    public static String resolveEmpNo(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        String empNo = token.trim();
        return EMP_NO_PATTERN.matcher(empNo).matches() ? empNo : null;
    }

    /**
     * 是否为合法 7 位工号
     */
    public static boolean isValidEmpNo(String empNo) {
        return resolveEmpNo(empNo) != null;
    }
}
