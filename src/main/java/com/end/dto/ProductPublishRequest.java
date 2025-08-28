package com.end.dto;

import lombok.Data;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品发布请求DTO
 */
@Data
public class ProductPublishRequest {
    
    @NotBlank(message = "商品标题不能为空")
    @Size(max = 100, message = "商品标题不能超过100个字符")
    private String title;
    @NotBlank(message = "商品描述不能为空")
    @Size(max = 100, message = "商品标题不能超过100个字符")
    private String description;
    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.01", message = "商品价格必须大于0")
    private BigDecimal price;
    
    @NotEmpty(message = "商品图片不能为空")
    @Size(min = 1, max = 9, message = "商品图片数量必须在1-9张之间")
    private List<String> images;
    
    @NotNull(message = "商品分类不能为空")
    private Long categoryId;
    
    private Boolean freeShipping = false;
}
