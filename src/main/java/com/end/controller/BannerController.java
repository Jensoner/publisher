package com.end.controller;

import com.end.annotation.RequireAuth;
import com.end.common.Result;
import com.end.dto.BannerQueryRequest;
import com.end.dto.BannerRequest;
import com.end.service.BannerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * Banner控制器
 */
@Tag(name = "Banner管理", description = "Banner广告相关接口")
@RestController
@RequestMapping("/banner")
@RequiredArgsConstructor
@Validated
public class BannerController {
    
    private final BannerService bannerService;
    
    @Operation(summary = "获取有效Banner列表（前端）")
    @GetMapping("/active")
    public Result<?> getActiveBanners() {
        return Result.success(bannerService.getActiveBanners());
    }
    
    @Operation(summary = "创建Banner（管理端）")
    @PostMapping
    @RequireAuth
    public Result<Long> createBanner(@Valid @RequestBody BannerRequest request) {
        Long bannerId = bannerService.createBanner(request);
        return Result.success("创建成功", bannerId);
    }
    
    @Operation(summary = "更新Banner（管理端）")
    @PutMapping("/{id}")
    @RequireAuth
    public Result<String> updateBanner(@PathVariable Long id, @Valid @RequestBody BannerRequest request) {
        bannerService.updateBanner(id, request);
        return Result.success("更新成功");
    }
    
    @Operation(summary = "删除Banner（管理端）")
    @DeleteMapping("/{id}")
    @RequireAuth
    public Result<String> deleteBanner(@PathVariable Long id) {
        bannerService.deleteBanner(id);
        return Result.success("删除成功");
    }
    
    @Operation(summary = "获取Banner详情")
    @GetMapping("/{id}")
    public Result<?> getBannerDetail(@PathVariable Long id) {
        return Result.success(bannerService.getBannerDetail(id));
    }
    
    @Operation(summary = "获取Banner列表（管理端）")
    @GetMapping("/list")
    @RequireAuth
    public Result<?> getBannerList(BannerQueryRequest request) {
        return Result.success(bannerService.getBannerList(request));
    }
    
    @Operation(summary = "更新Banner状态（管理端）")
    @PatchMapping("/{id}/status")
    @RequireAuth
    public Result<String> updateBannerStatus(@PathVariable Long id, @RequestParam Integer status) {
        bannerService.updateBannerStatus(id, status);
        return Result.success("状态更新成功");
    }
    
    @Operation(summary = "更新Banner排序（管理端）")
    @PatchMapping("/{id}/sort")
    @RequireAuth
    public Result<String> updateBannerSort(@PathVariable Long id, @RequestParam Integer sortOrder) {
        bannerService.updateBannerSort(id, sortOrder);
        return Result.success("排序更新成功");
    }
}
