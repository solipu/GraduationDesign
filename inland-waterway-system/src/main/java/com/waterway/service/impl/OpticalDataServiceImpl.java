package com.waterway.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.waterway.dto.DataQueryDTO;
import com.waterway.dto.PageResult;
import com.waterway.entity.OpticalData;
import com.waterway.mapper.OpticalDataMapper;
import com.waterway.service.OpticalDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 光学数据服务实现
 */
@Service
public class OpticalDataServiceImpl implements OpticalDataService {

    @Autowired
    private OpticalDataMapper opticalDataMapper;

    @Value("${file.upload.optical-path}")
    private String opticalPath;

    @Override
    public PageResult<OpticalData> queryPage(DataQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        List<OpticalData> list = opticalDataMapper.queryList(queryDTO);
        return PageResult.of(new PageInfo<>(list));
    }

    @Override
    public OpticalData getById(Long id) {
        OpticalData data = opticalDataMapper.findById(id);
        if (data == null) throw new RuntimeException("数据不存在，ID=" + id);
        return data;
    }

    @Override
    public OpticalData upload(MultipartFile file, OpticalData meta, Long uploaderId) {
        try {
            // 创建按日期分目录的存储路径
            String dateDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
            Path uploadDir = Paths.get(opticalPath, dateDir);
            Files.createDirectories(uploadDir);

            // 生成唯一文件名，保留原扩展名
            String originalFilename = file.getOriginalFilename();
            String ext = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : "";
            String storedName = UUID.randomUUID().toString().replace("-", "") + ext;
            Path targetPath = uploadDir.resolve(storedName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            // 填充元信息
            meta.setFileName(originalFilename);
            meta.setFilePath(targetPath.toString());
            meta.setFileSize(file.getSize());
            meta.setFileType(ext.replace(".", "").toUpperCase());
            meta.setUploadBy(uploaderId);
            opticalDataMapper.insert(meta);
            return meta;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(OpticalData data) {
        if (opticalDataMapper.findById(data.getId()) == null) {
            throw new RuntimeException("数据不存在");
        }
        opticalDataMapper.update(data);
    }
    
    @Override
    public void update(OpticalData data, MultipartFile file) {
        OpticalData existing = opticalDataMapper.findById(data.getId());
        if (existing == null) {
            throw new RuntimeException("数据不存在");
        }
        
        // 如果有新文件上传，处理文件替换
        if (file != null && !file.isEmpty()) {
            try {
                // 删除旧文件
                Files.deleteIfExists(Paths.get(existing.getFilePath()));
                if (existing.getThumbnailPath() != null) {
                    Files.deleteIfExists(Paths.get(existing.getThumbnailPath()));
                }
                
                // 上传新文件
                String dateDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
                Path uploadDir = Paths.get(opticalPath, dateDir);
                Files.createDirectories(uploadDir);
                
                String originalFilename = file.getOriginalFilename();
                String ext = originalFilename != null && originalFilename.contains(".")
                        ? originalFilename.substring(originalFilename.lastIndexOf("."))
                        : "";
                String storedName = UUID.randomUUID().toString().replace("-", "") + ext;
                Path targetPath = uploadDir.resolve(storedName);
                Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
                
                // 更新文件相关信息
                data.setFileName(originalFilename);
                data.setFilePath(targetPath.toString());
                data.setFileSize(file.getSize());
                data.setFileType(ext.replace(".", "").toUpperCase());
            } catch (IOException e) {
                throw new RuntimeException("文件更新失败：" + e.getMessage(), e);
            }
        }
        
        // 只更新非空字段，保留原有数据
        OpticalData toUpdate = existing;
        if (data.getSceneId() != null) toUpdate.setSceneId(data.getSceneId());
        if (data.getImageType() != null) toUpdate.setImageType(data.getImageType());
        if (data.getCaptureTime() != null) toUpdate.setCaptureTime(data.getCaptureTime());
        if (data.getCaptureDevice() != null) toUpdate.setCaptureDevice(data.getCaptureDevice());
        if (data.getWeather() != null) toUpdate.setWeather(data.getWeather());
        if (data.getVisibility() != null) toUpdate.setVisibility(data.getVisibility());
        if (data.getDescription() != null) toUpdate.setDescription(data.getDescription());
        if (data.getTags() != null) toUpdate.setTags(data.getTags());
        if (data.getWidth() != null) toUpdate.setWidth(data.getWidth());
        if (data.getHeight() != null) toUpdate.setHeight(data.getHeight());
        if (data.getResolution() != null) toUpdate.setResolution(data.getResolution());
        if (data.getFileName() != null) toUpdate.setFileName(data.getFileName());
        if (data.getFilePath() != null) toUpdate.setFilePath(data.getFilePath());
        if (data.getFileSize() != null) toUpdate.setFileSize(data.getFileSize());
        if (data.getFileType() != null) toUpdate.setFileType(data.getFileType());
        
        opticalDataMapper.update(toUpdate);
    }

    @Override
    public void deleteById(Long id) {
        OpticalData data = opticalDataMapper.findById(id);
        if (data == null) throw new RuntimeException("数据不存在");
        // 删除物理文件
        try {
            Files.deleteIfExists(Paths.get(data.getFilePath()));
            if (data.getThumbnailPath() != null) {
                Files.deleteIfExists(Paths.get(data.getThumbnailPath()));
            }
        } catch (IOException ignored) {}
        opticalDataMapper.deleteById(id);
    }

    @Override
    public void downloadZip(List<Long> ids, HttpServletResponse response) {
        List<OpticalData> dataList = opticalDataMapper.findByIds(ids);
        if (dataList == null || dataList.isEmpty()) {
            throw new RuntimeException("未找到可下载的数据");
        }
        String zipName = "optical_data_" + System.currentTimeMillis() + ".zip";
        response.setContentType("application/zip");
        response.setHeader("Content-Disposition", "attachment; filename=" + zipName);

        try (ZipOutputStream zos = new ZipOutputStream(response.getOutputStream())) {
            for (OpticalData data : dataList) {
                File file = new File(data.getFilePath());
                if (!file.exists()) continue;
                ZipEntry entry = new ZipEntry(data.getFileName());
                zos.putNextEntry(entry);
                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] buffer = new byte[8192];
                    int len;
                    while ((len = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, len);
                    }
                }
                zos.closeEntry();
            }
            zos.flush();
        } catch (IOException e) {
            throw new RuntimeException("生成压缩包失败: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("byScene", opticalDataMapper.countGroupByScene());
        stats.put("byType", opticalDataMapper.countGroupByType());
        return stats;
    }
}
