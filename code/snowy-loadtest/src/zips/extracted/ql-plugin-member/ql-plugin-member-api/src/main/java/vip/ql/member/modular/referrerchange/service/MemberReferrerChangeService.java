/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.referrerchange.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.modular.referrerchange.entity.MemberReferrerChange;
import vip.ql.member.modular.referrerchange.param.MemberReferrerChangeAuditParam;
import vip.ql.member.modular.referrerchange.param.MemberReferrerChangePageParam;
import vip.ql.member.modular.referrerchange.result.MemberReferrerChangeView;
import vip.ql.member.modular.user.result.MemberClientProfileResult;

/**
 * 推荐人绑定与变更审核
 */
public interface MemberReferrerChangeService extends IService<MemberReferrerChange> {

    void fillProfile(MemberClientProfileResult result, Long userId);

    void bindByKeyword(Long userId, String keyword);

    void submitChange(Long userId, String keyword);

    Page<MemberReferrerChangeView> page(MemberReferrerChangePageParam param);

    void pass(MemberReferrerChangeAuditParam param);

    void reject(MemberReferrerChangeAuditParam param);

    boolean allowChangeReferrer();

    void saveAllowChangeReferrer(boolean allow);
}
