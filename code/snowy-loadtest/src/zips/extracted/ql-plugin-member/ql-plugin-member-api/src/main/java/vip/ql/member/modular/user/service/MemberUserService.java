/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.param.MemberUserCashPageParam;
import vip.ql.member.modular.user.param.MemberUserCommissionPageParam;
import vip.ql.member.modular.user.param.MemberUserCursorParam;
import vip.ql.member.modular.user.param.MemberUserLotteryDetailParam;
import vip.ql.member.modular.user.param.MemberUserLotteryPageParam;
import vip.ql.member.modular.user.param.MemberUserPageParam;
import vip.ql.member.modular.user.result.MemberUserCashPageResult;
import vip.ql.member.modular.user.result.MemberUserCommissionItemResult;
import vip.ql.member.modular.user.result.MemberUserCursorResult;
import vip.ql.member.modular.user.result.MemberUserBriefResult;
import vip.ql.member.modular.user.result.MemberUserDetailResult;
import vip.ql.member.modular.user.result.MemberUserLotteryDetailResult;
import vip.ql.member.modular.user.result.MemberUserLotteryItemResult;
import vip.ql.member.modular.user.result.MemberUserAssetStatResult;
import vip.ql.member.modular.user.result.MemberUserLotteryStatResult;
import vip.ql.order.modular.manage.param.ShopOrderPageParam;
import vip.ql.order.modular.manage.result.ShopOrderManagePageWrapResult;

/**
 * 会员Service接口
 *
 * @author lyq
 */
public interface MemberUserService extends IService<MemberUserExt> {

    Page<MemberUserExt> page(MemberUserPageParam pageParam);

    void export(MemberUserPageParam pageParam, HttpServletResponse response) throws IOException;

    /**
     * 会员列表游标分页：按 create_time+id 稳定翻页，避免深 OFFSET。
     */
    MemberUserCursorResult cursorPage(MemberUserCursorParam cursorParam);

    /**
     * 仅返回符合筛选条件的会员总数（不做订单/佣金等富化，供统计卡片使用）。
     */
    long count(MemberUserPageParam pageParam);

    MemberUserDetailResult detail(Long userId);

    /**
     * 按用户编码查询会员摘要。只认 cid，不把雪花主键当编码。
     */
    MemberUserBriefResult briefByCid(String cid);

    MemberUserCashPageResult cashPage(MemberUserCashPageParam pageParam);

    Page<MemberUserCommissionItemResult> commissionPage(MemberUserCommissionPageParam pageParam);

    ShopOrderManagePageWrapResult pointsExchangePage(ShopOrderPageParam pageParam);

    Page<MemberUserLotteryItemResult> lotteryPage(MemberUserLotteryPageParam pageParam);

    MemberUserLotteryDetailResult lotteryDetail(MemberUserLotteryDetailParam param);

    /**
     * 当前页会员的已抽奖金额与抽奖次数。列表接口不再等待签到服务。
     */
    List<MemberUserLotteryStatResult> lotteryStats(List<Long> userIds);

    /**
     * 当前页会员的青元宝与现金收益。账户在广告侧，不阻塞会员分页。
     */
    List<MemberUserAssetStatResult> assetStats(List<Long> userIds);
}
