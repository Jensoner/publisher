package com.end.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Banner广告实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("banner")
public class Banner {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private String title;
    
    @TableField("image_url")
    private String imageUrl;
    
    @TableField("link_url")
    private String linkUrl;
    
    @TableField("link_type")
    private String linkType; // none, url, product, category
    
    @TableField("target_id")
    private Long targetId;
    
    private String description;
    
    @TableField("sort_order")
    private Integer sortOrder;
    
    private Integer status; // 0-禁用，1-启用
    
    @TableField("start_time")
    private LocalDateTime startTime;
    
    @TableField("end_time")
    private LocalDateTime endTime;
    
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Boolean deleted;
}
