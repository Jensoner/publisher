package com.end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.end.dto.OrderCreateRequest;
import com.end.entity.Address;
import com.end.entity.Order;
import com.end.entity.Product;
import com.end.mapper.AddressMapper;
import com.end.mapper.OrderMapper;
import com.end.mapper.ProductMapper;
import com.end.service.OrderService;
import com.end.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    
    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final AddressMapper addressMapper;
    
    @Override
    public Object createOrder(OrderCreateRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        // 检查商品
        Product product = productMapper.selectById(request.getProductId());
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        
        if (!"selling".equals(product.getStatus())) {
            throw new RuntimeException("商品已下架");
        }
        
        if (product.getUserId().equals(userId)) {
            throw new RuntimeException("不能购买自己的商品");
        }
        
        // 检查地址
        Address address = addressMapper.selectById(request.getAddressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("收货地址不存在");
        }
        
        // 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setBuyerId(userId);
        order.setSellerId(product.getUserId());
        order.setProductId(product.getId());
        order.setPrice(product.getPrice());
        order.setShippingFee(Boolean.TRUE.equals(product.getFreeShipping()) ? BigDecimal.ZERO : new BigDecimal("10.00"));
        order.setTotalAmount(order.getPrice().add(order.getShippingFee()));
        order.setStatus("pending");
        order.setShippingAddress(address.getProvince()+address.getCity()+address.getDistrict()+address.getDetailAddress());
        order.setRemark(request.getRemark());
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        orderMapper.insert(order);
        
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.getId());
        result.put("orderNo", order.getOrderNo());
        result.put("totalAmount", order.getTotalAmount());
        
        return result;
    }
    
    @Override
    public Object getOrderList(Integer page, Integer size, String status) {
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        Page<Order> pageObj = new Page<>(page, size);
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("buyer_id", userId);
        
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("create_time");
        
        IPage<Order> result = orderMapper.selectPage(pageObj, queryWrapper);
        
        List<Object> orders = result.getRecords().stream()
                .map(this::buildOrderInfo)
                .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("list", orders);
        response.put("total", result.getTotal());
        response.put("pages", result.getPages());
        response.put("current", result.getCurrent());
        response.put("size", result.getSize());
        
        return response;
    }
    
    @Override
    public Object getOrderDetail(Long id) {
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new RuntimeException("无权查看此订单");
        }
        
        return buildOrderDetailInfo(order);
    }
    
    @Override
    public void payOrder(Long id) {
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getBuyerId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!"pending".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确");
        }
        
        // 模拟支付成功
        order.setStatus("paid");
        order.setPaymentMethod("wechat");
        order.setPaymentTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        orderMapper.updateById(order);
    }
    
    @Override
    public void cancelOrder(Long id) {
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getBuyerId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!"pending".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确，无法取消");
        }
        
        order.setStatus("cancelled");
        order.setUpdateTime(LocalDateTime.now());
        
        orderMapper.updateById(order);
    }
    
    @Override
    public void confirmOrder(Long id) {
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getBuyerId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!"shipped".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确");
        }
        
        order.setStatus("completed");
        order.setReceiveTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        orderMapper.updateById(order);
    }
    
    @Override
    public void shipOrder(Long id, String trackingNumber) {
        Long userId = SecurityUtil.getCurrentUserIdRequired();
        
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getSellerId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!"paid".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确");
        }
        
        order.setStatus("shipped");
        order.setTrackingNumber(trackingNumber);
        order.setShippingTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        orderMapper.updateById(order);
    }
    
    private String generateOrderNo() {
        return "O" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + 
               String.format("%04d", (int)(Math.random() * 10000));
    }
    
    private Object buildOrderInfo(Order order) {
        Map<String, Object> orderInfo = new HashMap<>();
        orderInfo.put("id", order.getId());
        orderInfo.put("orderNo", order.getOrderNo());
        orderInfo.put("status", order.getStatus());
        orderInfo.put("price", order.getPrice());
        orderInfo.put("totalAmount", order.getTotalAmount());
        orderInfo.put("createTime", order.getCreateTime());
        orderInfo.put("paymentTime", order.getPaymentTime());
        orderInfo.put("shippingTime", order.getShippingTime());
        orderInfo.put("receiveTime", order.getReceiveTime());
        
        // 获取商品信息
        Product product = productMapper.selectById(order.getProductId());
        if (product != null) {
            Map<String, Object> productInfo = new HashMap<>();
            productInfo.put("id", product.getId());
            productInfo.put("title", product.getTitle());
            productInfo.put("images", product.getImages());
            productInfo.put("price", product.getPrice());
            orderInfo.put("product", productInfo);
        }
        
        return orderInfo;
    }
    
    private Object buildOrderDetailInfo(Order order) {
        Map<String, Object> orderInfo = new HashMap<>();
        orderInfo.put("id", order.getId());
        orderInfo.put("orderNo", order.getOrderNo());
        orderInfo.put("status", order.getStatus());
        orderInfo.put("price", order.getPrice());
        orderInfo.put("shippingFee", order.getShippingFee());
        orderInfo.put("totalAmount", order.getTotalAmount());
        orderInfo.put("paymentMethod", order.getPaymentMethod());
        orderInfo.put("trackingNumber", order.getTrackingNumber());
        orderInfo.put("shippingAddress", order.getShippingAddress());
        orderInfo.put("remark", order.getRemark());
        orderInfo.put("createTime", order.getCreateTime());
        orderInfo.put("paymentTime", order.getPaymentTime());
        orderInfo.put("shippingTime", order.getShippingTime());
        orderInfo.put("receiveTime", order.getReceiveTime());
        
        // 获取商品信息
        Product product = productMapper.selectById(order.getProductId());
        if (product != null) {
            Map<String, Object> productInfo = new HashMap<>();
            productInfo.put("id", product.getId());
            productInfo.put("title", product.getTitle());
            productInfo.put("images", product.getImages());
            productInfo.put("price", product.getPrice());
            orderInfo.put("product", productInfo);
        }
        
        return orderInfo;
    }
}
