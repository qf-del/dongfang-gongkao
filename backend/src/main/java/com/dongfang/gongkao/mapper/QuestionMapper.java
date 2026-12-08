package com.dongfang.gongkao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dongfang.gongkao.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 题库 Mapper（MyBatis-Plus BaseMapper 已提供 CRUD）
 */
@Mapper
public interface QuestionMapper extends BaseMapper<Question> {

    /** 按模块查询，module=all 时返回全部 */
    @Select("SELECT * FROM t_question WHERE (#{module} = 'all' OR module = #{module}) ORDER BY id ASC")
    List<Question> selectByModule(String module);

    /** 按考点（point）模糊查询 */
    @Select("SELECT * FROM t_question WHERE point LIKE CONCAT('%', #{point}, '%')")
    List<Question> selectByPoint(String point);
}
