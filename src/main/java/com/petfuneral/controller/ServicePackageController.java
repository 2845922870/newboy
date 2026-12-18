package com.petfuneral.controller;

import com.petfuneral.common.Result;
import com.petfuneral.entity.ServicePackage;
import com.petfuneral.service.ServicePackageService;
import com.petfuneral.vo.PackageDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 套餐接口（用户端浏览 + 管理端管理）
 */
@Tag(name = "套餐接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ServicePackageController {

    private final ServicePackageService servicePackageService;

    // ============ 用户端 ============

    @Operation(summary = "套餐列表")
    @GetMapping("/packages")
    public Result<List<ServicePackage>> list(
            @RequestParam(required = false) Long serviceId) {
        if (serviceId != null) {
            return Result.success(servicePackageService.listByServiceId(serviceId));
        }
        return Result.success(servicePackageService.list());
    }

    @Operation(summary = "套餐详情")
    @GetMapping("/packages/{id}")
    public Result<PackageDetailVO> detail(@PathVariable Long id) {
        return Result.success(servicePackageService.detail(id));
    }

    // ============ 管理端 ============

    @Operation(summary = "管理端-套餐分页")
    @GetMapping("/admin/packages")
    public Result<?> adminPage(@RequestParam(defaultValue = "1") long current,
                               @RequestParam(defaultValue = "10") long size,
                               @RequestParam(required = false) String keyword,
                               @RequestParam(required = false) Long categoryId,
                               @RequestParam(required = false) Integer status) {
        return Result.success(servicePackageService.adminPage(current, size, keyword, categoryId, status));
    }

    @Operation(summary = "管理端-新增套餐")
    @PostMapping("/admin/packages")
    public Result<Void> add(@RequestBody ServicePackage pkg) {
        servicePackageService.add(pkg);
        return Result.success();
    }

    @Operation(summary = "管理端-修改套餐")
    @PutMapping("/admin/packages/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ServicePackage pkg) {
        pkg.setId(id);
        servicePackageService.update(pkg);
        return Result.success();
    }

    @Operation(summary = "管理端-删除套餐")
    @DeleteMapping("/admin/packages/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        servicePackageService.delete(id);
        return Result.success();
    }

    @Operation(summary = "管理端-套餐详情")
    @GetMapping("/admin/packages/{id}")
    public Result<PackageDetailVO> adminDetail(@PathVariable Long id) {
        return Result.success(servicePackageService.detail(id));
    }

    @Operation(summary = "管理端-上下架切换")
    @PutMapping("/admin/packages/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody java.util.Map<String, Integer> body) {
        Integer status = body.get("status");
        if (status == null) {
            return Result.error("status 不能为空");
        }
        servicePackageService.updateStatus(id, status);
        return Result.success();
    }
}
