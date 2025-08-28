package com.end.service;

import com.end.dto.BannerQueryRequest;
import com.end.dto.BannerRequest;

import java.util.List;

/**
 * Banner服务接口
 */
public interface BannerService {
    
    /**
     * 创建Banner
     */
    Long createBanner(BannerRequest request);
    
    /**
     * 更新Banner
     */
    void updateBanner(Long id, BannerRequest request);
    
    /**
     * 删除Banner
     */
    void deleteBanner(Long id);
    
    /**
     * 获取Banner详情
     */
    Object getBannerDetail(Long id);
    
    /**
     * 获取Banner列表（管理端）
     */
    Object getBannerList(BannerQueryRequest request);
    
    /**
     * 获取有效的Banner列表（前端展示）
     */
    List<Object> getActiveBanners();
    
    /**
     * 更新Banner状态
     */
    void updateBannerStatus(Long id, Integer status);
    
    /**
     * 更新Banner排序
     */
    void updateBannerSort(Long id, Integer sortOrder);
}
