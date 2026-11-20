/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;
import vip.ql.signin.api.param.SignInPackageQueryParam;
import vip.ql.signin.api.result.SignInReceivedAccountStat;
import vip.ql.signin.api.result.SignInReceivedUserStat;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.math.BigDecimal;
import java.util.List;

/**
 * 会员首单订单签到数据访问
 */
public interface MemberFirstOrderSignMapper extends BaseMapper<MemberFirstOrderSign> {

    /**
     * 入账账户：空白快照按余额，只认 SUBSIDY / COMMISSION，其余归余额。
     */
    String ACCOUNT_EXPR = """
            CASE
              WHEN UPPER(TRIM(IFNULL(NULLIF(TRIM(s.actual_account), ''), NULLIF(TRIM(IFNULL(s.lottery_account, '')), '')))) IN ('SUBSIDY', 'COMMISSION')
              THEN UPPER(TRIM(IFNULL(NULLIF(TRIM(s.actual_account), ''), NULLIF(TRIM(IFNULL(s.lottery_account, '')), ''))))
              ELSE 'BALANCE'
            END""";

    String RECEIVED_WHERE = """
            FROM member_first_order_sign s
            INNER JOIN shop_order o ON o.id = s.order_id AND o.delete_flag = 'NOT_DELETE'
            WHERE s.delete_flag = 'NOT_DELETE'
              AND (s.status IS NULL OR s.status &lt;&gt; 'CANCELLED')
              AND o.order_status = '40'
              AND o.receipt_time IS NOT NULL
              <if test="receiptTimeFrom != null">AND o.receipt_time &gt;= #{receiptTimeFrom}</if>
              <if test="receiptTimeTo != null">AND o.receipt_time &lt;= #{receiptTimeTo}</if>
            """;

    @Select("<script>SELECT " + ACCOUNT_EXPR + " AS account, "
            + "IFNULL(SUM(IFNULL(s.total_balance_amount, 0)), 0) AS amount, "
            + "COUNT(DISTINCT s.user_id) AS userCount "
            + RECEIVED_WHERE
            + " GROUP BY account</script>")
    List<SignInReceivedAccountStat> sumReceivedByAccount(SignInPackageQueryParam param);

    /** 已确认收货签到包总额。驾驶舱红包池只用这一条，避免按账户分组加重查询。 */
    @Select("<script>SELECT IFNULL(SUM(IFNULL(s.total_balance_amount, 0)), 0) "
            + RECEIVED_WHERE
            + "</script>")
    BigDecimal sumReceivedTotal(SignInPackageQueryParam param);

    @Select("<script>SELECT s.user_id AS userId, "
            + "IFNULL(SUM(IFNULL(s.total_balance_amount, 0)), 0) AS amount "
            + RECEIVED_WHERE
            + "<if test=\"userId != null\">AND s.user_id = #{userId}</if> "
            + "AND (" + ACCOUNT_EXPR + ") = #{account} "
            + "GROUP BY s.user_id HAVING amount &gt; 0</script>")
    List<SignInReceivedUserStat> sumReceivedByUser(SignInPackageQueryParam param);
}
