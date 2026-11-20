/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.cart.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.modular.cart.entity.MemberUserCart;
import vip.ql.member.modular.cart.param.MemberUserCartAddParam;
import vip.ql.member.modular.cart.param.MemberUserCartEditParam;
import vip.ql.member.modular.cart.param.MemberUserCartIdParam;
import vip.ql.member.modular.cart.result.MemberUserCartCheckoutResult;

import java.io.Serializable;
import java.util.List;

/**
 * 购物车Service接口
 *
 * @author lyq
 */
public interface MemberUserCartService extends IService<MemberUserCart> {

    List<MemberUserCart> listByUser(Long userId);

    MemberUserCartCheckoutResult checkout(Long userId, List<Long> cartIds);

    void add(Long userId, MemberUserCartAddParam addParam);

    void edit(Long userId, MemberUserCartEditParam editParam);

    void delete(Long userId, List<MemberUserCartIdParam> idParamList);

    MemberUserCart queryEntity(Serializable id);
}
