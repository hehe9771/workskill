/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.context;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.signin.api.SignInApi;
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
import vip.ql.signin.feign.SignInFeign;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.math.BigDecimal;
import java.util.List;

/**
 * SignInApi 上下文：非 signin-app 进程内通过 Feign 访问 ql-signin-app。
 * @Primary：SignInFeign 亦实现 SignInApi，须优先本 ContextBean。
 *
 * @author lyq
 */
@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "signInApiProvider")
public class SignInApiContextBean implements SignInApi {

    private final SignInFeign signInFeign;

    @Override
    public void grantPackage(GrantSignPackageParam param) {
        signInFeign.grantPackage(param);
    }

    @Override
    public SignInResult signIn(Long userId) {
        return signInFeign.signIn(userId);
    }

    @Override
    public SignInResult signIn(Long userId, String account) {
        return signInFeign.signIn(userId, account);
    }

    @Override
    public SignInOneClickResult oneClick(Long userId, String account) {
        return signInFeign.oneClick(userId, account);
    }

    @Override
    public SignInChanceSummaryResult summaryChance(Long userId) {
        return signInFeign.summaryChance(userId);
    }

    @Override
    public Page<SignInChanceItemResult> pageChance(Long userId, SignInChancePageParam param) {
        return signInFeign.pageChance(userId, param);
    }

    @Override
    public SignInChanceDetailResult detailChance(Long userId, Long id) {
        return signInFeign.detailChance(userId, id);
    }

    @Override
    public void revokeByOrder(Long orderId, List<Long> userIds) {
        signInFeign.revokeByOrder(orderId, userIds);
    }

    @Override
    public void revokePackages(Long orderId, List<Long> signIds) {
        signInFeign.revokePackages(orderId, signIds);
    }

    @Override
    public boolean hasDrawnReward(Long orderId) {
        return signInFeign.hasDrawnReward(orderId);
    }

    @Override
    public boolean hasNonCancelledPackage(Long orderId, String productId) {
        return signInFeign.hasNonCancelledPackage(orderId, productId);
    }

    @Override
    public Page<MemberFirstOrderSign> pagePackages(SignInPackageQueryParam param) {
        return signInFeign.pagePackages(param);
    }

    @Override
    public List<MemberFirstOrderSign> listPackages(SignInPackageQueryParam param) {
        return signInFeign.listPackages(param);
    }

    @Override
    public List<SignInReceivedAccountStat> sumReceivedByAccount(SignInPackageQueryParam param) {
        return signInFeign.sumReceivedByAccount(param);
    }

    @Override
    public BigDecimal sumReceivedTotal(SignInPackageQueryParam param) {
        return signInFeign.sumReceivedTotal(param);
    }

    @Override
    public List<SignInReceivedUserStat> sumReceivedByUser(SignInPackageQueryParam param) {
        return signInFeign.sumReceivedByUser(param);
    }

    @Override
    public List<SignInOrderPackageDetailResult> listPackageDetails(Long orderId) {
        return signInFeign.listPackageDetails(orderId);
    }

    @Override
    public MemberFirstOrderSign getPackageById(Long id) {
        return signInFeign.getPackageById(id);
    }

    @Override
    public List<SignInUserLotteryStatResult> lotteryStatsByUserIds(List<Long> userIds) {
        return signInFeign.lotteryStatsByUserIds(userIds);
    }

    @Override
    public SignInPoolAggResult poolAggregate() {
        return signInFeign.poolAggregate();
    }

    @Override
    public BigDecimal sumActiveRemain() {
        return signInFeign.sumActiveRemain();
    }

    @Override
    public long countByStatus(String status) {
        return signInFeign.countByStatus(status);
    }

    @Override
    public List<SignInActiveRemainItemResult> listActiveRemainUsers(SignInPackageQueryParam param) {
        return signInFeign.listActiveRemainUsers(param);
    }

    @Override
    public BigDecimal transferPendingRedPacketQuota(Long holderUserId) {
        return signInFeign.transferPendingRedPacketQuota(holderUserId);
    }

    @Override
    public SignInReassignResult reassignByOrder(Long orderId, Long fromUserId, Long toUserId) {
        return signInFeign.reassignByOrder(orderId, fromUserId, toUserId);
    }

    @Override
    public Page<SignInUserDrawResult> pageUserDraw(SignInUserDrawPageParam param) {
        return signInFeign.pageUserDraw(param);
    }

    @Override
    public void saveUserDraw(SignInUserDrawSaveParam param) {
        signInFeign.saveUserDraw(param);
    }

    @Override
    public void deleteUserDraw(SignInUserDrawSaveParam param) {
        signInFeign.deleteUserDraw(param);
    }
}
