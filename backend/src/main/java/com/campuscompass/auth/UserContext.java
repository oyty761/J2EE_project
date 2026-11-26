package com.campuscompass.auth;

/**
 * 当前用户上下文（已移除 Token 认证，仅保留"当前用户"概念）。
 * 默认为种子用户 id=1（zhangsan）；登录接口调用 setUserId 切换当前用户。
 */
public class UserContext {

    private static final long DEFAULT_USER_ID = 1L;

    private static volatile long currentUserId = DEFAULT_USER_ID;

    public static void setUserId(Long userId) {
        currentUserId = (userId == null) ? DEFAULT_USER_ID : userId;
    }

    /**
     * @return 当前用户 ID，始终非空（未登录时返回默认用户）
     */
    public static Long getUserId() {
        return currentUserId;
    }

    public static void clear() {
        currentUserId = DEFAULT_USER_ID;
    }
}
