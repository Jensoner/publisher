package com.end.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("order_info")
public class Order {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField("order_no")
    private String orderNo;
    
    @TableField("buyer_id")
    private Long buyerId;
    
    @TableField("seller_id")
    private Long sellerId;
    
    @TableField("product_id")
    private Long productId;
    
    @TableField("price")
    private BigDecimal price;
    
    @TableField("shipping_fee")
    private BigDecimal shippingFee;
    
    @TableField("total_amount")
    private BigDecimal totalAmount;
    
    @TableField("status")
    private String status;
    
    @TableField("payment_method")
    private String paymentMethod;
    
    @TableField("payment_time")
    private LocalDateTime paymentTime;
    
    @TableField("shipping_time")
    private LocalDateTime shippingTime;
    
    @TableField("receive_time")
    private LocalDateTime receiveTime;
    
    @TableField("tracking_number")
    private String trackingNumber;
    
    @TableField("shipping_address")
    private String shippingAddress;
    
    @TableField("remark")
    private String remark;
    
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    @TableField("deleted")
    private Boolean deleted;

    @TableField("pending")
    private int pending;
}
