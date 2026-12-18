package com.petfuneral.controller;

import com.petfuneral.common.Result;
import com.petfuneral.dto.AppointmentDTO;
import com.petfuneral.service.AppointmentService;
import com.petfuneral.vo.AppointmentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 预约接口
 */
@Tag(name = "预约接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    // ============ 用户端 ============

    @Operation(summary = "创建预约")
    @PostMapping("/appointments")
    public Result<Void> create(@Valid @RequestBody AppointmentDTO dto) {
        appointmentService.create(dto);
        return Result.success();
    }

    @Operation(summary = "我的预约列表")
    @GetMapping("/appointments/my")
    public Result<List<AppointmentVO>> myAppointments() {
        return Result.success(appointmentService.myAppointments());
    }

    @Operation(summary = "取消预约")
    @PutMapping("/appointments/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        appointmentService.cancel(id);
        return Result.success();
    }

    // ============ 管理端 ============

    @Operation(summary = "管理端-预约分页")
    @GetMapping("/admin/appointments")
    public Result<?> adminPage(@RequestParam(defaultValue = "1") long current,
                               @RequestParam(defaultValue = "10") long size,
                               @RequestParam(required = false) Integer status,
                               @RequestParam(required = false) String keyword) {
        return Result.success(appointmentService.adminPage(current, size, status, keyword));
    }

    @Operation(summary = "管理端-确认预约")
    @PutMapping("/admin/appointments/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        appointmentService.confirm(id);
        return Result.success();
    }

    @Operation(summary = "管理端-完成预约")
    @PutMapping("/admin/appointments/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        appointmentService.complete(id);
        return Result.success();
    }

    @Operation(summary = "管理端-取消预约")
    @PutMapping("/admin/appointments/{id}/cancel")
    public Result<Void> adminCancel(@PathVariable Long id) {
        appointmentService.adminCancel(id);
        return Result.success();
    }
}
