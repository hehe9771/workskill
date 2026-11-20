/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.feign.provider;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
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
 * 签到 Feign 服务端（部署于 ql-signin-app）。
 * 必须按名称注入本地 signInApiProvider：SignInFeign 继承 SignInApi，裸注入会拿到 Feign 代理，
 * 形成本机自调用死循环并拖垮 Tomcat（连带 /order/client/pay 无响应）。
 *
 * @author lyq
 */
@RestController
public class SignInFeignProvider implements SignInFeign {

    @Resource(name = "signInApiProvider")
    private SignInApi signInApi;

    @Override
    public void grantPackage(GrantSignPackageParam param) {
        signInApi.grantPackage(param);
    }

    @Override
    public SignInResult signIn(Long userId) {
        return signInApi.signIn(userId);
    }

    @Override
    public SignInResult signIn(Long userId, String account) {
        return signInApi.signIn(userId, account);
    }

    @Override
    public SignInOneClickResult oneClick(Long userId, String account) {
        return signInApi.oneClick(userId, account);
    }

    @Override
    public SignInChanceSummaryResult summaryChance(Long userId) {
        return signInApi.summaryChance(userId);
    }

    @Override
    public Page<SignInChanceItemResult> pageChance(Long userId, SignInChancePageParam param) {
        return signInApi.pageChance(userId, param);
    }

    @Override
    public SignInChanceDetailResult detailChance(Long userId, Long id) {
        return signInApi.detailChance(userId, id);
    }

    @Override
    public void revokeByOrder(Long orderId, List<Long> userIds) {
        signInApi.revokeByOrder(orderId, userIds);
    }

    @Override
    public void revokePackages(Long orderId, List<Long> signIds) {
        signInApi.revokePackages(orderId, signIds);
    }

    @Override
    public boolean hasDrawnReward(Long orderId) {
        return signInApi.hasDrawnReward(orderId);
    }

    @Override
    public boolean hasNonCancelledPackage(Long orderId, String productId) {
        return signInApi.hasNonCancelledPackage(orderId, productId);
    }

    @Override
    public Page<MemberFirstOrderSign> pagePackages(SignInPackageQueryParam param) {
        return signInApi.pagePackages(param);
    }

    @Override
    public List<MemberFirstOrderSign> listPackages(SignInPackageQueryParam param) {
        return signInApi.listPackages(param);
    }

    @Override
    public List<SignInReceivedAccountStat> sumReceivedByAccount(SignInPackageQueryParam param) {
        return signInApi.sumReceivedByAccount(param);
    }

    @Override
    public BigDecimal sumReceivedTotal(SignInPackageQueryParam param) {
        return signInApi.sumReceivedTotal(param);
    }

    @Override
    public List<SignInReceivedUserStat> sumReceivedByUser(SignInPackageQueryParam param) {
        return signInApi.sumReceivedByUser(param);
    }

    @Override
    public List<SignInOrderPackageDetailResult> listPackageDetails(Long orderId) {
        return signInApi.listPackageDetails(orderId);
    }

    @Override
    public MemberFirstOrderSign getPackageById(Long id) {
        return signInApi.getPackageById(id);
    }

    @Override
    public List<SignInUserLotteryStatResult> lotteryStatsByUserIds(List<Long> userIds) {
        return signInApi.lotteryStatsByUserIds(userIds);
    }

    @Override
    public SignInPoolAggResult poolAggregate() {
        return signInApi.poolAggregate();
    }

    @Override
    public BigDecimal sumActiveRemain() {
        return signInApi.sumActiveRemain();
    }

    @Override
    public long countByStatus(String status) {
        return signInApi.countByStatus(status);
    }

    @Override
    public List<SignInActiveRemainItemResult> listActiveRemainUsers(SignInPackageQueryParam param) {
        return signInApi.listActiveRemainUsers(param);
    }

    @Override
    public BigDecimal transferPendingRedPacketQuota(Long holderUserId) {
        return signInApi.transferPendingRedPacketQuota(holderUserId);
    }

    @Override
    public SignInReassignResult reassignByOrder(Long orderId, Long fromUserId, Long toUserId) {
        return signInApi.reassignByOrder(orderId, fromUserId, toUserId);
    }

    @Override
    public Page<SignInUserDrawResult> pageUserDraw(SignInUserDrawPageParam param) {
        return signInApi.pageUserDraw(param);
    }

    @Override
    public void saveUserDraw(SignInUserDrawSaveParam param) {
        signInApi.saveUserDraw(param);
    }

    @Override
    public void deleteUserDraw(SignInUserDrawSaveParam param) {
        signInApi.deleteUserDraw(param);
    }
}
