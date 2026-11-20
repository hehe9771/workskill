/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.realname.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.member.modular.realname.param.MemberRealnameAuditParam;
import vip.ql.member.modular.realname.param.MemberRealnamePageParam;
import vip.ql.member.modular.realname.result.MemberRealnameView;

import java.util.Map;

/**
 * 会员实名服务
 *
 * @author lyq
 */
public interface MemberRealnameService {

    Page<MemberRealnameView> page(MemberRealnamePageParam param);

    void pass(MemberRealnameAuditParam param);

    void reject(MemberRealnameAuditParam param);

    /** 个人/企业认证标签卡数量 */
    Map<String, Long> countForTabs();
}
