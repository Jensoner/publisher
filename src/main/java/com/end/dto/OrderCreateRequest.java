package com.end.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

/**
 * 订单创建请求DTO
 */
@Data
public class OrderCreateRequest {
    
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    @NotNull(message = "收货地址ID不能为空")
    private Long addressId;
    
    private String remark;
}
