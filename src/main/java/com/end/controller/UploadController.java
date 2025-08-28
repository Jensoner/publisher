package com.end.controller;

import com.end.annotation.RequireAuth;
import com.end.common.Result;
import com.end.service.OssService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 */
@Tag(name = "文件上传", description = "文件上传相关接口")
@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
@RequireAuth
public class UploadController {
    
    private final OssService ossService;
    
    @Operation(summary = "上传图片")
    @PostMapping("/image")
    public Result<?> uploadImage(@RequestParam("file") MultipartFile file) {
        return Result.success("上传成功", ossService.uploadFile(file));
    }
    
    @Operation(summary = "批量上传图片")
    @PostMapping("/images")
    public Result<?> uploadImages(@RequestParam("files") MultipartFile[] files) {
        String[] urls = new String[files.length];
        for (int i = 0; i < files.length; i++) {
            urls[i] = ossService.uploadFile(files[i]);
        }
        return Result.success("上传成功", urls);
    }
}
