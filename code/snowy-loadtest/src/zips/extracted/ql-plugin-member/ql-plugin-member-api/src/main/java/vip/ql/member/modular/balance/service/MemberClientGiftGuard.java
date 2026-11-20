/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.service;

import vip.ql.member.modular.balance.result.MemberBalanceGiftConfigResult;

/**
 * C 端余额转赠开关与身份白名单。
 *
 * @author lyq
 */
public interface MemberClientGiftGuard {

    String CODE_USER = "USER";

    void assertAllowed(Long loginUserId, Long fromRoleId);

    MemberBalanceGiftConfigResult giftConfig();
}
