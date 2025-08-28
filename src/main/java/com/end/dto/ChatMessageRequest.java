package com.end.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

/**
 * 聊天消息请求DTO
 */
@Data
public class ChatMessageRequest {
    
    @NotNull(message = "接收者ID不能为空")
    private Long receiverId;
    
    private Long productId;
    
    @NotBlank(message = "消息类型不能为空")
    private String messageType; // text, image
    
    @NotBlank(message = "消息内容不能为空")
    private String content;
}
