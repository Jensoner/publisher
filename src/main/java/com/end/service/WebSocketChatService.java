package com.end.service;

import com.end.dto.ChatMessageWS;

/**
 * WebSocket聊天服务接口
 */
public interface WebSocketChatService {
    
    /**
     * 发送消息
     */
    void sendMessage(ChatMessageWS message);
    
    /**
     * 用户加入聊天
     */
    void addUser(ChatMessageWS message);
    
    /**
     * 用户离开聊天
     */
    void removeUser(String sessionId);
    
    /**
     * 广播正在输入状态
     */
    void broadcastTyping(ChatMessageWS message);
    
    /**
     * 广播用户上线状态
     */
    void broadcastUserOnline(Long userId, String username);
    
    /**
     * 广播用户下线状态
     */
    void broadcastUserOffline(Long userId, String username);
    
    /**
     * 检查用户是否在线
     */
    boolean isUserOnline(Long userId);
    
    /**
     * 获取在线用户数量
     */
    int getOnlineUserCount();
}
