package com.end.service;

import com.end.dto.WechatLoginRequest;

/**
 * 认证服务接口
 */
public interface AuthService {
    
    /**
     * 微信登录
     */
    Object wechatLogin(WechatLoginRequest request);
}
