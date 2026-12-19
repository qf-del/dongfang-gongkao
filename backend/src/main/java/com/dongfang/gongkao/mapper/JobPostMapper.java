package com.dongfang.gongkao.mapper;

import com.dongfang.gongkao.entity.JobPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 招考职位查询（2023—2027 国考招考简章）
 */
@Mapper
public interface JobPostMapper {

    String WHERE = """
            <where>
              <if test="year != null">AND year = #{year}</if>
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
              <if test="majorList != null and majorList.size() > 0">
                AND (
                <foreach collection="majorList" item="mw" separator=" OR ">major LIKE CONCAT('%', #{mw}, '%')</foreach>
                )
              </if>
              <if test="nature != null and nature != ''">AND org_nature LIKE CONCAT('%', #{nature}, '%')</if>
              <if test="political != null and political != ''">AND political LIKE CONCAT('%', #{political}, '%')</if>
              <if test="level != null and level != ''">AND org_level LIKE CONCAT('%', #{level}, '%')</if>
            </where>
            """;

    @Select("""
            <script>
            SELECT * FROM job_post
            """ + WHERE + """
            ORDER BY id
            LIMIT #{offset}, #{pageSize}
            </script>
            """)
    List<JobPost> search(@Param("year") Integer year,
                         @Param("keyword") String keyword,
                         @Param("dept") String dept,
                         @Param("edu") String edu,
                         @Param("place") String place,
                         @Param("major") String major,
                         @Param("majorList") List<String> majorList,
                         @Param("nature") String nature,
                         @Param("political") String political,
                         @Param("level") String level,
                         @Param("offset") int offset,
                         @Param("pageSize") int pageSize);

    @Select("""
            <script>
            SELECT COUNT(*) FROM job_post
            """ + WHERE + """
            </script>
            """)
    long count(@Param("year") Integer year,
               @Param("keyword") String keyword,
               @Param("dept") String dept,
               @Param("edu") String edu,
               @Param("place") String place,
               @Param("major") String major,
               @Param("majorList") List<String> majorList,
               @Param("nature") String nature,
               @Param("political") String political,
               @Param("level") String level);

    @Select("""
            <script>
            SELECT COUNT(*) FROM job_post
            <where><if test="year != null">AND year = #{year}</if></where>
            </script>
            """)
    long countByYear(@Param("year") Integer year);

    @Select("SELECT COUNT(*) FROM job_post")
    long countAll();

    /** 年度清单，供前端切换 */
    @Select("SELECT year AS name, COUNT(*) AS value FROM job_post GROUP BY year ORDER BY year DESC")
    List<Map<String, Object>> yearOptions();

    /** 学历取值清单，供前端下拉 */
    @Select("""
            <script>
            SELECT edu AS name, COUNT(*) AS value FROM job_post
            <where><if test="year != null">AND year = #{year}</if></where>
            GROUP BY edu ORDER BY value DESC
            </script>
            """)
    List<Map<String, Object>> eduOptions(@Param("year") Integer year);

    /**
     * 下拉候选：部门 / 工作地点 / 职位名称 / 专业。
     * col 由 Controller 白名单映射后传入，不接收前端原始字符串。
     */
    @Select("""
            <script>
            SELECT ${col} AS name, COUNT(*) AS value FROM job_post
            <where>
              <if test="year != null">AND year = #{year}</if>
              <if test="kw != null and kw != ''">AND ${col} LIKE CONCAT('%', #{kw}, '%')</if>
              AND ${col} IS NOT NULL AND ${col} &lt;&gt; ''
            </where>
            GROUP BY ${col}
            ORDER BY value DESC
            LIMIT #{limit}
            </script>
            """)
    List<Map<String, Object>> optionList(@Param("year") Integer year,
                                         @Param("col") String col,
                                         @Param("kw") String kw,
                                         @Param("limit") int limit);

    /** 按专业关键词统计职位数，用于「专业需求分布」 */
    @Select("""
            <script>
            SELECT COUNT(*) FROM job_post
            <where>
              <if test="year != null">AND year = #{year}</if>
              AND major LIKE CONCAT('%', #{kw}, '%')
            </where>
            </script>
            """)
    long countByMajorKw(@Param("year") Integer year, @Param("kw") String kw);
}
