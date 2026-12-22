package com.example.userlab;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AuthMapper {

    @Select("SELECT id, username, password_hash, enabled FROM auth_user WHERE username = #{username}")
    AuthAccount findByUsername(String username);

    @Select("""
            SELECT DISTINCT p.code
            FROM permission p
            JOIN role_permission rp ON rp.permission_id = p.id
            JOIN auth_user_role ur ON ur.role_id = rp.role_id
            WHERE ur.user_id = #{userId}
            ORDER BY p.code ASC
            """)
    List<String> findPermissionsByUserId(Long userId);
}
