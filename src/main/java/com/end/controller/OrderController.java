package com.end.controller;

import com.end.annotation.RequireAuth;
import com.end.common.Result;
import com.end.dto.OrderCreateRequest;
import com.end.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 订单控制器
 */
@Tag(name = "订单管理", description = "订单相关接口")
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
@Validated
@RequireAuth
public class OrderController {
    
    private final OrderService orderService;
    
    @Operation(summary = "创建订单")
    @PostMapping("/create")
    public Result<?> createOrder(@Valid @RequestBody OrderCreateRequest request) {
        return Result.success("订单创建成功", orderService.createOrder(request));
    }
    
    @Operation(summary = "订单列表")
    @GetMapping("/list")
    public Result<?> getOrderList(@RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "10") Integer size,
                                 @RequestParam(required = false) String status) {
        return Result.success(orderService.getOrderList(page, size, status));
    }
    
    @Operation(summary = "订单详情")
    @GetMapping("/detail/{id}")
    public Result<?> getOrderDetail(@PathVariable Long id) {
        return Result.success(orderService.getOrderDetail(id));
    }
    
    @Operation(summary = "支付订单")
    @PostMapping("/pay/{id}")
    public Result<String> payOrder(@PathVariable Long id) {
        orderService.payOrder(id);
        return Result.success("支付成功");
    }
    
    @Operation(summary = "取消订单")
    @PostMapping("/cancel/{id}")
    public Result<String> cancelOrder(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return Result.success("订单已取消");
    }
    
    @Operation(summary = "确认收货")
    @PostMapping("/confirm/{id}")
    public Result<String> confirmOrder(@PathVariable Long id) {
        orderService.confirmOrder(id);
        return Result.success("确认收货成功");
    }
    
    @Operation(summary = "发货")
    @PostMapping("/ship/{id}")
    public Result<String> shipOrder(@PathVariable Long id, @RequestParam String trackingNumber) {
        orderService.shipOrder(id, trackingNumber);
        return Result.success("发货成功");
    }
}
