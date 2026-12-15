package com.dongfang.gongkao.mapper;

import com.dongfang.gongkao.entity.EmailCode;
import org.apache.ibatis.annotations.*;

/**
 * 邮箱验证码 Mapper
 */
@Mapper
public interface EmailCodeMapper {

    @Insert("INSERT INTO email_code(email, code, scene, expire_at) VALUES(#{email}, #{code}, #{scene}, #{expireAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(EmailCode code);

    /** 最近一条验证码（用于 60 秒发送频控） */
    @Select("SELECT * FROM email_code WHERE email = #{email} AND scene = #{scene} ORDER BY id DESC LIMIT 1")
    EmailCode findLatest(@Param("email") String email, @Param("scene") String scene);

    /** 校验：未使用且未过期 */
    @Select("""
            SELECT * FROM email_code
            WHERE email = #{email} AND scene = #{scene} AND code = #{code}
              AND used = 0 AND expire_at > NOW()
            ORDER BY id DESC LIMIT 1
            """)
    EmailCode findValid(@Param("email") String email,
                        @Param("scene") String scene,
                        @Param("code") String code);

    @Update("UPDATE email_code SET used = 1 WHERE id = #{id}")
    int markUsed(Long id);
}
