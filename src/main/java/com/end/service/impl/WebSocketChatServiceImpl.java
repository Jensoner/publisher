package com.end.service.impl;

import com.end.dto.ChatMessageWS;
import com.end.entity.ChatMessage;
import com.end.entity.User;
import com.end.mapper.ChatMessageMapper;
import com.end.mapper.UserMapper;
import com.end.service.WebSocketChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket聊天服务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketChatServiceImpl implements WebSocketChatService {
    
    private final SimpMessageSendingOperations messagingTemplate;
    private final ChatMessageMapper chatMessageMapper;
    private final UserMapper userMapper;
    
    // 在线用户管理
    private final ConcurrentHashMap<String, Long> sessionUserMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, String> userSessionMap = new ConcurrentHashMap<>();
    
    @Override
    public void sendMessage(ChatMessageWS message) {
        try {
            // 获取发送者信息
            User sender = userMapper.selectById(message.getSenderId());
            if (sender == null) {
                log.warn("发送者不存在: {}", message.getSenderId());
                return;
            }
            
            // 检查接收者是否存在
            User receiver = userMapper.selectById(message.getReceiverId());
            if (receiver == null) {
                log.warn("接收者不存在: {}", message.getReceiverId());
                return;
            }
            
            // 设置发送者信息
            message.setSenderName(sender.getNickname());
            message.setSenderAvatar(sender.getAvatar());
            message.setTimestamp(LocalDateTime.now());
            
            // 保存消息到数据库
            ChatMessage dbMessage = new ChatMessage();
            dbMessage.setSenderId(message.getSenderId());
            dbMessage.setReceiverId(message.getReceiverId());
            dbMessage.setProductId(message.getProductId());
            dbMessage.setMessageType(message.getMessageType());
            dbMessage.setContent(message.getContent());
            dbMessage.setIsRead(false);
            dbMessage.setCreateTime(LocalDateTime.now());
            
            chatMessageMapper.insert(dbMessage);
            message.setMessageId(dbMessage.getId());
            
            // 发送消息给接收者
            messagingTemplate.convertAndSendToUser(
                message.getReceiverId().toString(),
                "/queue/messages",
                message
            );
            
            // 也发送给发送者（用于确认消息已发送）
            messagingTemplate.convertAndSendToUser(
                message.getSenderId().toString(),
                "/queue/messages",
                message
            );
            
            log.info("消息发送成功: {} -> {}", message.getSenderId(), message.getReceiverId());
            
        } catch (Exception e) {
            log.error("发送消息失败", e);
        }
    }
    
    @Override
    public void addUser(ChatMessageWS message) {
        try {
            Long userId = message.getSenderId();
            String sessionId = userSessionMap.get(userId);
            
            // 如果用户已经在线，先移除旧的会话
            if (sessionId != null) {
                sessionUserMap.remove(sessionId);
            }
            
            // 记录新的会话
            sessionUserMap.put(message.getSenderName(), userId); // 这里用senderName作为sessionId的占位符
            userSessionMap.put(userId, message.getSenderName());
            
            // 广播用户上线
            broadcastUserOnline(userId, message.getSenderName());
            
        } catch (Exception e) {
            log.error("用户加入聊天失败", e);
        }
    }
    
    @Override
    public void removeUser(String sessionId) {
        try {
            Long userId = sessionUserMap.remove(sessionId);
            if (userId != null) {
                userSessionMap.remove(userId);
                
                // 获取用户信息
                User user = userMapper.selectById(userId);
                if (user != null) {
                    broadcastUserOffline(userId, user.getNickname());
                }
            }
        } catch (Exception e) {
            log.error("用户离开聊天失败", e);
        }
    }
    
    @Override
    public void broadcastTyping(ChatMessageWS message) {
        // 只发送给接收者
        if (message.getReceiverId() != null) {
            messagingTemplate.convertAndSendToUser(
                message.getReceiverId().toString(),
                "/queue/typing",
                message
            );
        }
    }
    
    @Override
    public void broadcastUserOnline(Long userId, String username) {
        ChatMessageWS message = new ChatMessageWS();
        message.setType(ChatMessageWS.MessageType.ONLINE);
        message.setSenderId(userId);
        message.setSenderName(username);
        message.setTimestamp(LocalDateTime.now());
        
        // 广播给所有用户
        messagingTemplate.convertAndSend("/topic/online", message);
    }
    
    @Override
    public void broadcastUserOffline(Long userId, String username) {
        ChatMessageWS message = new ChatMessageWS();
        message.setType(ChatMessageWS.MessageType.OFFLINE);
        message.setSenderId(userId);
        message.setSenderName(username);
        message.setTimestamp(LocalDateTime.now());
        
        // 广播给所有用户
        messagingTemplate.convertAndSend("/topic/online", message);
    }
    
    /**
     * 检查用户是否在线
     */
    public boolean isUserOnline(Long userId) {
        return userSessionMap.containsKey(userId);
    }
    
    /**
     * 获取在线用户数量
     */
    public int getOnlineUserCount() {
        return userSessionMap.size();
    }
}
