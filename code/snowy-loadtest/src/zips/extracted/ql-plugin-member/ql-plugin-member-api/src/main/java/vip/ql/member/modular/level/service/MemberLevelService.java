/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.level.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.modular.level.entity.MemberLevel;
import vip.ql.member.modular.level.param.MemberLevelAddParam;
import vip.ql.member.modular.level.param.MemberLevelEditParam;
import vip.ql.member.modular.level.param.MemberLevelIdParam;
import vip.ql.member.modular.level.param.MemberLevelPageParam;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 会员等级服务
 *
 * @author lyq
 */
public interface MemberLevelService extends IService<MemberLevel> {

    Page<MemberLevel> page(MemberLevelPageParam param);

    List<MemberLevel> selector();

    void add(MemberLevelAddParam param);

    void edit(MemberLevelEditParam param);

    void delete(List<MemberLevelIdParam> params);

    MemberLevel detail(MemberLevelIdParam param);

    MemberLevel queryEntity(Serializable id);

    MemberLevel getEnabledByCode(String levelCode);

    BigDecimal getDiscountRate(String levelCode);

    /**
     * 按已支付商城订单、复购订单与招商对赌进度重新评估会员等级，仅升不降。
     */
    MemberLevel evaluateUserLevel(Long userId);
}
