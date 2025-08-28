package com.end.service;

import java.util.List;

/**
 * 分类服务接口
 */
public interface CategoryService {
    
    /**
     * 获取分类列表
     */
    List<Object> getCategoryList(Long parentId);
    
    /**
     * 获取分类树
     */
    List<Object> getCategoryTree();
}
