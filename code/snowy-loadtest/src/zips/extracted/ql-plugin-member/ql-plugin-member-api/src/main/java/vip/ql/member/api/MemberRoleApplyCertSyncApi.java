/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api;

import vip.ql.member.api.param.MemberRoleApplyCertSyncParam;

/**
 * 会员角色申请CertSync跨服务 API
 *
 * @author lyq
 */
public interface MemberRoleApplyCertSyncApi {

    void sync(MemberRoleApplyCertSyncParam param);
}
