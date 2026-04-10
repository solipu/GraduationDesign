package com.waterway.mapper;

import com.waterway.entity.AnalysisResult;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

/**
 * 分析结果 Mapper 接口
 */
@Mapper
public interface AnalysisResultMapper {

    @Select("SELECT ar.*, s.name as sceneName FROM analysis_result ar " +
            "LEFT JOIN scene s ON ar.scene_id=s.id WHERE ar.id=#{id}")
    AnalysisResult findById(Long id);

    @Select("SELECT ar.*, s.name as sceneName FROM analysis_result ar " +
            "LEFT JOIN scene s ON ar.scene_id=s.id " +
            "WHERE ar.data_id=#{dataId} AND ar.data_type=#{dataType} ORDER BY ar.create_time DESC")
    List<AnalysisResult> findByDataId(@Param("dataId") Long dataId, @Param("dataType") String dataType);

    @Select("SELECT ar.*, s.name as sceneName FROM analysis_result ar " +
            "LEFT JOIN scene s ON ar.scene_id=s.id " +
            "WHERE ar.scene_id=#{sceneId} ORDER BY ar.create_time DESC")
    List<AnalysisResult> findBySceneId(Long sceneId);

    @Select("<script>" +
            "SELECT ar.*, s.name as sceneName, " +
            "CASE WHEN ar.data_type='OPTICAL' THEN od.file_name " +
            "     WHEN ar.data_type='ACOUSTIC' THEN ad.file_name END as fileName " +
            "FROM analysis_result ar " +
            "LEFT JOIN scene s ON ar.scene_id=s.id " +
            "LEFT JOIN optical_data od ON ar.data_id=od.id AND ar.data_type='OPTICAL' " +
            "LEFT JOIN acoustic_data ad ON ar.data_id=ad.id AND ar.data_type='ACOUSTIC' " +
            "<where>" +
            "<if test='sceneId != null and sceneId != \"\"'> AND ar.scene_id=#{sceneId}</if>" +
            "<if test='dataType != null and dataType.length() > 0'> AND ar.data_type=#{dataType}</if>" +
            "<if test='keyword != null and keyword.length() > 0'> AND (od.file_name LIKE CONCAT('%',#{keyword},'%') OR " +
            "ad.file_name LIKE CONCAT('%',#{keyword},'%') OR " +
            "ar.model_name LIKE CONCAT('%',#{keyword},'%'))</if>" +
            "</where> " +
            "ORDER BY ar.create_time DESC" +
            "</script>")
    List<AnalysisResult> findByCondition(@Param("sceneId") Long sceneId,
                                         @Param("dataType") String dataType,
                                         @Param("keyword") String keyword);

    @Insert("INSERT INTO analysis_result(data_id,data_type,scene_id,result_type,result_data,confidence," +
            "model_name,model_version,result_image_path,status,error_msg,analyze_time,create_by) " +
            "VALUES(#{dataId},#{dataType},#{sceneId},#{resultType},#{resultData},#{confidence}," +
            "#{modelName},#{modelVersion},#{resultImagePath},#{status},#{errorMsg},#{analyzeTime},#{createBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AnalysisResult result);

    @Update("UPDATE analysis_result SET status=#{status}, result_data=#{resultData}, " +
            "confidence=#{confidence}, result_image_path=#{resultImagePath}, " +
            "error_msg=#{errorMsg}, analyze_time=#{analyzeTime} WHERE id=#{id}")
    int update(AnalysisResult result);

    @Delete("DELETE FROM analysis_result WHERE id=#{id}")
    int deleteById(Long id);

    // 统计各结果类型数量
    @Select("SELECT result_type as type, COUNT(*) as count FROM analysis_result WHERE status='COMPLETED' GROUP BY result_type")
    List<Map<String, Object>> countGroupByResultType();

    // 统计概览数据
    @Select("SELECT " +
            "(SELECT COUNT(*) FROM optical_data) as opticalCount," +
            "(SELECT COUNT(*) FROM acoustic_data) as acousticCount," +
            "(SELECT COUNT(*) FROM scene WHERE status=1) as sceneCount," +
            "(SELECT COUNT(*) FROM analysis_result WHERE status='COMPLETED') as analysisCount")
    Map<String, Object> getDashboardStats();
}
