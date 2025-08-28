package com.end.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * 用户实名认证请求DTO
 */
@Data
public class UserAuthRequest {
    
    @NotBlank(message = "真实姓名不能为空")
    private String realName;
    
    @NotBlank(message = "身份证号不能为空")
    private String idCard;
    
    @NotBlank(message = "身份证正面照片不能为空")
    private String frontImage;
    
    @NotBlank(message = "身份证反面照片不能为空")
    private String backImage;
}
