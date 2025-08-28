package com.end.dto;

import lombok.Data;

/**
 * Banner查询请求DTO
 */
@Data
public class BannerQueryRequest {
    
    private Integer page = 1;
    
    private Integer size = 20;
    
    private String title; // 标题模糊查询
    
    private Integer status; // 状态筛选
    
    private String linkType; // 链接类型筛选
    
    private String sortField = "sort_order"; // 排序字段
    
    private String sortOrder = "asc"; // 排序方向
}
