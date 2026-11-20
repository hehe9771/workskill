/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.enterprise.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.member.modular.enterprise.param.MemberEnterpriseAuditParam;
import vip.ql.member.modular.enterprise.param.MemberEnterprisePageParam;
import vip.ql.member.modular.enterprise.result.MemberEnterpriseView;

/**
 * 会员企业服务
 *
 * @author lyq
 */
public interface MemberEnterpriseService {

    Page<MemberEnterpriseView> page(MemberEnterprisePageParam param);

    void pass(MemberEnterpriseAuditParam param);

    void reject(MemberEnterpriseAuditParam param);
}
