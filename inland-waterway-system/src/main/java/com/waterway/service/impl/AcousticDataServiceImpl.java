package com.waterway.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.waterway.dto.DataQueryDTO;
import com.waterway.dto.PageResult;
import com.waterway.entity.AcousticData;
import com.waterway.mapper.AcousticDataMapper;
import com.waterway.service.AcousticDataService;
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
import java.util.zip.*;

@Service
public class AcousticDataServiceImpl implements AcousticDataService {

    @Autowired
    private AcousticDataMapper acousticDataMapper;

    @Value("${file.upload.acoustic-path}")
    private String acousticPath;

    @Override
    public PageResult<AcousticData> queryPage(DataQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        List<AcousticData> list = acousticDataMapper.queryList(queryDTO);
        return PageResult.of(new PageInfo<>(list));
    }

    @Override
    public AcousticData getById(Long id) {
        AcousticData data = acousticDataMapper.findById(id);
        if (data == null) throw new RuntimeException("数据不存在，ID=" + id);
        return data;
    }

    @Override
    public AcousticData upload(MultipartFile file, AcousticData meta, Long uploaderId) {
        try {
            String dateDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
            Path uploadDir = Paths.get(acousticPath, dateDir);
            Files.createDirectories(uploadDir);

            String originalFilename = file.getOriginalFilename();
            String ext = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : "";
            String storedName = UUID.randomUUID().toString().replace("-", "") + ext;
            Path targetPath = uploadDir.resolve(storedName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            meta.setFileName(originalFilename);
            meta.setFilePath(targetPath.toString());
            meta.setFileSize(file.getSize());
            meta.setFileType(ext.replace(".", "").toUpperCase());
            meta.setUploadBy(uploaderId);
            acousticDataMapper.insert(meta);
            return meta;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(AcousticData data) {
        if (acousticDataMapper.findById(data.getId()) == null) throw new RuntimeException("数据不存在");
        acousticDataMapper.update(data);
    }
    
    @Override
    public void update(AcousticData data, MultipartFile file) {
        AcousticData existing = acousticDataMapper.findById(data.getId());
        if (existing == null) {
            throw new RuntimeException("数据不存在");
        }
        
        // 如果有新文件上传，处理文件替换
        if (file != null && !file.isEmpty()) {
            try {
                // 删除旧文件
                Files.deleteIfExists(Paths.get(existing.getFilePath()));
                if (existing.getSpectrogramPath() != null) {
                    Files.deleteIfExists(Paths.get(existing.getSpectrogramPath()));
                }
                
                // 上传新文件
                String dateDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
                Path uploadDir = Paths.get(acousticPath, dateDir);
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
        AcousticData toUpdate = existing;
        if (data.getAcousticType() != null) toUpdate.setAcousticType(data.getAcousticType());
        if (data.getFrequencyRange() != null) toUpdate.setFrequencyRange(data.getFrequencyRange());
        if (data.getSampleRate() != null) toUpdate.setSampleRate(data.getSampleRate());
        if (data.getDepth() != null) toUpdate.setDepth(data.getDepth());
        if (data.getTags() != null) toUpdate.setTags(data.getTags());
        if (data.getDescription() != null) toUpdate.setDescription(data.getDescription());
        if (data.getSceneId() != null) toUpdate.setSceneId(data.getSceneId());
        if (data.getFileName() != null) toUpdate.setFileName(data.getFileName());
        if (data.getFilePath() != null) toUpdate.setFilePath(data.getFilePath());
        if (data.getFileSize() != null) toUpdate.setFileSize(data.getFileSize());
        if (data.getFileType() != null) toUpdate.setFileType(data.getFileType());
        
        acousticDataMapper.update(toUpdate);
    }

    @Override
    public void deleteById(Long id) {
        AcousticData data = acousticDataMapper.findById(id);
        if (data == null) throw new RuntimeException("数据不存在");
        try {
            Files.deleteIfExists(Paths.get(data.getFilePath()));
            if (data.getSpectrogramPath() != null) Files.deleteIfExists(Paths.get(data.getSpectrogramPath()));
        } catch (IOException ignored) {}
        acousticDataMapper.deleteById(id);
    }

    @Override
    public void downloadZip(List<Long> ids, HttpServletResponse response) {
        List<AcousticData> dataList = acousticDataMapper.findByIds(ids);
        if (dataList == null || dataList.isEmpty()) throw new RuntimeException("未找到可下载数据");

        response.setContentType("application/zip");
        response.setHeader("Content-Disposition",
                "attachment; filename=acoustic_data_" + System.currentTimeMillis() + ".zip");

        try (ZipOutputStream zos = new ZipOutputStream(response.getOutputStream())) {
            for (AcousticData data : dataList) {
                File file = new File(data.getFilePath());
                if (!file.exists()) continue;
                zos.putNextEntry(new ZipEntry(data.getFileName()));
                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] buf = new byte[8192];
                    int len;
                    while ((len = fis.read(buf)) > 0) zos.write(buf, 0, len);
                }
                zos.closeEntry();
            }
        } catch (IOException e) {
            throw new RuntimeException("生成压缩包失败: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("byScene", acousticDataMapper.countGroupByScene());
        stats.put("byType", acousticDataMapper.countGroupByType());
        return stats;
    }
}
