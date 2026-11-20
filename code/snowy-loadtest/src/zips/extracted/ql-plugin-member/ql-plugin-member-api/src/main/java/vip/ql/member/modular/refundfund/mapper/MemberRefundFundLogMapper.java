/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.refundfund.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;

import java.util.Date;
import java.util.List;

/**
 * 会员退款金流水Mapper
 */
public interface MemberRefundFundLogMapper extends BaseMapper<MemberRefundFundLog> {

    @Select("""
            <script>
            SELECT COUNT(*) FROM ${tableName}
             WHERE delete_flag = 'NOT_DELETE'
               <if test="userId != null">AND user_id = #{userId}</if>
               <if test="scene != null and scene != ''">AND scene = #{scene}</if>
               <if test="scene == null or scene == ''">AND scene &lt;&gt; 'WITHDRAW_CONFIRM'</if>
               <if test="flowType == 'income'">AND amount &gt; 0</if>
               <if test="flowType == 'expense'">AND amount &lt; 0</if>
               <if test="startTime != null">AND create_time &gt;= #{startTime}</if>
               <if test="endTime != null">AND create_time &lt; #{endTime}</if>
            </script>
            """)
    long countFromTable(@Param("tableName") String tableName, @Param("userId") Long userId,
                         @Param("scene") String scene, @Param("flowType") String flowType,
                         @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    @Select("""
            <script>
            SELECT id, tenant_id, user_id, cid, scene, amount, after_refund_credit, description, remark,
                   pay_method, order_id, order_no, biz_id, delete_flag, create_time, create_user,
                   update_time, update_user
              FROM ${tableName}
             WHERE delete_flag = 'NOT_DELETE'
               <if test="userId != null">AND user_id = #{userId}</if>
               <if test="scene != null and scene != ''">AND scene = #{scene}</if>
               <if test="scene == null or scene == ''">AND scene &lt;&gt; 'WITHDRAW_CONFIRM'</if>
               <if test="flowType == 'income'">AND amount &gt; 0</if>
               <if test="flowType == 'expense'">AND amount &lt; 0</if>
               <if test="startTime != null">AND create_time &gt;= #{startTime}</if>
               <if test="endTime != null">AND create_time &lt; #{endTime}</if>
             ORDER BY create_time DESC, id DESC
             LIMIT #{offset}, #{limit}
            </script>
            """)
    List<MemberRefundFundLog> selectPageFromTable(@Param("tableName") String tableName,
                                                   @Param("userId") Long userId,
                                                   @Param("scene") String scene,
                                                   @Param("flowType") String flowType,
                                                   @Param("startTime") Date startTime,
                                                   @Param("endTime") Date endTime,
                                                   @Param("offset") long offset,
                                                   @Param("limit") long limit);

    /** 充值记录合并用：不含提现确认，不含金额为 0 的流水。userIds 为空表示不限用户。 */
    @Select("""
            <script>
            SELECT COUNT(*) FROM ${tableName}
             WHERE delete_flag = 'NOT_DELETE'
               AND scene &lt;&gt; 'WITHDRAW_CONFIRM'
               AND amount &lt;&gt; 0
               <if test="userIds != null and userIds.size() &gt; 0">
                 AND user_id IN
                 <foreach collection="userIds" item="userId" open="(" separator="," close=")">#{userId}</foreach>
               </if>
               <if test="orderNo != null and orderNo != ''">
                 AND (order_no LIKE CONCAT('%', #{orderNo}, '%') OR biz_id LIKE CONCAT('%', #{orderNo}, '%'))
               </if>
            </script>
            """)
    long countForRecharge(@Param("tableName") String tableName,
                           @Param("userIds") List<Long> userIds,
                           @Param("orderNo") String orderNo);

    @Select("""
            <script>
            SELECT id, tenant_id, user_id, cid, scene, amount, after_refund_credit, description, remark,
                   pay_method, order_id, order_no, biz_id, delete_flag, create_time, create_user,
                   update_time, update_user
              FROM ${tableName}
             WHERE delete_flag = 'NOT_DELETE'
               AND scene &lt;&gt; 'WITHDRAW_CONFIRM'
               AND amount &lt;&gt; 0
               <if test="userIds != null and userIds.size() &gt; 0">
                 AND user_id IN
                 <foreach collection="userIds" item="userId" open="(" separator="," close=")">#{userId}</foreach>
               </if>
               <if test="orderNo != null and orderNo != ''">
                 AND (order_no LIKE CONCAT('%', #{orderNo}, '%') OR biz_id LIKE CONCAT('%', #{orderNo}, '%'))
               </if>
             ORDER BY create_time DESC, id DESC
             LIMIT #{limit}
            </script>
            """)
    List<MemberRefundFundLog> selectLatestForRecharge(@Param("tableName") String tableName,
                                                       @Param("userIds") List<Long> userIds,
                                                       @Param("orderNo") String orderNo,
                                                       @Param("limit") int limit);
}
