package com.petfuneral.utils;

import com.petfuneral.common.ResultCode;
import com.petfuneral.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.UUID;

/**
 * 文件上传工具类
 */
@Slf4j
@Component
public class FileUploadUtils {

    @Value("${upload.path}")
    private String uploadPath;

    @Value("${upload.url-prefix}")
    private String urlPrefix;

    @Value("${upload.allowed-extensions}")
    private String allowedExtensions;

    @Value("${upload.max-size}")
    private long maxSize;

    private String[] extArray;

    @PostConstruct
    public void init() {
        extArray = allowedExtensions.split(",");
        try {
            Path dir = Paths.get(uploadPath).toAbsolutePath();
            Files.createDirectories(dir);
            log.info("上传目录初始化: {}", dir);
        } catch (IOException e) {
            log.error("创建上传目录失败", e);
        }
    }

    /**
     * 上传文件（图片）
     *
     * @param file 文件
     * @return 可访问的 URL 路径
     */
    public String upload(MultipartFile file) {
        // 校验文件
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAIL, "上传文件不能为空");
        }
        if (file.getSize() > maxSize) {
            throw new BusinessException(ResultCode.FILE_TOO_LARGE);
        }
        // 校验扩展名
        String originalFilename = file.getOriginalFilename();
        String ext = getExtension(originalFilename);
        if (!isAllowedExtension(ext)) {
            throw new BusinessException(ResultCode.FILE_TYPE_NOT_SUPPORT);
        }
        // 生成存储路径：upload/yyyy-MM/dd/uuid.ext
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM/dd"));
        String newFilename = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        String relativePath = dateDir + "/" + newFilename;
        Path fullPath = Paths.get(uploadPath, relativePath).toAbsolutePath();
        try {
            Files.createDirectories(fullPath.getParent());
            // 优先用 Files.copy，比 MultipartFile.transferTo 在 Windows 上更稳定
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, fullPath, StandardCopyOption.REPLACE_EXISTING);
            }
            log.info("文件已保存: size={}, path={}", file.getSize(), fullPath);
        } catch (IOException e) {
            log.error("文件保存失败 size={}, path={}, uploadPath={}, err={}", file.getSize(), fullPath, uploadPath, e.getMessage(), e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAIL, "文件保存失败: " + e.getMessage());
        }
        return urlPrefix + "/" + relativePath;
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }

    private boolean isAllowedExtension(String ext) {
        return Arrays.stream(extArray).anyMatch(e -> e.equalsIgnoreCase(ext));
    }
}
