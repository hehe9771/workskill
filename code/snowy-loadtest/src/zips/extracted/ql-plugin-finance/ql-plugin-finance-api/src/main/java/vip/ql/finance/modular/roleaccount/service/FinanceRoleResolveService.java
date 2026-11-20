/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.service;

import vip.ql.biz.modular.investment.entity.BizRole;

import java.util.List;

/**
 * 分佣角色编码与 biz_role 解析
 * @author lyq
 */
public interface FinanceRoleResolveService {

    /**
     * 根据用户与分佣角色编码解析 biz_role.id
     */
    Long resolveRoleId(Long userId, String allocRoleCode);

    /**
     * 分佣角色编码对应的角色编码列表
     */
    List<String> beneficiaryCodesForAllocRole(String allocRoleCode);

    /**
     * 业务角色编码对应的分佣角色码。收益列表用它把待入账明细归到对应角色。
     */
    List<String> allocRoleCodesForBeneficiary(String beneficiaryCode);

    /**
     * 校验角色归属当前用户且为可用状态
     */
    BizRole requireOwnedActiveRole(Long userId, Long roleId);
}
