/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.referrer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.team.result.MemberRebindResult;
import vip.ql.member.modular.user.param.MemberUserBindReferrerParam;

/**
 * 会员推荐人服务
 *
 * @author lyq
 */
public interface MemberReferrerService extends IService<MemberReferrer> {

    MemberRebindResult bindReferrer(MemberUserBindReferrerParam param);

    /**
     * 是否已有推广上级：存在 MemberReferrer 且 parentUserId 非空。
     */
    boolean hasParent(Long userId);

    /**
     * 无上级时绑定；已有上级或绑定失败返回 false，不抛给调用方。
     */
    boolean bindIfAbsent(Long userId, Long parentUserId);
}
