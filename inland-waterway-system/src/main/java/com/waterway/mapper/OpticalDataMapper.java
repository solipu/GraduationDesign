package com.waterway.mapper;

import com.waterway.dto.DataQueryDTO;
import com.waterway.entity.OpticalData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 光学数据 Mapper 接口
 */
@Mapper
public interface OpticalDataMapper {

    OpticalData findById(Long id);

    List<OpticalData> queryList(DataQueryDTO queryDTO);

    int insert(OpticalData data);

    int update(OpticalData data);

    int deleteById(Long id);

    int countBySceneId(Long sceneId);

    // 统计各场景光学数据数量
    @SuppressWarnings("MybatisMapperMethodInspection")
    List<Map<String, Object>> countGroupByScene();

    // 统计各图像类型数量
    @SuppressWarnings("MybatisMapperMethodInspection")
    List<Map<String, Object>> countGroupByType();

    // 批量查询（用于打包下载）
    List<OpticalData> findByIds(@Param("ids") List<Long> ids);
}
