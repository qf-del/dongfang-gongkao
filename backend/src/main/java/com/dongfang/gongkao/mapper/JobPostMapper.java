package com.dongfang.gongkao.mapper;

import com.dongfang.gongkao.entity.JobPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 招考职位查询（2027 国考招考简章）
 */
@Mapper
public interface JobPostMapper {

    @Select("""
            <script>
            SELECT * FROM job_post
            <where>
              <if test="keyword != null and keyword != ''">
                AND (post_name LIKE CONCAT('%', #{keyword}, '%')
                     OR dept_name LIKE CONCAT('%', #{keyword}, '%')
                     OR bureau LIKE CONCAT('%', #{keyword}, '%')
                     OR major LIKE CONCAT('%', #{keyword}, '%')
                     OR post_code LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="dept != null and dept != ''">AND dept_name LIKE CONCAT('%', #{dept}, '%')</if>
              <if test="edu != null and edu != ''">AND edu LIKE CONCAT('%', #{edu}, '%')</if>
              <if test="place != null and place != ''">AND work_place LIKE CONCAT('%', #{place}, '%')</if>
              <if test="major != null and major != ''">AND major LIKE CONCAT('%', #{major}, '%')</if>
              <if test="nature != null and nature != ''">AND org_nature LIKE CONCAT('%', #{nature}, '%')</if>
              <if test="political != null and political != ''">AND political LIKE CONCAT('%', #{political}, '%')</if>
              <if test="level != null and level != ''">AND org_level LIKE CONCAT('%', #{level}, '%')</if>
            </where>
            ORDER BY id
            LIMIT #{offset}, #{pageSize}
            </script>
            """)
    List<JobPost> search(@Param("keyword") String keyword,
                         @Param("dept") String dept,
                         @Param("edu") String edu,
                         @Param("place") String place,
                         @Param("major") String major,
                         @Param("nature") String nature,
                         @Param("political") String political,
                         @Param("level") String level,
                         @Param("offset") int offset,
                         @Param("pageSize") int pageSize);

    @Select("""
            <script>
            SELECT COUNT(*) FROM job_post
            <where>
              <if test="keyword != null and keyword != ''">
                AND (post_name LIKE CONCAT('%', #{keyword}, '%')
                     OR dept_name LIKE CONCAT('%', #{keyword}, '%')
                     OR bureau LIKE CONCAT('%', #{keyword}, '%')
                     OR major LIKE CONCAT('%', #{keyword}, '%')
                     OR post_code LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="dept != null and dept != ''">AND dept_name LIKE CONCAT('%', #{dept}, '%')</if>
              <if test="edu != null and edu != ''">AND edu LIKE CONCAT('%', #{edu}, '%')</if>
              <if test="place != null and place != ''">AND work_place LIKE CONCAT('%', #{place}, '%')</if>
              <if test="major != null and major != ''">AND major LIKE CONCAT('%', #{major}, '%')</if>
              <if test="nature != null and nature != ''">AND org_nature LIKE CONCAT('%', #{nature}, '%')</if>
              <if test="political != null and political != ''">AND political LIKE CONCAT('%', #{political}, '%')</if>
              <if test="level != null and level != ''">AND org_level LIKE CONCAT('%', #{level}, '%')</if>
            </where>
            </script>
            """)
    long count(@Param("keyword") String keyword,
               @Param("dept") String dept,
               @Param("edu") String edu,
               @Param("place") String place,
               @Param("major") String major,
               @Param("nature") String nature,
               @Param("political") String political,
               @Param("level") String level);

    @Select("SELECT COUNT(*) FROM job_post")
    long countAll();

    /** 学历取值清单，供前端下拉 */
    @Select("SELECT edu AS name, COUNT(*) AS value FROM job_post GROUP BY edu ORDER BY value DESC")
    List<Map<String, Object>> eduOptions();
}
