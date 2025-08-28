package com.end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.end.dto.AddressRequest;
import com.end.dto.UserAuthRequest;
import com.end.dto.UserInfoUpdateRequest;
import com.end.entity.*;
import com.end.mapper.*;
import com.end.service.UserService;
import com.end.util.SecurityUtil;
import com.end.util.TokenUtil;
import com.end.vo.StatsVO;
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
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserMapper userMapper;
    private final UserCollectMapper userCollectMapper;
    private final AddressMapper addressMapper;
    private final RealNameAuthMapper realNameAuthMapper;
    private final TokenUtil tokenUtil;
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;

    @Override
    public Object getCurrentUserInfo() {
        // 从上下文获取用户ID
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        // 查询用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        return buildUserInfo(user);
    }
    
    @Override
    public Object getUserInfo(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        return buildPublicUserInfo(user);
    }

    @Override
    public void updateUserInfo(UserInfoUpdateRequest request) {
        // 从上下文获取用户ID
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 更新用户信息
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (request.getSignature() != null) {
            user.setSignature(request.getSignature());
        }
        if (request.getPhone() != null) {
            // 检查手机号是否已被其他用户使用
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("phone", request.getPhone());
            queryWrapper.ne("id", userId);
            User existingUser = userMapper.selectOne(queryWrapper);
            if (existingUser != null) {
                throw new RuntimeException("该手机号已被其他用户使用");
            }
            user.setPhone(request.getPhone());
        }
        
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
    
    @Override
    public void realNameAuth(UserAuthRequest request) {
        // 从上下文获取用户ID
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        // 检查是否已经认证
        QueryWrapper<RealNameAuth> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        RealNameAuth existingAuth = realNameAuthMapper.selectOne(queryWrapper);
        
        if (existingAuth != null && "approved".equals(existingAuth.getStatus())) {
            throw new RuntimeException("您已完成实名认证");
        }
        
        if (existingAuth != null && "pending".equals(existingAuth.getStatus())) {
            throw new RuntimeException("您的认证申请正在审核中，请耐心等待");
        }
        
        // 创建或更新认证记录
        RealNameAuth auth = existingAuth != null ? existingAuth : new RealNameAuth();
        auth.setUserId(userId);
        auth.setRealName(request.getRealName());
        auth.setIdCard(request.getIdCard());
        auth.setFrontImage(request.getFrontImage());
        auth.setBackImage(request.getBackImage());
        auth.setStatus("pending");
        auth.setRejectReason(null);
        
        if (existingAuth != null) {
            auth.setUpdateTime(LocalDateTime.now());
            realNameAuthMapper.updateById(auth);
        } else {
            auth.setCreateTime(LocalDateTime.now());
            auth.setUpdateTime(LocalDateTime.now());
            realNameAuthMapper.insert(auth);
        }
        
        // 更新用户表中的认证信息
        User user = userMapper.selectById(userId);
        user.setRealName(request.getRealName());
        user.setIdCard(request.getIdCard());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
    
    @Override
    public Object getCollectList(Integer page, Integer size) {
        // 从上下文获取用户ID
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        Page<UserCollect> pageObj = new Page<>(page, size);
        QueryWrapper<UserCollect> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("create_time");
        
        IPage<UserCollect> result = userCollectMapper.selectPage(pageObj, queryWrapper);
        
        List<Object> collectList = result.getRecords().stream()
                .map(this::buildCollectInfo)
                .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("list", collectList);
        response.put("total", result.getTotal());
        response.put("pages", result.getPages());
        response.put("current", result.getCurrent());
        response.put("size", result.getSize());
        
        return response;
    }
    
    @Override
    public Object getAddressList() {
        // 从上下文获取用户ID
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        QueryWrapper<Address> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("is_default", "create_time");
        
        List<Address> addresses = addressMapper.selectList(queryWrapper);
        
        return addresses.stream()
                .map(this::buildAddressInfo)
                .collect(Collectors.toList());
    }
    
    @Override
    public void addAddress(AddressRequest request) {
        // 从上下文获取用户ID
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        // 如果设为默认地址，先取消其他默认地址
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            clearDefaultAddress(userId);
        }
        
        Address address = new Address();
        BeanUtils.copyProperties(request, address);
        address.setUserId(userId);
        address.setCreateTime(LocalDateTime.now());
        address.setUpdateTime(LocalDateTime.now());
        
        addressMapper.insert(address);
    }
    
    @Override
    public void updateAddress(Long id, AddressRequest request) {
        // 从上下文获取用户ID
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在");
        }
        
        // 如果设为默认地址，先取消其他默认地址
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            clearDefaultAddress(userId);
        }
        
        BeanUtils.copyProperties(request, address);
        address.setUpdateTime(LocalDateTime.now());
        
        addressMapper.updateById(address);
    }
    
    @Override
    public void deleteAddress(Long id) {
        // 从上下文获取用户ID
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在");
        }
        
        addressMapper.deleteById(id);
    }
    
    @Override
    public void setDefaultAddress(Long id) {
        // 从上下文获取用户ID
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在");
        }
        
        // 先取消其他默认地址
        clearDefaultAddress(userId);
        
        // 设为默认地址
        address.setIsDefault(true);
        address.setUpdateTime(LocalDateTime.now());
        addressMapper.updateById(address);
    }
    
    private void clearDefaultAddress(Long userId) {
        QueryWrapper<Address> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("is_default", true);
        
        List<Address> defaultAddresses = addressMapper.selectList(queryWrapper);
        for (Address addr : defaultAddresses) {
            addr.setIsDefault(false);
            addr.setUpdateTime(LocalDateTime.now());
            addressMapper.updateById(addr);
        }
    }
    
    private Object buildUserInfo(User user) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("phone", user.getPhone());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("avatar", user.getAvatar());
        userInfo.put("gender", user.getGender());
        userInfo.put("signature", user.getSignature());
        userInfo.put("isVerified", user.getIsVerified());
        userInfo.put("realName", user.getRealName());
        userInfo.put("idCard", user.getIdCard());
        userInfo.put("status", user.getStatus());
        userInfo.put("createTime", user.getCreateTime());
        userInfo.put("lastLoginTime", user.getLastLoginTime());
        
        return userInfo;
    }
    
    private Object buildPublicUserInfo(User user) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("avatar", user.getAvatar());
        userInfo.put("gender", user.getGender());
        userInfo.put("signature", user.getSignature());
        userInfo.put("isVerified", user.getIsVerified());
        
        return userInfo;
    }
    
    private Object buildCollectInfo(UserCollect collect) {
        Map<String, Object> collectInfo = new HashMap<>();
        collectInfo.put("id", collect.getId());
        collectInfo.put("productId", collect.getProductId());
        collectInfo.put("createTime", collect.getCreateTime());
        
        // 这里应该关联查询商品信息，简化处理
        Map<String, Object> productInfo = new HashMap<>();
        productInfo.put("id", collect.getProductId());
        productInfo.put("title", "商品标题");
        productInfo.put("price", 100.00);
        productInfo.put("images", List.of("https://example.com/image.jpg"));
        collectInfo.put("product", productInfo);
        
        return collectInfo;
    }
    
    private Object buildAddressInfo(Address address) {
        Map<String, Object> addressInfo = new HashMap<>();
        addressInfo.put("id", address.getId());
        addressInfo.put("receiverName", address.getReceiverName());
        addressInfo.put("receiverPhone", address.getReceiverPhone());
        addressInfo.put("province", address.getProvince());
        addressInfo.put("city", address.getCity());
        addressInfo.put("district", address.getDistrict());
        addressInfo.put("detailAddress", address.getDetailAddress());
        addressInfo.put("isDefault", address.getIsDefault());
        addressInfo.put("createTime", address.getCreateTime());
        
        return addressInfo;
    }
    @Override
    public Address getAddressDetail(Long id) {
        return addressMapper.selectById(id);
    }
    @Override
    public StatsVO getUserStats() {
        return getStats(tokenUtil.getUserIdFromRequest());
    }

    @Override
    public StatsVO getSellerStats(Long id) {
        return getStats(id);
    }
    public StatsVO getStats(Long id) {
        // 获取用户统计信息
        StatsVO statsVO = new StatsVO();
        // 获取用户发布的商品数量
        QueryWrapper<Product> productQueryWrapper = new QueryWrapper<>();
        productQueryWrapper.eq("user_id", id);
        productQueryWrapper.eq("status", "selling");
        statsVO.setPublished(productMapper.selectCount(productQueryWrapper));
        // 获取用户已售商品数量
        QueryWrapper<Order> soldQueryWrapper = new QueryWrapper<>();
        soldQueryWrapper.eq("seller_id", id);
        soldQueryWrapper.eq("status", "completed");
        statsVO.setSold(orderMapper.selectCount(soldQueryWrapper));
        // 获取用户已购商品数量
        QueryWrapper<Order> boughtQueryWrapper = new QueryWrapper<>();
        boughtQueryWrapper.eq("buyer_id", id);
        boughtQueryWrapper.eq("status", "completed");
        statsVO.setBought(orderMapper.selectCount(boughtQueryWrapper));
        // 获取用户待评价商品数量
        QueryWrapper<Order> pendingReviewQueryWrapper = new QueryWrapper<>();
        pendingReviewQueryWrapper.eq("buyer_id", id);
        pendingReviewQueryWrapper.eq("status", "completed");
        pendingReviewQueryWrapper.eq("pending",0);
        statsVO.setPendingReview(orderMapper.selectCount(pendingReviewQueryWrapper));
        return statsVO;
    }
}
