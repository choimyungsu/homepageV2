package com.j1it.site.mapper;

import org.apache.ibatis.annotations.*;

@Mapper
public interface AdminUserMapper {

    @Select("SELECT COUNT(*) FROM admin_user")
    int count();

    @Insert("INSERT INTO admin_user (username, password, name) VALUES (#{username}, #{password}, #{name})")
    int insert(@Param("username") String username, @Param("password") String password, @Param("name") String name);

    @Select("SELECT id, username, password, name FROM admin_user WHERE username = #{username}")
    AdminUserRow findByUsername(@Param("username") String username);

    @Update("UPDATE admin_user SET password = #{password} WHERE username = #{username}")
    int updatePassword(@Param("username") String username, @Param("password") String password);

    class AdminUserRow {
        public Long id;
        public String username;
        public String password;
        public String name;
    }
}
