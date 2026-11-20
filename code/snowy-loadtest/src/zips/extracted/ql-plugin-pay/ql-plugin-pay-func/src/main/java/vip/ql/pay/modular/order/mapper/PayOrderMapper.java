/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import vip.ql.pay.modular.order.entity.PayOrder;

/**
 * 订单Mapper接口
 *
 * @author xuyuxiang
 **/
public interface PayOrderMapper extends BaseMapper<PayOrder> {

    @Select("SELECT * FROM PAY_ORDER WHERE id = #{id} AND delete_flag = 'NOT_DELETE' FOR UPDATE")
    PayOrder selectByIdForUpdate(@Param("id") Long id);
}
