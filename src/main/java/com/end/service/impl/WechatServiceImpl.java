package com.end.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.end.dto.WechatLoginRequest;
import com.end.entity.User;
import com.end.mapper.UserMapper;
import com.end.service.WechatService;
import com.end.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 微信服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatServiceImpl implements WechatService {
    
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    
    @Value("${wechat.app.id:}")
    private String appId;
    
    @Value("${wechat.app.secret:}")
    private String appSecret;
    
    private final WebClient webClient = WebClient.builder().build();
    
    @Override
    public Object wechatLogin(WechatLoginRequest request) {
        try {
            // 1. 通过code获取openid
            String openid = getOpenidByCode(request.getCode());
            if (openid == null) {
                throw new RuntimeException("获取微信openid失败");
            }
            
            // 2. 查询用户是否存在
            User user = userMapper.selectByWechatOpenid(openid);
            
            if (user == null) {
                // 3. 如果用户不存在，创建新用户并设置默认数据
                user = createWechatUser(openid);
            }
            
            // 4. 更新最后登录时间
            user.setLastLoginTime(LocalDateTime.now());
            userMapper.updateById(user);
            
            // 5. 生成JWT token
            String token = jwtUtil.generateToken(user.getId());
            
            // 6. 构造返回结果，包含token、用户名、头像、用户id
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("userId", user.getId());
            result.put("username", user.getNickname());
            result.put("avatar", user.getAvatar());
            
            return result;
            
        } catch (Exception e) {
            log.error("微信登录失败", e);
            throw new RuntimeException("微信登录失败: " + e.getMessage());
        }
    }
    
    @Override
    public String getOpenidByCode(String code) {
        try {
            String url = String.format(
                "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                appId, appSecret, code
            );
            
            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            JSONObject jsonResponse = JSON.parseObject(response);
            
            if (jsonResponse.containsKey("errcode") && jsonResponse.getInteger("errcode") != 0) {
                log.error("微信API返回错误: {}", response);
                return null;
            }
            
            return jsonResponse.getString("openid");
            
        } catch (Exception e) {
            log.error("获取微信openid失败", e);
            return null;
        }
    }
    
    /**
     * 创建微信用户，设置默认数据
     */
    private User createWechatUser(String openid) {
        User user = new User();
        user.setPhone(""); // 微信用户可能没有手机号
        user.setNickname("微信用户" + openid.substring(0, 8)); // 默认用户名
        user.setAvatar("https://mmbiz.qpic.cn/mmbiz/icTdbqWNOwNRna42FI242Lcia07jQodd2FJGIYQfG0LAJGFxM4FbnQP6yfMxBgJ0F3YRqJCJ1aPAK2dQagdusBZg/0"); // 默认头像
        user.setGender(0); // 默认性别：未知
        user.setIsVerified(false);
        user.setStatus(1); // 正常状态
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        // 设置微信openid
        user.setWechatOpenid(openid);
        
        userMapper.insert(user);
        return user;
    }
}
