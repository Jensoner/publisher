package com.end.service;

import com.end.dto.OrderCreateRequest;

/**
 * 订单服务接口
 */
public interface OrderService {
    
    /**
     * 创建订单
     */
    Object createOrder(OrderCreateRequest request);
    
    /**
     * 获取订单列表
     */
    Object getOrderList(Integer page, Integer size, String status);
    
    /**
     * 获取订单详情
     */
    Object getOrderDetail(Long id);
    
    /**
     * 支付订单
     */
    void payOrder(Long id);
    
    /**
     * 取消订单
     */
    void cancelOrder(Long id);
    
    /**
     * 确认收货
     */
    void confirmOrder(Long id);
    
    /**
     * 发货
     */
    void shipOrder(Long id, String trackingNumber);
}
