package com.petfuneral.controller;

import com.petfuneral.common.Result;
import com.petfuneral.dto.ReviewDTO;
import com.petfuneral.service.ServiceReviewService;
import com.petfuneral.vo.ServiceReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 服务评价接口
 */
@Tag(name = "服务评价接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ServiceReviewController {

    private final ServiceReviewService serviceReviewService;

    @Operation(summary = "提交评价")
    @PostMapping("/reviews")
    public Result<Void> add(@Valid @RequestBody ReviewDTO dto) {
        serviceReviewService.add(dto);
        return Result.success();
    }

    @Operation(summary = "查询订单评价")
    @GetMapping("/reviews/order/{orderId}")
    public Result<ServiceReviewVO> getByOrderId(@PathVariable Long orderId) {
        return Result.success(serviceReviewService.getByOrderId(orderId));
    }

    @Operation(summary = "查询服务评价列表")
    @GetMapping("/reviews/service/{serviceId}")
    public Result<List<ServiceReviewVO>> listByServiceId(@PathVariable Long serviceId) {
        return Result.success(serviceReviewService.listByServiceId(serviceId));
    }
}
