package com.end.controller;

import com.end.annotation.RequireAuth;
import com.end.common.Result;
import com.end.dto.UserAuthRequest;
import com.end.dto.UserInfoUpdateRequest;
import com.end.entity.Address;
import com.end.service.UserService;
import com.end.vo.StatsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 用户控制器
 */
@Tag(name = "用户管理", description = "用户相关接口")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Validated
@RequireAuth
public class UserController {
    
    private final UserService userService;
    
    @Operation(summary = "获取用户信息")
    @GetMapping("/info")
    public Result<?> getUserInfo() {
        return Result.success(userService.getCurrentUserInfo());
    }

    @Operation(summary = "获取用户账号信息")
    @GetMapping("/stats")
    public Result<StatsVO> getUserStatus() {
        return Result.success(userService.getUserStats());
    }
    @Operation(summary = "获取卖家账号信息")
    @GetMapping("/stats/seller/{id}")
    public Result<StatsVO> getSellerStatus(@PathVariable  Long id) {
        return Result.success(userService.getSellerStats(id));
    }

    @Operation(summary = "获取指定用户信息")
    @GetMapping("/info/{id}")
    @RequireAuth(required = false)
    public Result<?> getUserInfo(@PathVariable Long id) {
        return Result.success(userService.getUserInfo(id));
    }
    
    @Operation(summary = "更新用户信息")
    @PutMapping("/info")
    public Result<String> updateUserInfo(@Valid @RequestBody UserInfoUpdateRequest request) {
        userService.updateUserInfo(request);
        return Result.success("更新成功");
    }
    
    @Operation(summary = "实名认证")
    @PostMapping("/auth")
    public Result<String> realNameAuth(@Valid @RequestBody UserAuthRequest request) {
        userService.realNameAuth(request);
        return Result.success("提交成功，请等待审核");
    }
    
    @Operation(summary = "用户收藏列表")
    @GetMapping("/collect/list")
    public Result<?> getCollectList(@RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(userService.getCollectList(page, size));
    }
    
    @Operation(summary = "地址列表")
    @GetMapping("/address/list")
    public Result<?> getAddressList() {
        return Result.success(userService.getAddressList());
    }

    @Operation(summary = "获取地址详情")
    @GetMapping("/address/{id}")
    public Result<Address> getAddressDetail(@PathVariable Long id) {
        return Result.success(userService.getAddressDetail(id));
    }
    @Operation(summary = "添加地址")
    @PostMapping("/address")
    public Result<String> addAddress(@Valid @RequestBody com.end.dto.AddressRequest request) {
        userService.addAddress(request);
        return Result.success("添加成功");
    }
    
    @Operation(summary = "更新地址")
    @PutMapping("/address/{id}")
    public Result<String> updateAddress(@PathVariable Long id, @Valid @RequestBody com.end.dto.AddressRequest request) {
        userService.updateAddress(id, request);
        return Result.success("更新成功");
    }
    
    @Operation(summary = "删除地址")
    @DeleteMapping("/address/{id}")
    public Result<String> deleteAddress(@PathVariable Long id) {
        userService.deleteAddress(id);
        return Result.success("删除成功");
    }
    
    @Operation(summary = "设为默认地址")
    @PostMapping("/address/default/{id}")
    public Result<String> setDefaultAddress(@PathVariable Long id) {
        userService.setDefaultAddress(id);
        return Result.success("设置成功");
    }
}
