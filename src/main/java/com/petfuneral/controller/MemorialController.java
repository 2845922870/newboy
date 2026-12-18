package com.petfuneral.controller;

import com.petfuneral.common.Result;
import com.petfuneral.dto.MemorialDTO;
import com.petfuneral.dto.MemorialMessageDTO;
import com.petfuneral.service.MemorialService;
import com.petfuneral.vo.MemorialHallVO;
import com.petfuneral.vo.MemorialMessageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 纪念馆接口
 */
@Tag(name = "纪念馆接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MemorialController {

    private final MemorialService memorialService;

    // ============ 用户端 ============

    @Operation(summary = "公开纪念馆列表")
    @GetMapping("/memorials")
    public Result<?> publicPage(@RequestParam(defaultValue = "1") long current,
                                @RequestParam(defaultValue = "10") long size,
                                @RequestParam(required = false) String keyword) {
        return Result.success(memorialService.publicPage(current, size, keyword));
    }

    @Operation(summary = "纪念馆详情")
    @GetMapping("/memorials/{id}")
    public Result<MemorialHallVO> detail(@PathVariable Long id) {
        return Result.success(memorialService.detail(id));
    }

    @Operation(summary = "创建纪念馆")
    @PostMapping("/memorials")
    public Result<Void> create(@Valid @RequestBody MemorialDTO dto) {
        memorialService.create(dto);
        return Result.success();
    }

    @Operation(summary = "修改纪念馆")
    @PutMapping("/memorials/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody MemorialDTO dto) {
        dto.setId(id);
        memorialService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除纪念馆")
    @DeleteMapping("/memorials/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        memorialService.delete(id);
        return Result.success();
    }

    @Operation(summary = "纪念馆留言列表")
    @GetMapping("/memorials/{id}/messages")
    public Result<List<MemorialMessageVO>> messages(@PathVariable Long id) {
        return Result.success(memorialService.messages(id));
    }

    @Operation(summary = "发表留言")
    @PostMapping("/memorials/{id}/messages")
    public Result<Void> addMessage(@PathVariable Long id, @Valid @RequestBody MemorialMessageDTO dto) {
        memorialService.addMessage(id, dto);
        return Result.success();
    }

    @Operation(summary = "我的纪念馆列表")
    @GetMapping("/memorials/my")
    public Result<List<MemorialHallVO>> myMemorials() {
        return Result.success(memorialService.myMemorials());
    }

    @Operation(summary = "添加纪念馆内容")
    @PostMapping("/memorials/{id}/contents")
    public Result<Void> addContent(@PathVariable Long id,
                                   @RequestParam Integer contentType,
                                   @RequestParam(required = false) String content,
                                   @RequestParam(required = false) String mediaUrl) {
        memorialService.addContent(id, contentType, content, mediaUrl);
        return Result.success();
    }

    // ============ 管理端 ============

    @Operation(summary = "管理端-纪念馆分页")
    @GetMapping("/admin/memorials")
    public Result<?> adminPage(@RequestParam(defaultValue = "1") long current,
                                @RequestParam(defaultValue = "10") long size,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(required = false) Integer status) {
        return Result.success(memorialService.adminPage(current, size, keyword, status));
    }

    @Operation(summary = "管理端-更新纪念馆状态")
    @PutMapping("/admin/memorials/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        memorialService.updateStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "管理端-删除纪念馆")
    @DeleteMapping("/admin/memorials/{id}")
    public Result<Void> adminDelete(@PathVariable Long id) {
        memorialService.delete(id);
        return Result.success();
    }
}
