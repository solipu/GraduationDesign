package com.waterway.mapper;

import com.waterway.dto.DataQueryDTO;
import com.waterway.entity.AcousticData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 声学数据 Mapper 接口
 */
@Mapper
public interface AcousticDataMapper {

    AcousticData findById(Long id);

    List<AcousticData> queryList(DataQueryDTO queryDTO);

    int insert(AcousticData data);

    int update(AcousticData data);

    int deleteById(Long id);

    int countBySceneId(Long sceneId);

    @SuppressWarnings("MybatisMapperMethodInspection")
    List<Map<String, Object>> countGroupByScene();

    @SuppressWarnings("MybatisMapperMethodInspection")
    List<Map<String, Object>> countGroupByType();

    List<AcousticData> findByIds(@Param("ids") List<Long> ids);
}
