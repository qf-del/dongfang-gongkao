package com.dongfang.gongkao.mapper;

import com.dongfang.gongkao.entity.SmsCode;
import org.apache.ibatis.annotations.*;

/**
 * 短信验证码 Mapper
 */
@Mapper
public interface SmsCodeMapper {

    @Insert("INSERT INTO sms_code(phone, code, scene, expire_at) VALUES(#{phone}, #{code}, #{scene}, #{expireAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SmsCode code);

    /** 最近一条验证码（用于 60 秒发送频控） */
    @Select("SELECT * FROM sms_code WHERE phone = #{phone} AND scene = #{scene} ORDER BY id DESC LIMIT 1")
    SmsCode findLatest(@Param("phone") String phone, @Param("scene") String scene);

    /** 校验：未使用且未过期 */
    @Select("""
            SELECT * FROM sms_code
            WHERE phone = #{phone} AND scene = #{scene} AND code = #{code}
              AND used = 0 AND expire_at > NOW()
            ORDER BY id DESC LIMIT 1
            """)
    SmsCode findValid(@Param("phone") String phone,
                      @Param("scene") String scene,
                      @Param("code") String code);

    @Update("UPDATE sms_code SET used = 1 WHERE id = #{id}")
    int markUsed(Long id);

    /** 清理 1 天前的历史验证码，避免表无谓增长 */
    @Delete("DELETE FROM sms_code WHERE created_at < DATE_SUB(NOW(), INTERVAL 1 DAY)")
    int purgeOld();
}
