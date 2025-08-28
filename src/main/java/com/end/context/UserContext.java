package com.end.context;

/**
 * 用户上下文，用于在请求线程中存储当前用户信息
 */
public class UserContext {
    
    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();
    
    /**
     * 设置当前用户ID
     */
    public static void setUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }
    
    /**
     * 获取当前用户ID
     */
    public static Long getUserId() {
        return USER_ID_HOLDER.get();
    }
    
    /**
     * 清除当前用户信息
     */
    public static void clear() {
        USER_ID_HOLDER.remove();
    }
    
    /**
     * 获取当前用户ID，如果为空则抛出异常
     */
    public static Long getCurrentUserId() {
        Long userId = getUserId();
        if (userId == null) {
            throw new RuntimeException("请先登录");
        }
        return userId;
    }
}
