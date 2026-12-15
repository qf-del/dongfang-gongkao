package com.dongfang.gongkao.mapper;

import com.dongfang.gongkao.entity.PracticeRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 刷题记录 Mapper：练习统计、错题本、正确率趋势
 */
@Mapper
public interface PracticeRecordMapper {

    @Insert("INSERT INTO practice_record(user_id, question_id, chosen, correct, cost_ms) "
            + "VALUES(#{userId}, #{questionId}, #{chosen}, #{correct}, #{costMs})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PracticeRecord record);

    @Select("SELECT COUNT(*) FROM practice_record WHERE user_id = #{userId}")
    long countByUser(Long userId);

    @Select("SELECT COUNT(*) FROM practice_record WHERE user_id = #{userId} AND correct = 1")
    long countCorrectByUser(Long userId);

    /** 错题本：该用户答错、且尚未答对的题目（去重） */
    @Select("""
            SELECT q.* FROM question q
            WHERE q.id IN (
                SELECT r.question_id FROM practice_record r
                WHERE r.user_id = #{userId} AND r.correct = 0
                  AND r.question_id NOT IN (
                      SELECT r2.question_id FROM practice_record r2
                      WHERE r2.user_id = #{userId} AND r2.correct = 1
                  )
            )
            ORDER BY q.id DESC
            LIMIT #{offset}, #{pageSize}
            """)
    List<com.dongfang.gongkao.entity.Question> pageWrongBook(@Param("userId") Long userId,
                                            @Param("offset") int offset,
                                            @Param("pageSize") int pageSize);

    @Select("""
            SELECT COUNT(DISTINCT r.question_id) FROM practice_record r
            WHERE r.user_id = #{userId} AND r.correct = 0
              AND r.question_id NOT IN (
                  SELECT r2.question_id FROM practice_record r2
                  WHERE r2.user_id = #{userId} AND r2.correct = 1
              )
            """)
    long countWrongBook(Long userId);

    /** 各模块正确率：个人/全局看板 */
    @Select("""
            SELECT q.category AS name,
                   COUNT(*) AS total,
                   SUM(r.correct) AS correct
            FROM practice_record r JOIN question q ON q.id = r.question_id
            WHERE r.user_id = #{userId}
            GROUP BY q.category
            """)
    List<Map<String, Object>> statsByCategory(Long userId);

    /** 近 7 天答题量与正确率：个人趋势 */
    @Select("""
            SELECT DATE_FORMAT(d.day, '%m-%d') AS name,
                   COALESCE(t.total, 0) AS total,
                   COALESCE(t.correct, 0) AS correct
            FROM (
              SELECT CURDATE() - INTERVAL seq DAY AS day
              FROM (SELECT 0 seq UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3
                    UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6) s
            ) d
            LEFT JOIN (
              SELECT DATE(created_at) AS day, COUNT(*) AS total, SUM(correct) AS correct
              FROM practice_record WHERE user_id = #{userId} GROUP BY DATE(created_at)
            ) t ON t.day = d.day
            ORDER BY d.day ASC
            """)
    List<Map<String, Object>> trend7Days(Long userId);

    /** 各小板块答题情况：刷题页模块展开用 */
    @Select("""
            SELECT q.category AS cat,
                   COALESCE(q.sub_category, '综合练习') AS sub,
                   COUNT(*) AS total,
                   SUM(r.correct) AS correct
            FROM practice_record r JOIN question q ON q.id = r.question_id
            WHERE r.user_id = #{userId}
            GROUP BY q.category, COALESCE(q.sub_category, '综合练习')
            """)
    List<Map<String, Object>> statsBySubCategory(Long userId);

    /** 今日答题量 */
    @Select("SELECT COUNT(*) FROM practice_record WHERE user_id = #{userId} AND DATE(created_at) = CURDATE()")
    long countToday(Long userId);

    /** 今日答对数量 */
    @Select("SELECT COUNT(*) FROM practice_record WHERE user_id = #{userId} AND DATE(created_at) = CURDATE() AND correct = 1")
    long countTodayCorrect(Long userId);

    /** 全站统计：看板用 */
    @Select("SELECT COUNT(*) FROM practice_record")
    long countAll();    @Select("SELECT COUNT(*) FROM practice_record WHERE correct = 1")
    long countAllCorrect();

    @Select("SELECT COUNT(DISTINCT user_id) FROM practice_record")
    long countActiveUsers();
}
