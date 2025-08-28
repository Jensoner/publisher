package com.end.service;

import com.end.dto.ProductPublishRequest;
import com.end.dto.ProductQueryRequest;

import java.util.List;
import java.util.Map;

/**
 * 商品服务接口
 */
public interface ProductService {
    
    /**
     * 发布商品
     */
    Object publishProduct(ProductPublishRequest request);
    
    /**
     * 商品列表
     */
    Object getProductList(ProductQueryRequest request);
    
    /**
     * 推荐商品
     */
    Object getRecommendProducts(Integer page, Integer size);
    
    /**
     * 商品详情
     */
    Object getProductDetail(Long id);
    
    /**
     * 搜索商品
     */
    Object searchProducts(String keyword, Integer page, Integer size);
    
    /**
     * 增加浏览量
     */
    void addViewCount(Long id);
    
    /**
     * 收藏商品
     */
    void collectProduct(Long id);
    
    /**
     * 取消收藏
     */
    void uncollectProduct(Long id);
    
    /**
     * 收藏状态
     */
    Map<String, Object> getCollectStatus(Long id);
    
    /**
     * 相关商品
     */
    List<Object> getRelatedProducts(Long productId, Integer size);
    
    /**
     * 热门商品
     */
    List<Object> getHotProducts(Long categoryId, Integer size);
}
