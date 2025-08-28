package com.end.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "product", autoResultMap = true)
public class Product {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private String title;
    
    private BigDecimal price;
    private String description;
    
    @TableField(value = "images", typeHandler = JacksonTypeHandler.class)
    private List<String> images;
    
    @TableField("category_id")
    private Long categoryId;
    
    @TableField("user_id")
    private Long userId;
    
    @TableField("free_shipping")
    private Boolean freeShipping;
    
    private String status;
    
    @TableField("view_count")
    private Integer viewCount;
    
    @TableField("collect_count")
    private Integer collectCount;
    
    @TableField("is_top")
    private Boolean isTop;
    
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Boolean deleted;
    
    // 非数据库字段
    @TableField(exist = false)
    private User seller; // 卖家信息
}
