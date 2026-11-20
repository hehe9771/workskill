/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import vip.ql.pay.modular.channel.entity.PayRouteMerchantCall;

import java.util.List;

/**
 * 支付路由商户场景次数
 */
public interface PayRouteMerchantCallMapper extends BaseMapper<PayRouteMerchantCall> {

    List<PayRouteMerchantCall> selectByRouteMerchantIdsAndScene(@Param("ids") List<Long> ids,
                                                                @Param("payScene") String payScene);

    int incrementSceneCall(@Param("id") Long id,
                           @Param("tenantId") String tenantId,
                           @Param("routeMerchantId") Long routeMerchantId,
                           @Param("payScene") String payScene);
}
