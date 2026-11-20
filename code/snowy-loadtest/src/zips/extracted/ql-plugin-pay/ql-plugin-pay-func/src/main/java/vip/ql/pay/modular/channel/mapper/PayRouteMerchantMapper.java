/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import vip.ql.pay.modular.channel.entity.PayRouteMerchant;

/**
 * 支付RouteMerchant数据访问
 */
public interface PayRouteMerchantMapper extends BaseMapper<PayRouteMerchant> {

    @Update("UPDATE PAY_ROUTE_MERCHANT SET CALL_COUNT = IFNULL(CALL_COUNT, 0) + 1 WHERE ID = #{id}")
    int incrementCallCount(@Param("id") Long id);
}
