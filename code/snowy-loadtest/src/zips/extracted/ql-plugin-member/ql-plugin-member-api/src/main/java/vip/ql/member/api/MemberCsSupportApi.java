/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api;

import vip.ql.member.api.result.MemberCsSnapshotResult;

import java.util.List;

/**
 * 客服对会员域依赖（会话右侧资料），由 biz 侧实现，cs-app 经 Feign 调用。
 *
 * @author lyq
 */
public interface MemberCsSupportApi {

    MemberCsSnapshotResult memberSnapshot(Long userId);

    List<MemberCsSnapshotResult> memberSnapshotBatch(List<Long> userIds);

    void updateNickname(Long userId, String nickname);
}
