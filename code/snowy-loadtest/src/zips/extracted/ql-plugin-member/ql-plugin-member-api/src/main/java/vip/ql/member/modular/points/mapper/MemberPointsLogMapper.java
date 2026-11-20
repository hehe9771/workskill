/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.points.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import vip.ql.member.modular.points.entity.MemberPointsLog;

import java.util.Date;
import java.util.List;

/**
 * 会员积分流水Mapper
 */
public interface MemberPointsLogMapper extends BaseMapper<MemberPointsLog> {

    @Select("""
            <script>
            SELECT id, tenant_id, user_id, scene, points_change, after_points, description, remark,
                   order_id, order_no, delete_flag, create_time, create_user, update_time, update_user
              FROM ${tableName}
             WHERE delete_flag = 'NOT_DELETE'
               AND user_id = #{userId}
               <if test="scene != null and scene != ''">AND scene = #{scene}</if>
               <if test="cursorTime != null">
                 AND (create_time &lt; #{cursorTime}
                      OR (create_time = #{cursorTime} AND id &lt; #{cursorId}))
               </if>
             ORDER BY create_time DESC, id DESC
             LIMIT #{limit}
            </script>
            """)
    List<MemberPointsLog> selectCursorFromTable(@Param("tableName") String tableName,
                                                 @Param("userId") Long userId,
                                                 @Param("scene") String scene,
                                                 @Param("cursorTime") Date cursorTime,
                                                 @Param("cursorId") String cursorId,
                                                 @Param("limit") int limit);

    @Select("""
            <script>
            SELECT COUNT(*) FROM ${tableName}
             WHERE delete_flag = 'NOT_DELETE'
               <if test="userId != null and userId != ''">AND user_id = #{userId}</if>
               <if test="scene != null and scene != ''">AND scene = #{scene}</if>
               <if test="startTime != null">AND create_time &gt;= #{startTime}</if>
               <if test="endTime != null">AND create_time &lt;= #{endTime}</if>
            </script>
            """)
    long countFromTable(@Param("tableName") String tableName, @Param("userId") Long userId,
                        @Param("scene") String scene, @Param("startTime") Date startTime,
                        @Param("endTime") Date endTime);

    @Select("""
            <script>
            SELECT id, tenant_id, user_id, scene, points_change, after_points, description, remark,
                   order_id, order_no, delete_flag, create_time, create_user, update_time, update_user
              FROM ${tableName}
             WHERE delete_flag = 'NOT_DELETE'
               <if test="userId != null and userId != ''">AND user_id = #{userId}</if>
               <if test="scene != null and scene != ''">AND scene = #{scene}</if>
               <if test="startTime != null">AND create_time &gt;= #{startTime}</if>
               <if test="endTime != null">AND create_time &lt;= #{endTime}</if>
             ORDER BY create_time DESC, id DESC
             LIMIT #{offset}, #{limit}
            </script>
            """)
    List<MemberPointsLog> selectPageFromTable(@Param("tableName") String tableName,
                                               @Param("userId") Long userId,
                                               @Param("scene") String scene,
                                               @Param("startTime") Date startTime,
                                               @Param("endTime") Date endTime,
                                               @Param("offset") long offset,
                                               @Param("limit") long limit);
}
