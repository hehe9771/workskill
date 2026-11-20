/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.signin.api.param.GrantSignPackageParam;
import vip.ql.signin.api.param.SignInChancePageParam;
import vip.ql.signin.api.param.SignInPackageQueryParam;
import vip.ql.signin.api.param.SignInUserDrawPageParam;
import vip.ql.signin.api.param.SignInUserDrawSaveParam;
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
import vip.ql.signin.api.result.SignInUserDrawResult;
import vip.ql.signin.api.result.SignInUserLotteryStatResult;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.math.BigDecimal;
import java.util.List;

/**
 * 签到红包对外 API。订单等业务插件只依赖本接口，禁止直接依赖 signin-func 内部实现。
 *
 * @author lyq
 */
public interface SignInApi {

    /**
     * 发放签到包（支付成功或确认收货，由红包规则决定；幂等：同订单同商品同体验序号已有有效包则跳过）。
     */
    void grantPackage(GrantSignPackageParam param);

    /**
     * 用户签到抽奖发奖（无账户，仅 Feign 旧调用方）。
     */
    SignInResult signIn(Long userId);

    /**
     * 用户签到抽奖发奖（指定抽奖账户；空账户抛「请选择抽奖账户」）。
     */
    SignInResult signIn(Long userId, String account);

    /**
     * 一键签到（指定抽奖账户；空账户抛「请选择抽奖账户」）。
     */
    SignInOneClickResult oneClick(Long userId, String account);

    SignInChanceSummaryResult summaryChance(Long userId);

    Page<SignInChanceItemResult> pageChance(Long userId, SignInChancePageParam param);

    SignInChanceDetailResult detailChance(Long userId, Long id);

    /**
     * 退款完成作废指定订单下的签到包。
     *
     * @param orderId    订单 ID
     * @param userIds    可能持有签到包的用户（买家 + 代付人）
     */
    void revokeByOrder(Long orderId, List<Long> userIds);

    /** 体验单按件退款：只作废该订单下指定的签到包，其余件照常签到。 */
    void revokePackages(Long orderId, List<Long> signIds);

    /**
     * 该订单是否已抽出过签到奖励（余额/券/佣金任一已发放）。
     */
    boolean hasDrawnReward(Long orderId);

    /**
     * 是否存在该订单+商品的非作废签到包（ACTIVE/COMPLETED）。
     * 确认收货发放抵扣券时用于判定支付时曾发过首单红包包。
     */
    boolean hasNonCancelledPackage(Long orderId, String productId);

    /** 签到包分页（财务看板 / 会员抽奖列表） */
    Page<MemberFirstOrderSign> pagePackages(SignInPackageQueryParam param);

    /** 签到包列表。必须带用户或订单条件，禁止无条件拉全表。 */
    List<MemberFirstOrderSign> listPackages(SignInPackageQueryParam param);

    /** 已确认收货的签到包按入账账户汇总。 */
    List<SignInReceivedAccountStat> sumReceivedByAccount(SignInPackageQueryParam param);

    /** 已确认收货的签到包总额（单值 SUM，供驾驶舱红包池）。 */
    BigDecimal sumReceivedTotal(SignInPackageQueryParam param);

    /** 已确认收货的签到包按用户汇总。account 必填。 */
    List<SignInReceivedUserStat> sumReceivedByUser(SignInPackageQueryParam param);

    /** 按订单取签到包及领取记录。orderId 为空返回空列表。 */
    List<SignInOrderPackageDetailResult> listPackageDetails(Long orderId);

    /** 按 ID 查签到包，不存在返回 null */
    MemberFirstOrderSign getPackageById(Long id);

    /** 批量用户抽奖统计（已抽余额 / 已抽次数） */
    List<SignInUserLotteryStatResult> lotteryStatsByUserIds(List<Long> userIds);

    /** 红包池汇总（总额 / 已抽 / 次数） */
    SignInPoolAggResult poolAggregate();

    /** ACTIVE 包待抽余额合计 */
    BigDecimal sumActiveRemain();

    /** 按状态计数 */
    long countByStatus(String status);

    /** ACTIVE 且有待抽余额的用户明细 */
    List<SignInActiveRemainItemResult> listActiveRemainUsers(SignInPackageQueryParam param);

    /**
     * 实物券核销：将持有人 ACTIVE 包待抽额度清零并标记 TRANSFERRED，返回划转总额。
     */
    BigDecimal transferPendingRedPacketQuota(Long holderUserId);

    /**
     * 将指定订单下 fromUser 的非作废签到包改归属到 toUser（ACTIVE/COMPLETED）。
     */
    SignInReassignResult reassignByOrder(Long orderId, Long fromUserId, Long toUserId);

    /** 用户抽奖名单分页 */
    Page<SignInUserDrawResult> pageUserDraw(SignInUserDrawPageParam param);

    /** 保存用户抽奖名单（user_id 已存在则更新覆盖/时点/昵称） */
    void saveUserDraw(SignInUserDrawSaveParam param);

    /** 删除用户抽奖名单 */
    void deleteUserDraw(SignInUserDrawSaveParam param);
}
