package com.waterway.mapper;

import com.waterway.dto.DataQueryDTO;
import com.waterway.entity.AcousticData;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

/**
 * 声学数据 Mapper 接口
 */
@Mapper
public interface AcousticDataMapper {

    AcousticData findById(Long id);

    List<AcousticData> queryList(DataQueryDTO queryDTO);

    @Insert("INSERT INTO acoustic_data(scene_id,file_name,file_path,file_size,file_type,acoustic_type," +
            "frequency_range,sample_rate,duration,depth,water_temp,capture_time,capture_device," +
            "description,tags,spectrogram_path,upload_by) " +
            "VALUES(#{sceneId},#{fileName},#{filePath},#{fileSize},#{fileType},#{acousticType}," +
            "#{frequencyRange},#{sampleRate},#{duration},#{depth},#{waterTemp},#{captureTime},#{captureDevice}," +
            "#{description},#{tags},#{spectrogramPath},#{uploadBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AcousticData data);

    @Update("UPDATE acoustic_data SET scene_id=#{sceneId}, acoustic_type=#{acousticType}, " +
            "frequency_range=#{frequencyRange}, sample_rate=#{sampleRate}, depth=#{depth}, " +
            "water_temp=#{waterTemp}, capture_time=#{captureTime}, capture_device=#{captureDevice}, " +
            "description=#{description}, tags=#{tags} WHERE id=#{id}")
    int update(AcousticData data);

    @Delete("DELETE FROM acoustic_data WHERE id=#{id}")
    int deleteById(Long id);

    @Select("SELECT COUNT(*) FROM acoustic_data WHERE scene_id=#{sceneId}")
    int countBySceneId(Long sceneId);

    @Select("SELECT s.name as sceneName, COUNT(a.id) as count " +
            "FROM acoustic_data a LEFT JOIN scene s ON a.scene_id=s.id " +
            "GROUP BY a.scene_id, s.name ORDER BY count DESC")
    List<Map<String, Object>> countGroupByScene();

    @Select("SELECT acoustic_type as type, COUNT(*) as count FROM acoustic_data GROUP BY acoustic_type")
    List<Map<String, Object>> countGroupByType();

    List<AcousticData> findByIds(@Param("ids") List<Long> ids);
}
