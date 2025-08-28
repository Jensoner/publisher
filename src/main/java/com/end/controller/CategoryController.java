package com.end.controller;

import com.end.common.Result;
import com.end.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 分类控制器
 */
@Tag(name = "分类管理", description = "商品分类相关接口")
@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {
    
    private final CategoryService categoryService;
    
    @Operation(summary = "获取分类列表")
    @GetMapping("/list")
    public Result<?> getCategoryList() {
        return Result.success(categoryService.getCategoryList(null));
    }
}
