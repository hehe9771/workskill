/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.deposit.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.modular.deposit.entity.MemberDepositReturn;
import vip.ql.member.modular.deposit.param.*;

import java.io.Serializable;

/**
 * 会员押金退还服务
 *
 * @author lyq
 */
public interface MemberDepositReturnService extends IService<MemberDepositReturn> {

    Page<MemberDepositReturn> page(MemberDepositReturnPageParam pageParam);

    MemberDepositReturn detail(MemberDepositReturnIdParam idParam);

    void apply(Long userId, MemberDepositReturnApplyParam applyParam);

    void audit(MemberDepositReturnAuditParam auditParam);

    MemberDepositReturn queryEntity(Serializable id);
}
