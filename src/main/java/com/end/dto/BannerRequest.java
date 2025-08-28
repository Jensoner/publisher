package com.end.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * Banner请求DTO
 */
@Data
public class BannerRequest {
    
    @NotBlank(message = "标题不能为空")
    private String title;
    
    @NotBlank(message = "图片URL不能为空")
    private String imageUrl;
    
    private String linkUrl;
    
    private String linkType = "none"; // none, url, product, category
    
    private Long targetId;
    
    private String description;
    
    private Integer sortOrder = 0;
    
    @NotNull(message = "状态不能为空")
    private Integer status = 1; // 0-禁用，1-启用
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
}
