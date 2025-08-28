package com.end.service;

import com.end.dto.AddressRequest;
import com.end.dto.UserAuthRequest;
import com.end.dto.UserInfoUpdateRequest;
import com.end.entity.Address;
import com.end.vo.StatsVO;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 获取当前用户信息
     */
    Object getCurrentUserInfo();
    
    /**
     * 获取指定用户信息
     */
    Object getUserInfo(Long id);
    
    /**
     * 更新用户信息
     */
    void updateUserInfo(UserInfoUpdateRequest request);
    
    /**
     * 实名认证
     */
    void realNameAuth(UserAuthRequest request);
    
    /**
     * 获取收藏列表
     */
    Object getCollectList(Integer page, Integer size);
    
    /**
     * 获取地址列表
     */
    Object getAddressList();
    
    /**
     * 添加地址
     */
    void addAddress(AddressRequest request);
    
    /**
     * 更新地址
     */
    void updateAddress(Long id, AddressRequest request);
    
    /**
     * 删除地址
     */
    void deleteAddress(Long id);
    
    /**
     * 设为默认地址
     */
    void setDefaultAddress(Long id);
    /**
     * 获取地址详情
     */
    Address getAddressDetail(Long id);
    /**
     * 获取用户统计信息
     */
    StatsVO getUserStats();
    /**
     * 获取卖家统计信息
     */
    StatsVO getSellerStats(Long id);
}
