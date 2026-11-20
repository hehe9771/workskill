/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.rechargefund.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import vip.ql.member.modular.rechargefund.entity.MemberRechargeFundLog;

import java.math.BigDecimal;

/**
 * 会员充值金流水Mapper
 */
public interface MemberRechargeFundLogMapper extends BaseMapper<MemberRechargeFundLog> {

    /**
     * 复活已作废的流水。冻结按 scene+bizId 做唯一键，作废后重新冻结复用同一业务号时改写这一行，
     * 不再插新行，避免命中唯一键。
     */
    @Update("UPDATE member_recharge_fund_log SET delete_flag = 'NOT_DELETE', user_id = #{userId}, "
            + "tenant_id = #{tenantId}, cid = #{cid}, amount = #{amount}, "
            + "after_recharge_credit = #{afterRechargeCredit}, description = #{description}, remark = #{remark}, "
            + "order_id = #{orderId}, order_no = #{orderNo}, pay_method = #{payMethod}, "
            + "create_time = NOW(), update_time = NOW() "
            + "WHERE scene = #{scene} AND biz_id = #{bizId} AND delete_flag = 'DELETED'")
    int reviveVoided(@Param("userId") Long userId, @Param("tenantId") String tenantId, @Param("cid") Integer cid,
                     @Param("scene") String scene, @Param("amount") BigDecimal amount,
                     @Param("afterRechargeCredit") BigDecimal afterRechargeCredit,
                     @Param("description") String description, @Param("remark") String remark,
                     @Param("orderId") Long orderId, @Param("orderNo") String orderNo,
                     @Param("bizId") String bizId, @Param("payMethod") String payMethod);
}
