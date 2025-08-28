package com.end.service;

import com.end.dto.WechatLoginRequest;

/**
 * 微信服务接口
 */
public interface WechatService {
    
    /**
     * 微信登录
     * @param request 微信登录请求
     * @return 登录结果
     */
    Object wechatLogin(WechatLoginRequest request);
    
    /**
     * 通过code获取微信openid
     * @param code 授权码
     * @return openid
     */
    String getOpenidByCode(String code);
}
