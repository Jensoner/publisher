package com.end.controller;

import com.end.dto.ChatMessageWS;
import com.end.service.WebSocketChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

/**
 * WebSocket聊天控制器
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketChatController {
    
    private final WebSocketChatService webSocketChatService;
    
    /**
     * 发送聊天消息
     */
    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload ChatMessageWS chatMessage, SimpMessageHeaderAccessor headerAccessor) {
        try {
            // 从会话中获取用户ID
            Long userId = (Long) headerAccessor.getSessionAttributes().get("userId");
            if (userId == null) {
                log.warn("用户未认证，无法发送消息");
                return;
            }
            
            chatMessage.setSenderId(userId);
            chatMessage.setType(ChatMessageWS.MessageType.CHAT);
            
            webSocketChatService.sendMessage(chatMessage);
            
        } catch (Exception e) {
            log.error("发送消息失败", e);
        }
    }
    
    /**
     * 用户加入聊天
     */
    @MessageMapping("/chat.addUser")
    public void addUser(@Payload ChatMessageWS chatMessage, SimpMessageHeaderAccessor headerAccessor) {
        try {
            Long userId = chatMessage.getSenderId();
            if (userId == null) {
                log.warn("用户ID为空，无法加入聊天");
                return;
            }
            
            // 在WebSocket会话中存储用户ID
            headerAccessor.getSessionAttributes().put("userId", userId);
            headerAccessor.getSessionAttributes().put("username", chatMessage.getSenderName());
            
            chatMessage.setType(ChatMessageWS.MessageType.JOIN);
            webSocketChatService.addUser(chatMessage);
            
            log.info("用户 {} ({}) 加入聊天", chatMessage.getSenderName(), userId);
            
        } catch (Exception e) {
            log.error("用户加入聊天失败", e);
        }
    }
    
    /**
     * 正在输入状态
     */
    @MessageMapping("/chat.typing")
    public void typing(@Payload ChatMessageWS chatMessage, SimpMessageHeaderAccessor headerAccessor) {
        try {
            Long userId = (Long) headerAccessor.getSessionAttributes().get("userId");
            if (userId == null) {
                return;
            }
            
            chatMessage.setSenderId(userId);
            chatMessage.setType(ChatMessageWS.MessageType.TYPING);
            
            webSocketChatService.broadcastTyping(chatMessage);
            
        } catch (Exception e) {
            log.error("发送输入状态失败", e);
        }
    }
}
