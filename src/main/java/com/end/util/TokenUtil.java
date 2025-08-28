package com.end.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Token工具类
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TokenUtil {
    
    private final JwtUtil jwtUtil;
    
    /**
     * 从请求头中获取token
     */
    public String getTokenFromRequest() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String authHeader = request.getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    return authHeader.substring(7);
                }
            }
        } catch (Exception e) {
            log.error("获取token失败", e);
        }
        return null;
    }
    
    /**
     * 从请求头中获取用户ID
     */
    public Long getUserIdFromRequest() {
        String token = getTokenFromRequest();
        if (token != null) {
            return jwtUtil.getUserIdFromToken(token);
        }
        return null;
    }
    
    /**
     * 验证请求头中的token是否有效
     */
    public boolean validateTokenFromRequest() {
        String token = getTokenFromRequest();
        if (token != null) {
            return jwtUtil.validateToken(token);
        }
        return false;
    }
}
