package com.end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.end.dto.ChatMessageRequest;
import com.end.entity.ChatMessage;
import com.end.entity.User;
import com.end.mapper.ChatMessageMapper;
import com.end.mapper.UserMapper;
import com.end.service.ChatService;
import com.end.util.SecurityUtil;
import com.end.util.TokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 聊天服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {
    
    private final ChatMessageMapper chatMessageMapper;
    private final UserMapper userMapper;
    private final TokenUtil tokenUtil;
    
    @Override
    public void sendMessage(ChatMessageRequest request) {
        // 从上下文获取用户ID
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        if (userId.equals(request.getReceiverId())) {
            throw new RuntimeException("不能给自己发消息");
        }
        
        // 检查接收者是否存在
        User receiver = userMapper.selectById(request.getReceiverId());
        if (receiver == null) {
            throw new RuntimeException("接收者不存在");
        }
        
        // 创建消息
        ChatMessage message = new ChatMessage();
        message.setSenderId(userId);
        message.setReceiverId(request.getReceiverId());
        message.setProductId(request.getProductId());
        message.setMessageType(request.getMessageType());
        message.setContent(request.getContent());
        message.setIsRead(false);
        message.setCreateTime(LocalDateTime.now());
        
        chatMessageMapper.insert(message);
        
        log.info("用户 {} 向用户 {} 发送消息: {}", userId, request.getReceiverId(), request.getContent());
    }
    
    @Override
    public Object getChatMessages(Long userId, Integer page, Integer size) {
        // 从上下文获取用户ID
        Long currentUserId = SecurityUtil.getCurrentUserIdRequired();
        
        Page<ChatMessage> pageObj = new Page<>(page, size);
        QueryWrapper<ChatMessage> queryWrapper = new QueryWrapper<>();
        queryWrapper.and(wrapper -> 
            wrapper.and(w -> w.eq("from_user_id", currentUserId).eq("to_user_id", userId))
                   .or(w -> w.eq("from_user_id", userId).eq("to_user_id", currentUserId))
        );
        queryWrapper.orderByAsc("create_time");
        
        IPage<ChatMessage> result = chatMessageMapper.selectPage(pageObj, queryWrapper);
        
        List<Object> messages = result.getRecords().stream()
                .map(this::buildMessageInfo)
                .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("list", messages);
        response.put("total", result.getTotal());
        response.put("pages", result.getPages());
        response.put("current", result.getCurrent());
        response.put("size", result.getSize());
        
        // 标记消息为已读
        markMessagesAsRead(userId, currentUserId);
        
        return response;
    }
    
    @Override
    public Object getChatList() {
        // 从上下文获取用户ID
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        // 获取所有与当前用户相关的聊天记录
        QueryWrapper<ChatMessage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("from_user_id", userId).or().eq("to_user_id", userId);
        queryWrapper.orderByDesc("create_time");
        
        List<ChatMessage> allMessages = chatMessageMapper.selectList(queryWrapper);
        
        // 按对话分组
        Map<Long, ChatMessage> latestMessages = new HashMap<>();
        Map<Long, Integer> unreadCounts = new HashMap<>();
        
        for (ChatMessage message : allMessages) {
            Long otherUserId = message.getSenderId().equals(userId) ? 
                message.getReceiverId() : message.getSenderId();
            
            // 记录最新消息
            if (!latestMessages.containsKey(otherUserId)) {
                latestMessages.put(otherUserId, message);
            }
            
            // 统计未读消息数
            if (!message.getIsRead() && message.getReceiverId().equals(userId)) {
                unreadCounts.put(otherUserId, unreadCounts.getOrDefault(otherUserId, 0) + 1);
            }
        }
        
        // 构建聊天列表
        List<Object> chatList = new ArrayList<>();
        for (Map.Entry<Long, ChatMessage> entry : latestMessages.entrySet()) {
            Long otherUserId = entry.getKey();
            ChatMessage lastMessage = entry.getValue();
            
            User otherUser = userMapper.selectById(otherUserId);
            if (otherUser != null) {
                Map<String, Object> chatInfo = new HashMap<>();
                chatInfo.put("id", lastMessage.getId());
                chatInfo.put("userId", otherUserId);
                chatInfo.put("username", otherUser.getNickname());
                chatInfo.put("avatar", otherUser.getAvatar());
                chatInfo.put("lastMessage", lastMessage.getContent());
                chatInfo.put("lastTime", lastMessage.getCreateTime());
                chatInfo.put("unreadCount", unreadCounts.getOrDefault(otherUserId, 0));
                chatInfo.put("online", false); // 简化处理，实际需要实现在线状态
                
                chatList.add(chatInfo);
            }
        }
        
        // 按最后消息时间排序
        chatList.sort((a, b) -> {
            LocalDateTime timeA = (LocalDateTime) ((Map<?, ?>) a).get("lastTime");
            LocalDateTime timeB = (LocalDateTime) ((Map<?, ?>) b).get("lastTime");
            return timeB.compareTo(timeA);
        });
        
        return chatList;
    }
    
    @Override
    public void markAsRead(Long userId) {
        // 从上下文获取用户ID
        Long currentUserId = SecurityUtil.getCurrentUserIdRequired();
        
        markMessagesAsRead(userId, currentUserId);
    }
    
    private void markMessagesAsRead(Long senderId, Long receiverId) {
        QueryWrapper<ChatMessage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("from_user_id", senderId);
        queryWrapper.eq("to_user_id", receiverId);
        queryWrapper.eq("is_read", false);
        
        List<ChatMessage> unreadMessages = chatMessageMapper.selectList(queryWrapper);
        for (ChatMessage message : unreadMessages) {
            message.setIsRead(true);
            chatMessageMapper.updateById(message);
        }
    }
    
    private Object buildMessageInfo(ChatMessage message) {
        Map<String, Object> messageInfo = new HashMap<>();
        messageInfo.put("id", message.getId());
        messageInfo.put("senderId", message.getSenderId());
        messageInfo.put("receiverId", message.getReceiverId());
        messageInfo.put("productId", message.getProductId());
        messageInfo.put("messageType", message.getMessageType());
        messageInfo.put("content", message.getContent());
        messageInfo.put("isRead", message.getIsRead());
        messageInfo.put("createTime", message.getCreateTime());
        
        return messageInfo;
    }
}
