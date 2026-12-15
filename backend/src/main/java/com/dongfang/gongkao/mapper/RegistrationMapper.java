package com.dongfang.gongkao.mapper;

import com.dongfang.gongkao.entity.Registration;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 报名表 Mapper：分页 + 多条件检索 + 状态流转 + 看板统计
 */
@Mapper
public interface RegistrationMapper {

    @Insert("""
            INSERT INTO registration(user_id, real_name, student_no, college, major, grade,
                                     class_name, phone, target_post, remark, status)
            VALUES(#{userId}, #{realName}, #{studentNo}, #{college}, #{major}, #{grade},
                   #{className}, #{phone}, #{targetPost}, #{remark}, 'PENDING')
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Registration registration);

    @Select("SELECT * FROM registration WHERE id = #{id}")
    Registration findById(Long id);

    @Select("SELECT * FROM registration WHERE student_no = #{studentNo}")
    Registration findByStudentNo(String studentNo);

    @Select("SELECT * FROM registration WHERE user_id = #{userId} ORDER BY id DESC")
    List<Registration> findByUserId(Long userId);

    /** 分页 + 关键字（姓名/学号/手机号）+ 状态 + 学院 + 意向岗位 组合筛选 */
    @Select("""
            <script>
            SELECT * FROM registration
            <where>
              <if test="keyword != null and keyword != ''">
                AND (real_name LIKE CONCAT('%', #{keyword}, '%')
                     OR student_no LIKE CONCAT('%', #{keyword}, '%')
                     OR phone LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="status != null and status != ''">AND status = #{status}</if>
              <if test="college != null and college != ''">AND college = #{college}</if>
              <if test="targetPost != null and targetPost != ''">AND target_post = #{targetPost}</if>
            </where>
            ORDER BY id DESC
            LIMIT #{offset}, #{pageSize}
            </script>
            """)
    List<Registration> page(@Param("keyword") String keyword,
                            @Param("status") String status,
                            @Param("college") String college,
                            @Param("targetPost") String targetPost,
                            @Param("offset") int offset,
                            @Param("pageSize") int pageSize);

    @Select("""
            <script>
            SELECT COUNT(*) FROM registration
            <where>
              <if test="keyword != null and keyword != ''">
                AND (real_name LIKE CONCAT('%', #{keyword}, '%')
                     OR student_no LIKE CONCAT('%', #{keyword}, '%')
                     OR phone LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="status != null and status != ''">AND status = #{status}</if>
              <if test="college != null and college != ''">AND college = #{college}</if>
              <if test="targetPost != null and targetPost != ''">AND target_post = #{targetPost}</if>
            </where>
            </script>
            """)
    long countPage(@Param("keyword") String keyword,
                   @Param("status") String status,
                   @Param("college") String college,
                   @Param("targetPost") String targetPost);

    @Update("""
            UPDATE registration
            SET status = #{toStatus}, review_remark = #{remark}, reviewer = #{reviewer}, reviewed_at = NOW()
            WHERE id = #{id} AND status = #{fromStatus}
            """)
    int updateStatus(@Param("id") Long id,
                     @Param("fromStatus") String fromStatus,
                     @Param("toStatus") String toStatus,
                     @Param("remark") String remark,
                     @Param("reviewer") String reviewer);

    @Insert("INSERT INTO registration_audit(registration_id, from_status, to_status, operator, remark) "
            + "VALUES(#{registrationId}, #{fromStatus}, #{toStatus}, #{operator}, #{remark})")
    int insertAudit(@Param("registrationId") Long registrationId,
                    @Param("fromStatus") String fromStatus,
                    @Param("toStatus") String toStatus,
                    @Param("operator") String operator,
                    @Param("remark") String remark);

    @Select("""
            SELECT id, registration_id AS registrationId, from_status AS fromStatus, to_status AS toStatus,
                   operator, remark, created_at AS createdAt
            FROM registration_audit WHERE registration_id = #{id} ORDER BY id ASC
            """)
    List<Map<String, Object>> findAudit(Long id);

    /** 按状态分组计数：看板用 */
    @Select("SELECT status AS name, COUNT(*) AS value FROM registration GROUP BY status")
    List<Map<String, Object>> countByStatus();

    /** 按学院分组计数：看板用 */
    @Select("SELECT college AS name, COUNT(*) AS value FROM registration GROUP BY college ORDER BY value DESC")
    List<Map<String, Object>> countByCollege();

    /** 近 7 天每日报名量：看板趋势用 */
    @Select("""
            SELECT DATE_FORMAT(d.day, '%m-%d') AS name, COALESCE(t.value, 0) AS value
            FROM (
              SELECT CURDATE() - INTERVAL seq DAY AS day
              FROM (SELECT 0 seq UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3
                    UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6) s
            ) d
            LEFT JOIN (
              SELECT DATE(created_at) AS day, COUNT(*) AS value
              FROM registration GROUP BY DATE(created_at)
            ) t ON t.day = d.day
            ORDER BY d.day ASC
            """)
    List<Map<String, Object>> countTrend7Days();

    /** 导出用：按条件取全部记录（不分页） */
    @Select("""
            <script>
            SELECT * FROM registration
            <where>
              <if test="keyword != null and keyword != ''">
                AND (real_name LIKE CONCAT('%', #{keyword}, '%')
                     OR student_no LIKE CONCAT('%', #{keyword}, '%')
                     OR phone LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="status != null and status != ''">AND status = #{status}</if>
              <if test="college != null and college != ''">AND college = #{college}</if>
              <if test="targetPost != null and targetPost != ''">AND target_post = #{targetPost}</if>
            </where>
            ORDER BY id DESC
            </script>
            """)
    List<Registration> listForExport(@Param("keyword") String keyword,
                                     @Param("status") String status,
                                     @Param("college") String college,
                                     @Param("targetPost") String targetPost);

    @Select("SELECT DISTINCT college FROM registration WHERE college IS NOT NULL ORDER BY college")
    List<String> listColleges();
}
