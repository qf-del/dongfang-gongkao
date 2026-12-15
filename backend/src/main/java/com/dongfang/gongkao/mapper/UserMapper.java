package com.dongfang.gongkao.mapper;

import com.dongfang.gongkao.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户表 Mapper（MyBatis 注解方式，动态 SQL 使用 script 标签）
 */
@Mapper
public interface UserMapper {

    @Select("SELECT * FROM sys_user WHERE email = #{email}")
    User findByEmail(String email);

    @Select("SELECT * FROM sys_user WHERE id = #{id}")
    User findById(Long id);

    /** 手机号验证码登录用：按手机号取最近注册的账号 */
    @Select("SELECT * FROM sys_user WHERE phone = #{phone} ORDER BY id ASC LIMIT 1")
    User findByPhone(String phone);

    @Insert("INSERT INTO sys_user(email, nickname, phone, password, role, status) "
            + "VALUES(#{email}, #{nickname}, #{phone}, #{password}, #{role}, 1)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("UPDATE sys_user SET last_login_at = NOW() WHERE id = #{id}")
    int touchLogin(Long id);

    @Update("UPDATE sys_user SET nickname = #{nickname}, phone = #{phone} WHERE id = #{id}")
    int updateProfile(User user);

    /** 多条件 + 关键字模糊搜索的分页查询 */
    @Select("""
            <script>
            SELECT id, email, nickname, phone, role, status, last_login_at, created_at
            FROM sys_user
            <where>
              <if test="keyword != null and keyword != ''">
                AND (email LIKE CONCAT('%', #{keyword}, '%')
                     OR nickname LIKE CONCAT('%', #{keyword}, '%')
                     OR phone LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="role != null and role != ''">AND role = #{role}</if>
              <if test="status != null">AND status = #{status}</if>
            </where>
            ORDER BY id DESC
            LIMIT #{offset}, #{pageSize}
            </script>
            """)
    List<User> page(@Param("keyword") String keyword,
                    @Param("role") String role,
                    @Param("status") Integer status,
                    @Param("offset") int offset,
                    @Param("pageSize") int pageSize);

    @Select("""
            <script>
            SELECT COUNT(*) FROM sys_user
            <where>
              <if test="keyword != null and keyword != ''">
                AND (email LIKE CONCAT('%', #{keyword}, '%')
                     OR nickname LIKE CONCAT('%', #{keyword}, '%')
                     OR phone LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="role != null and role != ''">AND role = #{role}</if>
              <if test="status != null">AND status = #{status}</if>
            </where>
            </script>
            """)
    long countPage(@Param("keyword") String keyword,
                   @Param("role") String role,
                   @Param("status") Integer status);

    @Select("SELECT COUNT(*) FROM sys_user WHERE role = 'STUDENT'")
    long countStudents();

}
