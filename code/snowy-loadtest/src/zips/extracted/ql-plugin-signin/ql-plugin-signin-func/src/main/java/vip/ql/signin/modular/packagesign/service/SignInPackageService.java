/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.signin.api.param.GrantSignPackageParam;
import vip.ql.signin.api.param.SignInChancePageParam;
import vip.ql.signin.api.param.SignInPackageQueryParam;
import vip.ql.signin.api.result.SignInActiveRemainItemResult;
import vip.ql.signin.api.result.SignInChanceDetailResult;
import vip.ql.signin.api.result.SignInChanceItemResult;
import vip.ql.signin.api.result.SignInChanceSummaryResult;
import vip.ql.signin.api.result.SignInOneClickResult;
import vip.ql.signin.api.result.SignInOrderPackageDetailResult;
import vip.ql.signin.api.result.SignInPoolAggResult;
import vip.ql.signin.api.result.SignInReceivedAccountStat;
import vip.ql.signin.api.result.SignInReceivedUserStat;
import vip.ql.signin.api.result.SignInReassignResult;
import vip.ql.signin.api.result.SignInResult;
import vip.ql.signin.api.result.SignInUserLotteryStatResult;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.math.BigDecimal;
import java.util.List;

/**
 * 签到包领域服务：发放、签到抽奖、退款作废、管理查询。
 *
 * @author lyq
 */
public interface SignInPackageService {

    void grantPackage(GrantSignPackageParam param);

    SignInResult signIn(Long userId);

    SignInResult signIn(Long userId, String account);

    SignInOneClickResult oneClick(Long userId, String account);

    SignInChanceSummaryResult summaryChance(Long userId);

    Page<SignInChanceItemResult> pageChance(Long userId, SignInChancePageParam param);

    SignInChanceDetailResult detailChance(Long userId, Long id);

    void revokeByOrder(Long orderId, List<Long> userIds);

    void revokePackages(Long orderId, List<Long> signIds);

    boolean hasDrawnReward(Long orderId);

    /** 是否存在 orderId+productId 且 status != CANCELLED 的签到包。 */
    boolean hasNonCancelledPackage(Long orderId, String productId);

    Page<MemberFirstOrderSign> pagePackages(SignInPackageQueryParam param);

    List<MemberFirstOrderSign> listPackages(SignInPackageQueryParam param);

    List<SignInReceivedAccountStat> sumReceivedByAccount(SignInPackageQueryParam param);

    BigDecimal sumReceivedTotal(SignInPackageQueryParam param);

    List<SignInReceivedUserStat> sumReceivedByUser(SignInPackageQueryParam param);

    /** 按订单取签到包及领取记录。orderId 为空返回空列表。 */
    List<SignInOrderPackageDetailResult> listPackageDetails(Long orderId);

    MemberFirstOrderSign getPackageById(Long id);

    List<SignInUserLotteryStatResult> lotteryStatsByUserIds(List<Long> userIds);

    SignInPoolAggResult poolAggregate();

    BigDecimal sumActiveRemain();

    long countByStatus(String status);

    List<SignInActiveRemainItemResult> listActiveRemainUsers(SignInPackageQueryParam param);

    BigDecimal transferPendingRedPacketQuota(Long holderUserId);

    SignInReassignResult reassignByOrder(Long orderId, Long fromUserId, Long toUserId);
}
