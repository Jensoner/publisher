package com.end.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 实名认证实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("real_name_auth")
public class RealNameAuth {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField("user_id")
    private Long userId;
    
    @TableField("real_name")
    private String realName;
    
    @TableField("id_card")
    private String idCard;
    
    @TableField("front_image")
    private String frontImage;
    
    @TableField("back_image")
    private String backImage;
    
    @TableField("status")
    private String status;
    
    @TableField("reject_reason")
    private String rejectReason;
    
    @TableField("audit_time")
    private LocalDateTime auditTime;
    
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    @TableField("deleted")
    private Boolean deleted;
}
