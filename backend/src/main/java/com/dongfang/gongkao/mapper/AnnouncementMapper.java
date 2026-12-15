package com.dongfang.gongkao.mapper;

import com.dongfang.gongkao.entity.Announcement;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 站内公告 Mapper
 */
@Mapper
public interface AnnouncementMapper {

    @Select("SELECT * FROM announcement ORDER BY id DESC LIMIT #{limit}")
    List<Announcement> latest(int limit);

    @Insert("INSERT INTO announcement(title, content, publisher) VALUES(#{title}, #{content}, #{publisher})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Announcement announcement);
}
