package com.waterway.mapper;

import com.waterway.entity.User;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 用户 Mapper 接口
 */
@Mapper
public interface UserMapper {

    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);

    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(Long id);

    @Select("SELECT * FROM user ORDER BY create_time DESC")
    List<User> findAll();

    @Insert("INSERT INTO user(username,password,real_name,email,phone,role,status) " +
            "VALUES(#{username},#{password},#{realName},#{email},#{phone},#{role},#{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("UPDATE user SET real_name=#{realName}, email=#{email}, phone=#{phone}, " +
            "role=#{role}, status=#{status}, avatar=#{avatar} WHERE id=#{id}")
    int update(User user);

    @Update("UPDATE user SET password=#{password} WHERE id=#{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    @Delete("DELETE FROM user WHERE id=#{id}")
    int deleteById(Long id);
}
