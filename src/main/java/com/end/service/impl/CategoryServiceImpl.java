package com.end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.end.entity.Category;
import com.end.mapper.CategoryMapper;
import com.end.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 分类服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    
    private final CategoryMapper categoryMapper;
    
    @Override
    public List<Object> getCategoryList(Long parentId) {
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        List<Category> categories = categoryMapper.selectList(queryWrapper);
        return categories.stream()
                .map(this::buildCategoryInfo)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Object> getCategoryTree() {
        // 简化实现，直接返回分类列表
        return getCategoryList(null);
    }
    
    private Map<String, Object> buildCategoryInfo(Category category) {
        Map<String, Object> categoryInfo = new HashMap<>();
        categoryInfo.put("id", category.getId());
        categoryInfo.put("name", category.getName());
        categoryInfo.put("icon", category.getIcon());
        return categoryInfo;
    }
}
