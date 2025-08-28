package com.end.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * WebSocket聊天消息DTO
 */
@Data
public class ChatMessageWS {
    
    /**
     * 消息类型
     */
    public enum MessageType {
        CHAT,       // 聊天消息
        JOIN,       // 加入聊天
        LEAVE,      // 离开聊天
        TYPING,     // 正在输入
        ONLINE,     // 上线通知
        OFFLINE     // 下线通知
    }
    
    private MessageType type;
    
    private Long senderId;
    
    private String senderName;
    
    private String senderAvatar;
    
    private Long receiverId;
    
    private String content;
    
    private String messageType; // text, image, product
    
    private Long productId;
    
    private LocalDateTime timestamp;
    
    private Long messageId; // 消息数据库ID
}
