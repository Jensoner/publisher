package com.end.dto;

import lombok.Data;

/**
 * 商品查询请求DTO
 */
@Data
public class ProductQueryRequest {
    
    private Integer page = 1;
    
    private Integer size = 20;
    
    private Long categoryId;
    
    private String keyword;
    
    private String sortType = "default"; // default, price, time, distance
    
    private String sortOrder = "desc"; // asc, desc
    
    private String status = "selling";
    
    private String type; // mine: 我的商品
}
