package com.end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.end.dto.ProductPublishRequest;
import com.end.dto.ProductQueryRequest;
import com.end.entity.Product;
import com.end.entity.User;
import com.end.entity.UserCollect;
import com.end.mapper.ProductMapper;
import com.end.mapper.UserCollectMapper;
import com.end.mapper.UserMapper;
import com.end.service.ProductService;
import com.end.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 商品服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final UserCollectMapper userCollectMapper;
    
    @Override
    public Object publishProduct(ProductPublishRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        // 检查用户是否已实名认证
        User user = userMapper.selectById(userId);
        if (user == null || !user.getIsVerified()) {
            throw new RuntimeException("请先完成实名认证");
        }
        
        // 创建商品
        Product product = new Product();
        BeanUtils.copyProperties(request, product);
        product.setUserId(userId);
        product.setStatus("selling");
        product.setViewCount(0);
        product.setDescription(request.getDescription());
        product.setCollectCount(0);
        product.setIsTop(false);
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        
        productMapper.insert(product);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", product.getId());
        return result;
    }
    
    @Override
    public Object getProductList(ProductQueryRequest request) {
        Page<Product> page = new Page<>(request.getPage(), request.getSize());
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        
        // 基本条件
        queryWrapper.eq("status", request.getStatus());
        
        // 分类筛选
        if (request.getCategoryId() != null) {
            queryWrapper.eq("category_id", request.getCategoryId());
        }
        
        // 关键词搜索
        if (request.getKeyword() != null && !request.getKeyword().trim().isEmpty()) {
            queryWrapper.like("title", request.getKeyword().trim());
        }
        
        // 我的商品
        if ("mine".equals(request.getType())) {
            Long userId = SecurityUtil.getCurrentUserId();
            if (userId != null) {
                queryWrapper.eq("user_id", userId);
            }
        }
        
        // 排序
        switch (request.getSortType()) {
            case "price":
                if ("asc".equals(request.getSortOrder())) {
                    queryWrapper.orderByAsc("price");
                } else {
                    queryWrapper.orderByDesc("price");
                }
                break;
            case "time":
                queryWrapper.orderByDesc("create_time");
                break;
            case "distance":
                // TODO: 实现距离排序
                queryWrapper.orderByDesc("create_time");
                break;
            default:
                queryWrapper.orderByDesc("is_top", "create_time");
                break;
        }
        
        IPage<Product> result = productMapper.selectPage(page, queryWrapper);
        
        // 填充商品信息
        List<Product> products = result.getRecords().stream()
                .map(this::fillProductInfo)
                .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("list", products);
        response.put("total", result.getTotal());
        response.put("pages", result.getPages());
        response.put("current", result.getCurrent());
        response.put("size", result.getSize());
        
        return response;
    }
    
    @Override
    public Object getRecommendProducts(Integer page, Integer size) {
        Page<Product> pageObj = new Page<>(page, size);
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", "selling");
        queryWrapper.orderByDesc("view_count", "create_time");
        
        IPage<Product> result = productMapper.selectPage(pageObj, queryWrapper);
        
        List<Product> products = result.getRecords().stream()
                .map(this::fillProductInfo)
                .collect(Collectors.toList());
        
        return products;
    }
    
    @Override
    public Object getProductDetail(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        
        // 填充商品信息
        product = fillProductInfo(product);
        
        // 获取卖家信息
        User seller = userMapper.selectById(product.getUserId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("product", product);
        result.put("seller", buildSellerInfo(seller));
        
        return result;
    }
    
    @Override
    public Object searchProducts(String keyword, Integer page, Integer size) {
        ProductQueryRequest request = new ProductQueryRequest();
        request.setKeyword(keyword);
        request.setPage(page);
        request.setSize(size);
        request.setSortType("default");
        
        return getProductList(request);
    }
    
    @Override
    public void addViewCount(Long id) {
        Product product = productMapper.selectById(id);
        if (product != null) {
            product.setViewCount(product.getViewCount() + 1);
            productMapper.updateById(product);
        }
    }
    
    @Override
    public void collectProduct(Long id) {
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        // 检查是否已收藏
        QueryWrapper<UserCollect> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("product_id", id);
        UserCollect existing = userCollectMapper.selectOne(queryWrapper);
        
        if (existing != null) {
            throw new RuntimeException("已收藏该商品");
        }
        
        // 添加收藏
        UserCollect collect = new UserCollect();
        collect.setUserId(userId);
        collect.setProductId(id);
        collect.setCreateTime(LocalDateTime.now());
        userCollectMapper.insert(collect);
        
        // 更新商品收藏数
        Product product = productMapper.selectById(id);
        if (product != null) {
            product.setCollectCount(product.getCollectCount() + 1);
            productMapper.updateById(product);
        }
    }
    
    @Override
    public void uncollectProduct(Long id) {
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        // 删除收藏
        QueryWrapper<UserCollect> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("product_id", id);
        UserCollect collect = userCollectMapper.selectOne(queryWrapper);
        
        if (collect == null) {
            throw new RuntimeException("未收藏该商品");
        }
        
        userCollectMapper.deleteById(collect.getId());
        
        // 更新商品收藏数
        Product product = productMapper.selectById(id);
        if (product != null) {
            product.setCollectCount(Math.max(0, product.getCollectCount() - 1));
            productMapper.updateById(product);
        }
    }
    
    @Override
    public Map<String, Object> getCollectStatus(Long id) {
        Long userId = SecurityUtil.getCurrentUserId();
        boolean isCollected = false;
        
        if (userId != null) {
            QueryWrapper<UserCollect> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId).eq("product_id", id);
            UserCollect collect = userCollectMapper.selectOne(queryWrapper);
            isCollected = collect != null;
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("isCollected", isCollected);
        return result;
    }
    
    @Override
    public List<Object> getRelatedProducts(Long productId, Integer size) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            return new ArrayList<>();
        }
        
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", "selling");
        queryWrapper.eq("category_id", product.getCategoryId());
        queryWrapper.ne("id", productId);
        queryWrapper.orderByDesc("view_count");
        queryWrapper.last("LIMIT " + size);
        
        List<Product> products = productMapper.selectList(queryWrapper);
        
        return products.stream()
                .map(this::fillProductInfo)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Object> getHotProducts(Long categoryId, Integer size) {
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", "selling");
        queryWrapper.eq("category_id", categoryId);
        queryWrapper.orderByDesc("view_count", "collect_count");
        queryWrapper.last("LIMIT " + size);
        
        List<Product> products = productMapper.selectList(queryWrapper);
        
        return products.stream()
                .map(this::fillProductInfo)
                .collect(Collectors.toList());
    }
    
    /**
     * 填充商品信息
     */
    private Product fillProductInfo(Product product) {
        // 由于移除了地址相关字段，这里不再需要组合地址
        return product;
    }
    
    /**
     * 构建卖家信息
     */
    private Map<String, Object> buildSellerInfo(User seller) {
        Map<String, Object> sellerInfo = new HashMap<>();
        sellerInfo.put("id", seller.getId());
        sellerInfo.put("nickname", seller.getNickname());
        sellerInfo.put("avatar", seller.getAvatar());
        sellerInfo.put("isVerified", seller.getIsVerified());
        
        // 统计卖家商品数量
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", seller.getId());
        queryWrapper.eq("status", "selling");
        Long productCount = productMapper.selectCount(queryWrapper);
        sellerInfo.put("productCount", productCount);
        
        // 模拟评分
        sellerInfo.put("rating", 4.8);
        
        return sellerInfo;
    }
}
