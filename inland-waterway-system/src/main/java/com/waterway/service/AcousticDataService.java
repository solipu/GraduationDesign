package com.waterway.service;

import com.waterway.dto.DataQueryDTO;
import com.waterway.dto.PageResult;
import com.waterway.entity.AcousticData;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

public interface AcousticDataService {
    PageResult<AcousticData> queryPage(DataQueryDTO queryDTO);
    AcousticData getById(Long id);
    AcousticData upload(MultipartFile file, AcousticData meta, Long uploaderId);
    void update(AcousticData data);
    void update(AcousticData data, MultipartFile file); // 新增重载方法，支持文件上传
    void deleteById(Long id);
    void downloadZip(List<Long> ids, HttpServletResponse response);
    Map<String, Object> getStatistics();
}
