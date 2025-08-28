package com.end.service.impl;

import com.end.dto.WechatLoginRequest;
import com.end.service.AuthService;
import com.end.service.WechatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 认证服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    
    private final WechatService wechatService;
    
    @Override
    public Object wechatLogin(WechatLoginRequest request) {
        // 委托给WechatService处理
        return wechatService.wechatLogin(request);
    }
}
