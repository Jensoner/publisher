package com.end.controller;

import com.end.annotation.RequireAuth;
import com.end.common.Result;
import com.end.dto.ProductPublishRequest;
import com.end.dto.ProductQueryRequest;
import com.end.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 商品控制器
 */
@Tag(name = "商品管理", description = "商品相关接口")
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
@Validated
public class ProductController {
    
    private final ProductService productService;
    
    @Operation(summary = "发布商品")
    @PostMapping("/publish")
    @RequireAuth
    public Result<?> publishProduct(@Valid @RequestBody ProductPublishRequest request) {
        return Result.success("发布成功", productService.publishProduct(request));
    }
    
    @Operation(summary = "商品列表")
    @GetMapping("/list")
    public Result<?> getProductList(ProductQueryRequest request) {
        return Result.success(productService.getProductList(request));
    }
    
    @Operation(summary = "商品详情")
    @GetMapping("/detail/{id}")
    public Result<?> getProductDetail(@PathVariable Long id) {
        return Result.success(productService.getProductDetail(id));
    }
    
    @Operation(summary = "搜索商品")
    @GetMapping("/search")
    public Result<?> searchProducts(@RequestParam String keyword,
                                   @RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "20") Integer size) {
        return Result.success(productService.searchProducts(keyword, page, size));
    }
}
