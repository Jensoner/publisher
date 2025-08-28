package com.end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.end.dto.BannerQueryRequest;
import com.end.dto.BannerRequest;
import com.end.entity.Banner;
import com.end.mapper.BannerMapper;
import com.end.service.BannerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Banner服务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BannerServiceImpl implements BannerService {
    
    private final BannerMapper bannerMapper;
    
    @Override
    public Long createBanner(BannerRequest request) {
        Banner banner = new Banner();
        BeanUtils.copyProperties(request, banner);
        banner.setCreateTime(LocalDateTime.now());
        banner.setUpdateTime(LocalDateTime.now());
        
        bannerMapper.insert(banner);
        
        log.info("创建Banner成功，ID: {}", banner.getId());
        return banner.getId();
    }
    
    @Override
    public void updateBanner(Long id, BannerRequest request) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new RuntimeException("Banner不存在");
        }
        
        BeanUtils.copyProperties(request, banner);
        banner.setUpdateTime(LocalDateTime.now());
        
        bannerMapper.updateById(banner);
        
        log.info("更新Banner成功，ID: {}", id);
    }
    
    @Override
    public void deleteBanner(Long id) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new RuntimeException("Banner不存在");
        }
        
        bannerMapper.deleteById(id);
        
        log.info("删除Banner成功，ID: {}", id);
    }
    
    @Override
    public Object getBannerDetail(Long id) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new RuntimeException("Banner不存在");
        }
        
        return buildBannerInfo(banner);
    }
    
    @Override
    public Object getBannerList(BannerQueryRequest request) {
        Page<Banner> page = new Page<>(request.getPage(), request.getSize());
        QueryWrapper<Banner> queryWrapper = new QueryWrapper<>();
        
        // 标题模糊查询
        if (request.getTitle() != null && !request.getTitle().trim().isEmpty()) {
            queryWrapper.like("title", request.getTitle().trim());
        }
        
        // 状态筛选
        if (request.getStatus() != null) {
            queryWrapper.eq("status", request.getStatus());
        }
        
        // 链接类型筛选
        if (request.getLinkType() != null && !request.getLinkType().trim().isEmpty()) {
            queryWrapper.eq("link_type", request.getLinkType());
        }
        
        // 排序
        if ("desc".equals(request.getSortOrder())) {
            queryWrapper.orderByDesc(request.getSortField());
        } else {
            queryWrapper.orderByAsc(request.getSortField());
        }
        
        IPage<Banner> result = bannerMapper.selectPage(page, queryWrapper);
        
        List<Object> banners = result.getRecords().stream()
                .map(this::buildBannerInfo)
                .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("list", banners);
        response.put("total", result.getTotal());
        response.put("pages", result.getPages());
        response.put("current", result.getCurrent());
        response.put("size", result.getSize());
        
        return response;
    }
    
    @Override
    public List<Object> getActiveBanners() {
        QueryWrapper<Banner> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        
        // 检查时间范围
        LocalDateTime now = LocalDateTime.now();
        queryWrapper.and(wrapper -> 
            wrapper.isNull("start_time")
                   .or(w -> w.le("start_time", now))
        );
        queryWrapper.and(wrapper -> 
            wrapper.isNull("end_time")
                   .or(w -> w.ge("end_time", now))
        );
        
        queryWrapper.orderByAsc("sort_order", "create_time");
        
        List<Banner> banners = bannerMapper.selectList(queryWrapper);
        
        return banners.stream()
                .map(this::buildBannerInfo)
                .collect(Collectors.toList());
    }
    
    @Override
    public void updateBannerStatus(Long id, Integer status) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new RuntimeException("Banner不存在");
        }
        
        banner.setStatus(status);
        banner.setUpdateTime(LocalDateTime.now());
        
        bannerMapper.updateById(banner);
        
        log.info("更新Banner状态成功，ID: {}, 状态: {}", id, status);
    }
    
    @Override
    public void updateBannerSort(Long id, Integer sortOrder) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new RuntimeException("Banner不存在");
        }
        
        banner.setSortOrder(sortOrder);
        banner.setUpdateTime(LocalDateTime.now());
        
        bannerMapper.updateById(banner);
        
        log.info("更新Banner排序成功，ID: {}, 排序: {}", id, sortOrder);
    }
    
    /**
     * 构建Banner信息
     */
    private Object buildBannerInfo(Banner banner) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", banner.getId());
        info.put("title", banner.getTitle());
        info.put("imageUrl", banner.getImageUrl());
        info.put("linkUrl", banner.getLinkUrl());
        info.put("linkType", banner.getLinkType());
        info.put("targetId", banner.getTargetId());
        info.put("description", banner.getDescription());
        info.put("sortOrder", banner.getSortOrder());
        info.put("status", banner.getStatus());
        info.put("startTime", banner.getStartTime());
        info.put("endTime", banner.getEndTime());
        info.put("createTime", banner.getCreateTime());
        info.put("updateTime", banner.getUpdateTime());
        
        return info;
    }
}
