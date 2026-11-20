/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.provider;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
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
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.service.SignInPackageService;
import vip.ql.signin.modular.userdraw.service.MemberSignInUserDrawService;

import java.math.BigDecimal;
import java.util.List;

/**
 * 签到红包 API 实现。须 @Primary：SignInFeign 也 extends SignInApi，避免业务注入到 Feign 代理导致自调用死循环。
 *
 * @author lyq
 */
@Service
@Primary
public class SignInApiProvider implements SignInApi {

    @Resource
    private SignInPackageService signInPackageService;
    @Resource
    private MemberSignInUserDrawService memberSignInUserDrawService;

    @Override
    public void grantPackage(GrantSignPackageParam param) {
        signInPackageService.grantPackage(param);
    }

    @Override
    public SignInResult signIn(Long userId) {
        return signInPackageService.signIn(userId);
    }

    @Override
    public SignInResult signIn(Long userId, String account) {
        return signInPackageService.signIn(userId, account);
    }

    @Override
    public SignInOneClickResult oneClick(Long userId, String account) {
        return signInPackageService.oneClick(userId, account);
    }

    @Override
    public SignInChanceSummaryResult summaryChance(Long userId) {
        return signInPackageService.summaryChance(userId);
    }

    @Override
    public Page<SignInChanceItemResult> pageChance(Long userId, SignInChancePageParam param) {
        return signInPackageService.pageChance(userId, param);
    }

    @Override
    public SignInChanceDetailResult detailChance(Long userId, Long id) {
        return signInPackageService.detailChance(userId, id);
    }

    @Override
    public void revokeByOrder(Long orderId, List<Long> userIds) {
        signInPackageService.revokeByOrder(orderId, userIds);
    }

    @Override
    public void revokePackages(Long orderId, List<Long> signIds) {
        signInPackageService.revokePackages(orderId, signIds);
    }

    @Override
    public boolean hasDrawnReward(Long orderId) {
        return signInPackageService.hasDrawnReward(orderId);
    }

    @Override
    public boolean hasNonCancelledPackage(Long orderId, String productId) {
        return signInPackageService.hasNonCancelledPackage(orderId, productId);
    }

    @Override
    public Page<MemberFirstOrderSign> pagePackages(SignInPackageQueryParam param) {
        return signInPackageService.pagePackages(param);
    }

    @Override
    public List<MemberFirstOrderSign> listPackages(SignInPackageQueryParam param) {
        return signInPackageService.listPackages(param);
    }

    @Override
    public List<SignInReceivedAccountStat> sumReceivedByAccount(SignInPackageQueryParam param) {
        return signInPackageService.sumReceivedByAccount(param);
    }

    @Override
    public BigDecimal sumReceivedTotal(SignInPackageQueryParam param) {
        return signInPackageService.sumReceivedTotal(param);
    }

    @Override
    public List<SignInReceivedUserStat> sumReceivedByUser(SignInPackageQueryParam param) {
        return signInPackageService.sumReceivedByUser(param);
    }

    @Override
    public List<SignInOrderPackageDetailResult> listPackageDetails(Long orderId) {
        return signInPackageService.listPackageDetails(orderId);
    }

    @Override
    public MemberFirstOrderSign getPackageById(Long id) {
        return signInPackageService.getPackageById(id);
    }

    @Override
    public List<SignInUserLotteryStatResult> lotteryStatsByUserIds(List<Long> userIds) {
        return signInPackageService.lotteryStatsByUserIds(userIds);
    }

    @Override
    public SignInPoolAggResult poolAggregate() {
        return signInPackageService.poolAggregate();
    }

    @Override
    public BigDecimal sumActiveRemain() {
        return signInPackageService.sumActiveRemain();
    }

    @Override
    public long countByStatus(String status) {
        return signInPackageService.countByStatus(status);
    }

    @Override
    public List<SignInActiveRemainItemResult> listActiveRemainUsers(SignInPackageQueryParam param) {
        return signInPackageService.listActiveRemainUsers(param);
    }

    @Override
    public BigDecimal transferPendingRedPacketQuota(Long holderUserId) {
        return signInPackageService.transferPendingRedPacketQuota(holderUserId);
    }

    @Override
    public SignInReassignResult reassignByOrder(Long orderId, Long fromUserId, Long toUserId) {
        return signInPackageService.reassignByOrder(orderId, fromUserId, toUserId);
    }

    @Override
    public Page<SignInUserDrawResult> pageUserDraw(SignInUserDrawPageParam param) {
        return memberSignInUserDrawService.page(param);
    }

    @Override
    public void saveUserDraw(SignInUserDrawSaveParam param) {
        memberSignInUserDrawService.save(param);
    }

    @Override
    public void deleteUserDraw(SignInUserDrawSaveParam param) {
        memberSignInUserDrawService.delete(param);
    }
}
