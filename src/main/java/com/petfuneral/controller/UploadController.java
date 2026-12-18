package com.petfuneral.controller;

import com.petfuneral.common.Result;
import com.petfuneral.utils.FileUploadUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传接口
 */
@Tag(name = "文件上传接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UploadController {

    private final FileUploadUtils fileUploadUtils;

    @Operation(summary = "上传文件（图片）")
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        String url = fileUploadUtils.upload(file);
        Map<String, String> result = new HashMap<>(2);
        result.put("url", url);
        result.put("name", file.getOriginalFilename());
        return Result.success(result);
    }
}
