package com.waterway.mapper;

import com.waterway.entity.Scene;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface SceneMapper {

    @Select("SELECT * FROM scene WHERE id = #{id}")
    Scene findById(Long id);

    @Select("SELECT * FROM scene ORDER BY create_time DESC")
    List<Scene> findAll();

    @Select("SELECT * FROM scene WHERE status = 1 ORDER BY create_time DESC")
    List<Scene> findAllEnabled();

    @Insert("INSERT INTO scene(name, code, description, location, longitude, latitude, status, create_by) " +
            "VALUES(#{name}, #{code}, #{description}, #{location}, #{longitude}, #{latitude}, #{status}, #{createBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Scene scene);

    @Update("UPDATE scene SET name=#{name}, code=#{code}, description=#{description}, " +
            "location=#{location}, longitude=#{longitude}, latitude=#{latitude}, status=#{status} WHERE id=#{id}")
    int update(Scene scene);

    @Delete("DELETE FROM scene WHERE id=#{id}")
    int deleteById(Long id);

    @Select("SELECT COUNT(*) FROM scene WHERE code=#{code} AND id != #{id}")
    int countByCodeExcludeId(@Param("code") String code, @Param("id") Long id);
}