/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 会员余额流水Mapper
 */
public interface MemberBalanceLogMapper extends BaseMapper<MemberBalanceLog> {

    @Select("""
            <script>
            SELECT id, tenant_id, user_id, scene, amount, after_balance, description, remark,
                   order_id, order_no, delete_flag, create_time, create_user, update_time, update_user
              FROM ${tableName}
             WHERE delete_flag = 'NOT_DELETE'
               AND user_id = #{userId}
               <if test="scene != null and scene != ''">AND scene = #{scene}</if>
               <if test="scene == null or scene == ''">AND scene &lt;&gt; 'WITHDRAW_CONFIRM'</if>
               <if test="cursorTime != null">
                 AND (create_time &lt; #{cursorTime}
                      OR (create_time = #{cursorTime} AND id &lt; #{cursorId}))
               </if>
             ORDER BY create_time DESC, id DESC
             LIMIT #{limit}
            </script>
            """)
    List<MemberBalanceLog> selectCursorFromTable(@Param("tableName") String tableName,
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
               <if test="scene == null or scene == ''">AND scene &lt;&gt; 'WITHDRAW_CONFIRM'</if>
               <if test="startTime != null">AND create_time &gt;= #{startTime}</if>
               <if test="endTime != null">AND create_time &lt;= #{endTime}</if>
               <if test="orderKeyword != null and orderKeyword != ''">AND (order_id = #{orderKeyword} OR order_no = #{orderKeyword})</if>
            </script>
            """)
    long countFromTable(@Param("tableName") String tableName, @Param("userId") Long userId,
                        @Param("scene") String scene, @Param("startTime") Date startTime,
                        @Param("endTime") Date endTime, @Param("orderKeyword") String orderKeyword);

    @Select("""
            <script>
            SELECT id, tenant_id, user_id, scene, amount, after_balance, description, remark,
                   order_id, order_no, delete_flag, create_time, create_user, update_time, update_user
              FROM ${tableName}
             WHERE delete_flag = 'NOT_DELETE'
               <if test="userId != null and userId != ''">AND user_id = #{userId}</if>
               <if test="scene != null and scene != ''">AND scene = #{scene}</if>
               <if test="scene == null or scene == ''">AND scene &lt;&gt; 'WITHDRAW_CONFIRM'</if>
               <if test="startTime != null">AND create_time &gt;= #{startTime}</if>
               <if test="endTime != null">AND create_time &lt;= #{endTime}</if>
               <if test="orderKeyword != null and orderKeyword != ''">AND (order_id = #{orderKeyword} OR order_no = #{orderKeyword})</if>
             ORDER BY create_time DESC, id DESC
             LIMIT #{offset}, #{limit}
            </script>
            """)
    List<MemberBalanceLog> selectPageFromTable(@Param("tableName") String tableName,
                                                @Param("userId") Long userId,
                                                @Param("scene") String scene,
                                                @Param("startTime") Date startTime,
                                                @Param("endTime") Date endTime,
                                                @Param("orderKeyword") String orderKeyword,
                                                @Param("offset") long offset,
                                                @Param("limit") long limit);

    @Select("""
            <script>
            SELECT id, order_id, after_balance, remark
              FROM ${tableName}
             WHERE delete_flag = 'NOT_DELETE'
               AND order_id IN
               <foreach collection="orderIds" item="orderId" open="(" separator="," close=")">#{orderId}</foreach>
            </script>
            """)
    List<MemberBalanceLog> selectByOrderIds(@Param("tableName") String tableName,
                                             @Param("orderIds") List<Long> orderIds);

    /**
     * 近十二个月资金趋势：一次按月 SUM 正数流水，避免逐月扫 member_balance_log。
     * 依赖覆盖索引 idx_mbl_tenant_del_ctime_amt (tenant_id, delete_flag, create_time, amount)。
     */
    @Select("""
            SELECT DATE_FORMAT(create_time, '%Y-%m') AS ym,
                   IFNULL(SUM(CASE WHEN amount > 0 THEN amount ELSE 0 END), 0) AS total
              FROM member_balance_log FORCE INDEX (idx_mbl_tenant_del_ctime_amt)
             WHERE delete_flag = 'NOT_DELETE'
               AND create_time >= #{start}
               AND create_time <= #{end}
             GROUP BY DATE_FORMAT(create_time, '%Y-%m')
            """)
    List<Map<String, Object>> sumPositiveAmountGroupByMonth(@Param("start") Date start, @Param("end") Date end);
}
