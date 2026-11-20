/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.address.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.modular.address.entity.MemberUserAddress;
import vip.ql.member.modular.address.param.MemberUserAddressAddParam;
import vip.ql.member.modular.address.param.MemberUserAddressEditParam;
import vip.ql.member.modular.address.param.MemberUserAddressIdParam;
import vip.ql.member.modular.address.param.MemberUserAddressPageParam;

import java.io.Serializable;
import java.util.List;

/**
 * 会员收货地址Service接口
 *
 * @author lyq
 */
public interface MemberUserAddressService extends IService<MemberUserAddress> {

    Page<MemberUserAddress> page(MemberUserAddressPageParam pageParam);

    void add(MemberUserAddressAddParam addParam);

    void edit(MemberUserAddressEditParam editParam);

    void delete(List<MemberUserAddressIdParam> idParamList);

    MemberUserAddress detail(MemberUserAddressIdParam idParam);

    MemberUserAddress queryEntity(Serializable id);

    List<MemberUserAddress> clientList(Long userId);

    void clientAdd(Long userId, MemberUserAddressAddParam addParam);

    void clientEdit(Long userId, MemberUserAddressEditParam editParam);

    void clientDelete(Long userId, List<MemberUserAddressIdParam> idParamList);
}
