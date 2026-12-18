package com.petfuneral.controller.admin;

import com.petfuneral.common.Result;
import com.petfuneral.service.StatisticsService;
import com.petfuneral.vo.StatisticsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 管理端统计接口
 */
@Tag(name = "管理端-统计接口")
@RestController
@RequestMapping("/api/admin/statistics")
@RequiredArgsConstructor
public class AdminStatisticsController {

    private final StatisticsService statisticsService;

    @Operation(summary = "概览统计（总用户/订单/收入等）")
    @GetMapping("/overview")
    public Result<StatisticsVO.Overview> overview() {
        return Result.success(statisticsService.overview());
    }

    @Operation(summary = "按日期统计订单数")
    @GetMapping("/orders")
    public Result<List<StatisticsVO.DateCount>> orders(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(statisticsService.orders(startDate, endDate));
    }

    @Operation(summary = "按日期统计收入")
    @GetMapping("/revenue")
    public Result<List<StatisticsVO.DateAmount>> revenue(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(statisticsService.revenue(startDate, endDate));
    }
}
