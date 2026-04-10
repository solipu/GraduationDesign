package com.waterway.mapper;

import com.waterway.dto.DataQueryDTO;
import com.waterway.entity.OpticalData;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

/**
 * 光学数据 Mapper 接口
 */
@Mapper
public interface OpticalDataMapper {

    OpticalData findById(Long id);

    List<OpticalData> queryList(DataQueryDTO queryDTO);

    @Insert("INSERT INTO optical_data(scene_id,file_name,file_path,file_size,file_type,image_type," +
            "width,height,channel,resolution,capture_time,capture_device,weather,visibility," +
            "description,tags,thumbnail_path,upload_by) " +
            "VALUES(#{sceneId},#{fileName},#{filePath},#{fileSize},#{fileType},#{imageType}," +
            "#{width},#{height},#{channel},#{resolution},#{captureTime},#{captureDevice},#{weather},#{visibility}," +
            "#{description},#{tags},#{thumbnailPath},#{uploadBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OpticalData data);

    @Update("UPDATE optical_data SET scene_id=#{sceneId}, image_type=#{imageType}, " +
            "capture_time=#{captureTime}, capture_device=#{captureDevice}, weather=#{weather}, " +
            "visibility=#{visibility}, description=#{description}, tags=#{tags}, " +
            "width=#{width}, height=#{height}, resolution=#{resolution} WHERE id=#{id}")
    int update(OpticalData data);

    @Delete("DELETE FROM optical_data WHERE id=#{id}")
    int deleteById(Long id);

    @Select("SELECT COUNT(*) FROM optical_data WHERE scene_id=#{sceneId}")
    int countBySceneId(Long sceneId);

    // 统计各场景光学数据数量
    @Select("SELECT s.name as sceneName, COUNT(o.id) as count " +
            "FROM optical_data o LEFT JOIN scene s ON o.scene_id=s.id " +
            "GROUP BY o.scene_id, s.name ORDER BY count DESC")
    List<Map<String, Object>> countGroupByScene();

    // 统计各图像类型数量
    @Select("SELECT image_type as type, COUNT(*) as count FROM optical_data GROUP BY image_type")
    List<Map<String, Object>> countGroupByType();

    // 批量查询（用于打包下载）
    List<OpticalData> findByIds(@Param("ids") List<Long> ids);
}
