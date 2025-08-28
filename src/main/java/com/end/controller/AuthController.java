package com.end.controller;

import com.end.common.Result;
import com.end.dto.WechatLoginRequest;
import com.end.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 认证控制器
 */
@Tag(name = "认证管理", description = "用户认证相关接口")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {
    
    private final AuthService authService;
    
    @Operation(summary = "微信登录")
    @PostMapping("/wechatLogin")
    public Result<?> wechatLogin(@Valid @RequestBody WechatLoginRequest request) {
        return Result.success("登录成功", authService.wechatLogin(request));
    }
}
