/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 会员余额转账 Mapper
 */
public interface MemberBalanceTransferMapper extends BaseMapper<MemberBalanceTransfer> {

    @Select("""
            SELECT IFNULL(SUM(service_fee), 0)
              FROM member_balance_transfer
             WHERE delete_flag = 'NOT_DELETE'
               AND status = 'SUCCESS'
               AND finish_time >= #{start}
               AND finish_time <= #{end}
            """)
    BigDecimal sumSuccessServiceFeeBetween(@Param("start") Date start, @Param("end") Date end);

    @Select("""
            SELECT IFNULL(SUM(service_fee), 0)
              FROM member_balance_transfer
             WHERE delete_flag = 'NOT_DELETE' AND status = 'SUCCESS'
            """)
    BigDecimal sumSuccessServiceFee();
}
