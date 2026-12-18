package com.petfuneral.controller;

import com.petfuneral.common.Result;
import com.petfuneral.dto.PetDTO;
import com.petfuneral.entity.Pet;
import com.petfuneral.service.PetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 宠物接口
 */
@Tag(name = "宠物接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;

    @Operation(summary = "当前用户宠物列表")
    @GetMapping("/pets")
    public Result<List<Pet>> myPets() {
        return Result.success(petService.myPets());
    }

    @Operation(summary = "宠物详情")
    @GetMapping("/pets/{id}")
    public Result<Pet> detail(@PathVariable Long id) {
        return Result.success(petService.detail(id));
    }

    @Operation(summary = "新增宠物")
    @PostMapping("/pets")
    public Result<Void> add(@Valid @RequestBody PetDTO dto) {
        petService.add(dto);
        return Result.success();
    }

    @Operation(summary = "修改宠物")
    @PutMapping("/pets/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody PetDTO dto) {
        dto.setId(id);
        petService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除宠物")
    @DeleteMapping("/pets/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        petService.delete(id);
        return Result.success();
    }

    // ============ 管理端 ============

    @Operation(summary = "管理端-宠物分页")
    @GetMapping("/admin/pets")
    public Result<?> adminPage(@RequestParam(defaultValue = "1") long current,
                               @RequestParam(defaultValue = "10") long size,
                               @RequestParam(required = false) String keyword,
                               @RequestParam(required = false) Long userId) {
        return Result.success(petService.adminPage(current, size, keyword, userId));
    }

    @Operation(summary = "管理端-修改宠物")
    @PutMapping("/admin/pets/{id}")
    public Result<Void> adminUpdate(@PathVariable Long id, @Valid @RequestBody PetDTO dto) {
        dto.setId(id);
        petService.update(dto);
        return Result.success();
    }

    @Operation(summary = "管理端-删除宠物")
    @DeleteMapping("/admin/pets/{id}")
    public Result<Void> adminDelete(@PathVariable Long id) {
        petService.delete(id);
        return Result.success();
    }
}
