package com.petfuneral.controller;

import com.petfuneral.common.Result;
import com.petfuneral.dto.CategoryDTO;
import com.petfuneral.dto.ServiceItemDTO;
import com.petfuneral.entity.ServiceCategory;
import com.petfuneral.entity.ServiceItem;
import com.petfuneral.service.ServiceCategoryService;
import com.petfuneral.service.ServiceItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 服务接口（用户端浏览 + 管理端管理）
 */
@Tag(name = "服务接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ServiceController {

    private final ServiceItemService serviceItemService;
    private final ServiceCategoryService serviceCategoryService;

    // ============ 用户端 ============

    @Operation(summary = "服务项目列表")
    @GetMapping("/services")
    public Result<List<ServiceItem>> list(@RequestParam(required = false) Long categoryId) {
        return Result.success(serviceItemService.list(categoryId));
    }

    @Operation(summary = "服务项目详情")
    @GetMapping("/services/{id}")
    public Result<ServiceItem> detail(@PathVariable Long id) {
        return Result.success(serviceItemService.detail(id));
    }

    @Operation(summary = "服务分类列表")
    @GetMapping("/service-categories")
    public Result<List<ServiceCategory>> categories() {
        return Result.success(serviceCategoryService.list());
    }

    // ============ 管理端 ============

    @Operation(summary = "管理端-服务分页")
    @GetMapping("/admin/services")
    public Result<?> adminPage(@RequestParam(defaultValue = "1") long current,
                               @RequestParam(defaultValue = "10") long size,
                               @RequestParam(required = false) String keyword,
                               @RequestParam(required = false) Long categoryId,
                               @RequestParam(required = false) Integer status) {
        return Result.success(serviceItemService.adminPage(current, size, keyword, categoryId, status));
    }

    @Operation(summary = "管理端-新增服务")
    @PostMapping("/admin/services")
    public Result<Void> add(@RequestBody ServiceItemDTO dto) {
        serviceItemService.add(dto);
        return Result.success();
    }

    @Operation(summary = "管理端-修改服务")
    @PutMapping("/admin/services/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ServiceItemDTO dto) {
        dto.setId(id);
        serviceItemService.update(dto);
        return Result.success();
    }

    @Operation(summary = "管理端-删除服务")
    @DeleteMapping("/admin/services/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        serviceItemService.delete(id);
        return Result.success();
    }

    @Operation(summary = "管理端-上下架")
    @PutMapping("/admin/services/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        serviceItemService.updateStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "管理端-分类列表")
    @GetMapping("/admin/service-categories")
    public Result<List<ServiceCategory>> adminCategories() {
        return Result.success(serviceCategoryService.list());
    }

    @Operation(summary = "管理端-新增分类")
    @PostMapping("/admin/service-categories")
    public Result<Void> addCategory(@RequestBody CategoryDTO dto) {
        serviceCategoryService.add(dto);
        return Result.success();
    }

    @Operation(summary = "管理端-修改分类")
    @PutMapping("/admin/service-categories/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody CategoryDTO dto) {
        dto.setId(id);
        serviceCategoryService.update(dto);
        return Result.success();
    }

    @Operation(summary = "管理端-删除分类")
    @DeleteMapping("/admin/service-categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        serviceCategoryService.delete(id);
        return Result.success();
    }
}
