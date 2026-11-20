package vip.ql.signin.modular.packagesign.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

/**
 * 云众余额流水。只给余额签到汇总「抽中:红包获得」，补贴券和佣金不读这张表。
 */
public interface LegacyYzBalanceMapper {

    @InterceptorIgnore(tenantLine = "true")
    @Select("""
            SELECT IFNULL(SUM(b.change_money), 0)
            FROM ims_yz_balance b
            INNER JOIN CLIENT_USER u ON u.CID = b.member_id
            WHERE u.ID = #{userId}
              AND u.DELETE_FLAG = 'NOT_DELETE'
              AND b.remark LIKE '%抽中:红包获得%'
            """)
    BigDecimal sumRedPacketByUserId(@Param("userId") Long userId);
}
