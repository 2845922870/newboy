package com.petfuneral.controller;

import com.petfuneral.common.Result;
import com.petfuneral.dto.OrderCreateDTO;
import com.petfuneral.service.OrderService;
import com.petfuneral.vo.OrderDetailVO;
import com.petfuneral.vo.OrderListVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 订单接口
 */
@Tag(name = "订单接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // ============ 用户端 ============

    @Operation(summary = "创建订单")
    @PostMapping("/orders")
    public Result<Long> create(@Valid @RequestBody OrderCreateDTO dto) {
        return Result.success(orderService.createOrder(dto));
    }

    @Operation(summary = "我的订单列表")
    @GetMapping("/orders/my")
    public Result<List<OrderListVO>> myOrders() {
        return Result.success(orderService.myOrders());
    }

    @Operation(summary = "订单详情")
    @GetMapping("/orders/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Long id) {
        return Result.success(orderService.detail(id));
    }

    @Operation(summary = "订单支付（模拟）")
    @PostMapping("/orders/{id}/pay")
    public Result<Void> pay(@PathVariable Long id, @RequestParam(required = false) Integer payType) {
        orderService.pay(id, payType);
        return Result.success();
    }

    @Operation(summary = "用户取消订单")
    @PutMapping("/orders/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancelMyOrder(id);
        return Result.success();
    }

    // ============ 管理端 ============

    @Operation(summary = "管理端-订单分页")
    @GetMapping("/admin/orders")
    public Result<?> adminPage(@RequestParam(defaultValue = "1") long current,
                               @RequestParam(defaultValue = "10") long size,
                               @RequestParam(required = false) Integer orderStatus,
                               @RequestParam(required = false) String keyword) {
        return Result.success(orderService.adminPage(current, size, orderStatus, keyword));
    }

    @Operation(summary = "管理端-更新订单状态")
    @PutMapping("/admin/orders/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        orderService.updateStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "管理端-分配/安排订单服务")
    @PutMapping("/admin/orders/{id}/assign")
    public Result<Void> assign(@PathVariable Long id,
                              @RequestParam(required = false) String serviceTime,
                              @RequestParam(required = false) String serviceAddress) {
        orderService.assign(id, serviceTime, serviceAddress);
        return Result.success();
    }
}
