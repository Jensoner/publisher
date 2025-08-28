package com.end.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 微信登录请求DTO
 */
@Data
@Schema(description = "微信登录请求")
public class WechatLoginRequest {
    
    @Schema(description = "微信授权码", example = "081234567890abcdef")
    @NotBlank(message = "授权码不能为空")
    private String code;
}
