package com.waterway.service;

import com.waterway.dto.DataQueryDTO;
import com.waterway.dto.PageResult;
import com.waterway.entity.OpticalData;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 光学数据服务接口
 */
public interface OpticalDataService {
    PageResult<OpticalData> queryPage(DataQueryDTO queryDTO);
    OpticalData getById(Long id);
    OpticalData upload(MultipartFile file, OpticalData meta, Long uploaderId);
    void update(OpticalData data);
    void update(OpticalData data, MultipartFile file); // 新增重载方法，支持文件上传
    void deleteById(Long id);
    void downloadZip(List<Long> ids, HttpServletResponse response);
    Map<String, Object> getStatistics();
}
