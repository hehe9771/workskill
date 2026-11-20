/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.address.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.modular.address.entity.MemberUserAddressLog;

import java.util.List;

/**
 * 会员收货地址操作记录
 */
public interface MemberUserAddressLogService extends IService<MemberUserAddressLog> {

    void saveLog(MemberUserAddressLog log);

    List<MemberUserAddressLog> listByUserId(Long userId);
}
