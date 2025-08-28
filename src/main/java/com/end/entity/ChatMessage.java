package com.end.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 聊天消息实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("chat_message")
public class ChatMessage {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField("from_user_id")
    private Long senderId;
    
    @TableField("to_user_id")
    private Long receiverId;
    
    @TableField("product_id")
    private Long productId;
    
    @TableField("message_type")
    private String messageType;
    
    @TableField("content")
    private String content;
    
    @TableField("is_read")
    private Boolean isRead;
    
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableLogic
    @TableField("deleted")
    private Boolean deleted;
}
