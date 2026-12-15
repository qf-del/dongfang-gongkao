package com.dongfang.gongkao.mapper;

import com.dongfang.gongkao.entity.Question;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 题库 Mapper
 */
@Mapper
public interface QuestionMapper {

    @Select("SELECT * FROM question WHERE id = #{id}")
    Question findById(Long id);

    @Insert("""
            INSERT INTO question(category, sub_category, image, difficulty, stem, option_a, option_b, option_c, option_d, answer, analysis, status)
            VALUES(#{category}, #{subCategory}, #{image}, #{difficulty}, #{stem}, #{optionA}, #{optionB}, #{optionC}, #{optionD}, #{answer}, #{analysis}, 1)
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Question question);

    @Update("""
            UPDATE question SET category = #{category}, sub_category = #{subCategory}, image = #{image}, difficulty = #{difficulty}, stem = #{stem},
                option_a = #{optionA}, option_b = #{optionB}, option_c = #{optionC}, option_d = #{optionD},
                answer = #{answer}, analysis = #{analysis}, status = #{status}
            WHERE id = #{id}
            """)
    int update(Question question);

    @Delete("DELETE FROM question WHERE id = #{id}")
    int deleteById(Long id);

    @Select("""
            <script>
            SELECT * FROM question
            <where>
              <if test="keyword != null and keyword != ''">
                AND (stem LIKE CONCAT('%', #{keyword}, '%') OR analysis LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="category != null and category != ''">AND category = #{category}</if>
              <if test="difficulty != null">AND difficulty = #{difficulty}</if>
              <if test="status != null">AND status = #{status}</if>
            </where>
            ORDER BY id DESC
            LIMIT #{offset}, #{pageSize}
            </script>
            """)
    List<Question> page(@Param("keyword") String keyword,
                        @Param("category") String category,
                        @Param("difficulty") Integer difficulty,
                        @Param("status") Integer status,
                        @Param("offset") int offset,
                        @Param("pageSize") int pageSize);

    @Select("""
            <script>
            SELECT COUNT(*) FROM question
            <where>
              <if test="keyword != null and keyword != ''">
                AND (stem LIKE CONCAT('%', #{keyword}, '%') OR analysis LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="category != null and category != ''">AND category = #{category}</if>
              <if test="difficulty != null">AND difficulty = #{difficulty}</if>
              <if test="status != null">AND status = #{status}</if>
            </where>
            </script>
            """)
    long countPage(@Param("keyword") String keyword,
                   @Param("category") String category,
                   @Param("difficulty") Integer difficulty,
                   @Param("status") Integer status);

    /** 随机抽题（按模块/小板块/难度可选），用于刷题组卷 */
    @Select("""
            <script>
            SELECT * FROM question WHERE status = 1
              <if test="category != null and category != ''">AND category = #{category}</if>
              <if test="sub != null and sub != ''">AND sub_category = #{sub}</if>
              <if test="difficulty != null">AND difficulty = #{difficulty}</if>
            ORDER BY RAND()
            LIMIT #{limit}
            </script>
            """)
    List<Question> randomPick(@Param("category") String category,
                              @Param("sub") String sub,
                              @Param("difficulty") Integer difficulty,
                              @Param("limit") int limit);

    /** 各小板块题量：刷题页模块卡片展开用 */
    @Select("""
            SELECT category AS cat, COALESCE(sub_category, '综合练习') AS sub, COUNT(*) AS total
            FROM question WHERE status = 1
            GROUP BY category, COALESCE(sub_category, '综合练习')
            ORDER BY category, total DESC
            """)
    List<Map<String, Object>> countBySubCategory();

    /** 按模块统计题目数量：看板用 */
    @Select("SELECT category AS name, COUNT(*) AS value FROM question WHERE status = 1 GROUP BY category")
    List<Map<String, Object>> countByCategory();

    /** 启用状态题目总数：首页展示题库规模 */
    @Select("SELECT COUNT(*) FROM question WHERE status = 1")
    long countEnabled();
}


