/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import vip.ql.biz.modular.paymethod.result.PayMethodReceiptAggRow;

import java.util.Date;
import java.util.List;

/**
 * 支付方式收款汇总查询
 */
public interface PayMethodReceiptMapper {

    @Select("""
            SELECT pay_type AS code,
                   IFNULL(SUM(pay_amount), 0) AS amount,
                   COUNT(1) AS count
            FROM shop_order
            WHERE pay_status = '20'
              AND delete_flag = 'NOT_DELETE'
              AND pay_time >= #{startTime}
              AND pay_time <= #{endTime}
            GROUP BY pay_type
            """)
    List<PayMethodReceiptAggRow> sumShopOrderByPayType(@Param("startTime") Date startTime,
                                                         @Param("endTime") Date endTime);

    @Select("""
            SELECT pay_method AS code,
                   IFNULL(SUM(pay_amount), 0) AS amount,
                   COUNT(1) AS count
            FROM biz_role_payment
            WHERE delete_flag = 'NOT_DELETE'
              AND create_time >= #{startTime}
              AND create_time <= #{endTime}
            GROUP BY pay_method
            """)
    List<PayMethodReceiptAggRow> sumRolePaymentByPayMethod(@Param("startTime") Date startTime,
                                                            @Param("endTime") Date endTime);
}
