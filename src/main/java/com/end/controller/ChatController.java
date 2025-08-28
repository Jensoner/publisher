package com.end.controller;

import com.end.annotation.RequireAuth;
import com.end.common.Result;
import com.end.dto.ChatMessageRequest;
import com.end.service.ChatService;
import com.end.service.WebSocketChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 聊天控制器（HTTP接口）
 */
@Tag(name = "聊天管理", description = "聊天相关接口")
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
@Validated
@RequireAuth
public class ChatController {
    
    private final ChatService chatService;
    private final WebSocketChatService webSocketChatService;
    
    @Operation(summary = "发送消息")
    @PostMapping("/send")
    public Result<String> sendMessage(@Valid @RequestBody ChatMessageRequest request) {
        chatService.sendMessage(request);
        return Result.success("发送成功");
    }
    
    @Operation(summary = "聊天记录")
    @GetMapping("/messages")
    public Result<?> getChatMessages(@RequestParam(required = false) String userId,
                                    @RequestParam(defaultValue = "1") Integer page,
                                    @RequestParam(defaultValue = "20") Integer size) {
        // 验证userId参数
        if (userId == null || userId.trim().isEmpty() || "undefined".equals(userId)) {
            return Result.error("用户ID不能为空");
        }
        
        try {
            Long userIdLong = Long.parseLong(userId);
            return Result.success(chatService.getChatMessages(userIdLong, page, size));
        } catch (NumberFormatException e) {
            return Result.error("用户ID格式不正确");
        }
    }
    
    @Operation(summary = "聊天列表")
    @GetMapping("/list")
    public Result<?> getChatList() {
        return Result.success(chatService.getChatList());
    }
    
    @Operation(summary = "标记已读")
    @PostMapping("/read/{userId}")
    public Result<String> markAsRead(@PathVariable Long userId) {
        chatService.markAsRead(userId);
        return Result.success("标记成功");
    }
    
    @Operation(summary = "获取在线用户数量")
    @GetMapping("/online-count")
    public Result<Integer> getOnlineUserCount() {
        return Result.success(webSocketChatService.getOnlineUserCount());
    }
    
    @Operation(summary = "检查用户是否在线")
    @GetMapping("/online-status/{userId}")
    public Result<Boolean> checkUserOnline(@PathVariable Long userId) {
        return Result.success(webSocketChatService.isUserOnline(userId));
    }
}
