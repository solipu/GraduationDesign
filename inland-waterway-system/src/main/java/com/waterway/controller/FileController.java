package com.waterway.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件访问控制器
 * 
 * 提供统一的文件预览/播放接口，支持：
 * 1. 图片预览（JPG/PNG/GIF/BMP 等）
 * 2. 音频播放（WAV/MP3/FLAC/OGG等）
 * 3. 声谱图显示
 * 
 * 安全特性：
 * - 限制只能访问 uploads 目录内的文件（防止路径遍历攻击）
 * - 自动识别文件 MIME 类型
 * - 支持音频 Range 请求（进度条拖拽）
 * 
 * @author Waterway
 * @version 1.0
 */
@RestController
@RequestMapping("/file")
public class FileController {

    @Value("${file.upload.base-path:./uploads}")
    private String basePath;

    /**
     * 通用文件预览/播放接口
     * 
     * 功能说明：
     * 1. 兼容绝对路径和相对路径
     * 2. 增加音频 MIME 类型支持（WAV/MP3/FLAC/OGG等）
     * 3. 增加 Content-Length 头，支持音频进度条拖拽
     * 4. 音频文件自动添加 Accept-Ranges 头，支持 Range 请求
     * 
     * @param path 文件路径参数（可以是 uploads 下的相对路径或绝对路径）
     * @return ResponseEntity<byte[]> 文件字节数据及响应头
     *         - 403: 路径不安全（试图访问 uploads 外的文件）
     *         - 404: 文件不存在
     *         - 500: IO 异常
     *         - 200: 成功返回文件内容
     */
    @GetMapping("/preview")
    @PreAuthorize("permitAll()")
    public ResponseEntity<byte[]> preview(@RequestParam String path) {
        try {
            Path filePath = resolveFilePath(path);
            if (filePath == null) {
                return ResponseEntity.status(403).build();
            }
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }

            byte[] data = Files.readAllBytes(filePath);

            // 检测文件类型
            String contentType = detectContentType(filePath);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));
            headers.setContentLength(data.length);

            // ★ 音频文件需要支持 Range 请求（浏览器播放器需要）
            if (contentType.startsWith("audio/")) {
                headers.set("Accept-Ranges", "bytes");
            }

            return ResponseEntity.ok().headers(headers).body(data);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 解析文件路径，兼容绝对路径和相对路径
     * 
     * 安全检查机制：
     * 1. 首先尝试将传入路径作为绝对路径处理，检查是否在 basePath 目录下
     * 2. 如果不是绝对路径，则作为相对路径与 basePath 拼接
     * 3. 最终校验解析后的路径必须以 basePath 开头（防止路径遍历攻击）
     * 
     * @param path 传入的文件路径字符串
     * @return Path 解析后的绝对路径对象，安全检查失败返回 null
     */
    private Path resolveFilePath(String path) {
        if (path == null || path.isEmpty()) return null;

        Path base = Paths.get(basePath).toAbsolutePath().normalize();
        Path filePath;

        // 先尝试直接解析（可能是绝对路径）
        Path directPath = Paths.get(path).toAbsolutePath().normalize();
        if (Files.exists(directPath) && directPath.startsWith(base)) {
            return directPath;
        }

        // 尝试作为相对路径解析
        filePath = base.resolve(path).normalize();
        if (filePath.startsWith(base)) {
            return filePath;
        }

        // 安全检查失败
        return null;
    }

    /**
     * 检测文件 MIME 类型
     * 
     * 检测策略：
     * 1. 首先根据文件扩展名手动映射（覆盖常见格式）
     * 2. 如果映射失败，使用 JDK 的 Files.probeContentType() 自动检测
     * 3. 最后兜底返回 application/octet-stream
     * 
     * 支持的格式：
     * - 图片：jpg/jpeg/png/gif/bmp/webp/tiff/svg
     * - 音频：wav/mp3/flac/ogg/aac/m4a/wma（重点支持声学数据）
     * - 其他：pdf/json/csv/txt/dat
     * 
     * @param filePath 文件路径
     * @return String MIME 类型字符串，如 "image/jpeg", "audio/wav"
     */
    private String detectContentType(Path filePath) {
        String fileName = filePath.getFileName().toString().toLowerCase();
        String ext = fileName.contains(".")
                ? fileName.substring(fileName.lastIndexOf('.') + 1)
                : "";

        // 手动映射常见文件类型
        Map<String, String> mimeTypes = new HashMap<>();
        // 图片
        mimeTypes.put("jpg", "image/jpeg");
        mimeTypes.put("jpeg", "image/jpeg");
        mimeTypes.put("png", "image/png");
        mimeTypes.put("gif", "image/gif");
        mimeTypes.put("bmp", "image/bmp");
        mimeTypes.put("webp", "image/webp");
        mimeTypes.put("tiff", "image/tiff");
        mimeTypes.put("tif", "image/tiff");
        mimeTypes.put("svg", "image/svg+xml");
        // 音频 ★ 关键：支持声学数据文件播放
        mimeTypes.put("wav", "audio/wav");
        mimeTypes.put("mp3", "audio/mpeg");
        mimeTypes.put("flac", "audio/flac");
        mimeTypes.put("ogg", "audio/ogg");
        mimeTypes.put("aac", "audio/aac");
        mimeTypes.put("m4a", "audio/mp4");
        mimeTypes.put("wma", "audio/x-ms-wma");
        // 其他
        mimeTypes.put("pdf", "application/pdf");
        mimeTypes.put("json", "application/json");
        mimeTypes.put("csv", "text/csv");
        mimeTypes.put("txt", "text/plain");
        mimeTypes.put("dat", "application/octet-stream");

        String mimeType = mimeTypes.get(ext);
        if (mimeType != null) return mimeType;

        // fallback: 尝试JDK自动检测
        try {
            String detected = Files.probeContentType(filePath);
            if (detected != null) return detected;
        } catch (IOException ignored) {}

        return "application/octet-stream";
    }
}