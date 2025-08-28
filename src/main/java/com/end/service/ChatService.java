package com.end.service;

import com.end.dto.ChatMessageRequest;

/**
 * 聊天服务接口
 */
public interface ChatService {
    
    /**
     * 发送消息
     */
    void sendMessage(ChatMessageRequest request);
    
    /**
     * 获取聊天记录
     */
    Object getChatMessages(Long userId, Integer page, Integer size);
    
    /**
     * 获取聊天列表
     */
    Object getChatList();
    
    /**
     * 标记已读
     */
    void markAsRead(Long userId);
}
