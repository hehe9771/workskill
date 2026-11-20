/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.feign;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;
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

import java.math.BigDecimal;
import java.util.List;

/**
 * 签到 Feign：order-app / biz-app 等通过本接口访问 ql-signin-app 上的 SignInApi。
 *
 * @author lyq
 */
@FeignClient(name = FeignConstant.SIGNIN_APP, contextId = "SignInFeign", primary = false)
public interface SignInFeign extends SignInApi {

    @Override
    @PostMapping("/feign/signin/grantPackage")
    void grantPackage(@RequestBody(required = false) GrantSignPackageParam param);

    @Override
    @PostMapping("/feign/signin/signIn")
    SignInResult signIn(@RequestParam(value = "userId", required = false) Long userId);

    @Override
    @PostMapping("/feign/signin/signInByAccount")
    SignInResult signIn(@RequestParam(value = "userId", required = false) Long userId,
                        @RequestParam(value = "account", required = false) String account);

    @Override
    @PostMapping("/feign/signin/oneClick")
    SignInOneClickResult oneClick(@RequestParam(value = "userId", required = false) Long userId,
                                  @RequestParam(value = "account", required = false) String account);

    @Override
    @PostMapping("/feign/signin/summaryChance")
    SignInChanceSummaryResult summaryChance(@RequestParam(value = "userId", required = false) Long userId);

    @Override
    @PostMapping("/feign/signin/pageChance")
    Page<SignInChanceItemResult> pageChance(@RequestParam(value = "userId", required = false) Long userId,
                                            @RequestBody(required = false) SignInChancePageParam param);

    @Override
    @PostMapping("/feign/signin/detailChance")
    SignInChanceDetailResult detailChance(@RequestParam(value = "userId", required = false) Long userId,
                                           @RequestParam(value = "id", required = false) Long id);

    @Override
    @PostMapping("/feign/signin/revokeByOrder")
    void revokeByOrder(@RequestParam(value = "orderId", required = false) Long orderId,
                       @RequestBody(required = false) List<Long> userIds);

    @Override
    @PostMapping("/feign/signin/revokePackages")
    void revokePackages(@RequestParam(value = "orderId", required = false) Long orderId,
                        @RequestBody(required = false) List<Long> signIds);

    @Override
    @PostMapping("/feign/signin/hasDrawnReward")
    boolean hasDrawnReward(@RequestParam(value = "orderId", required = false) Long orderId);

    @Override
    @PostMapping("/feign/signin/hasNonCancelledPackage")
    boolean hasNonCancelledPackage(@RequestParam(value = "orderId", required = false) Long orderId,
                                   @RequestParam(value = "productId", required = false) String productId);

    @Override
    @PostMapping("/feign/signin/pagePackages")
    Page<MemberFirstOrderSign> pagePackages(@RequestBody(required = false) SignInPackageQueryParam param);

    @Override
    @PostMapping("/feign/signin/listPackages")
    List<MemberFirstOrderSign> listPackages(@RequestBody(required = false) SignInPackageQueryParam param);

    @Override
    @PostMapping("/feign/signin/sumReceivedByAccount")
    List<SignInReceivedAccountStat> sumReceivedByAccount(@RequestBody(required = false) SignInPackageQueryParam param);

    @Override
    @PostMapping("/feign/signin/sumReceivedTotal")
    BigDecimal sumReceivedTotal(@RequestBody(required = false) SignInPackageQueryParam param);

    @Override
    @PostMapping("/feign/signin/sumReceivedByUser")
    List<SignInReceivedUserStat> sumReceivedByUser(@RequestBody(required = false) SignInPackageQueryParam param);

    @Override
    @PostMapping("/feign/signin/listPackageDetails")
    List<SignInOrderPackageDetailResult> listPackageDetails(@RequestParam(value = "orderId", required = false) Long orderId);

    @Override
    @PostMapping("/feign/signin/getPackageById")
    MemberFirstOrderSign getPackageById(@RequestParam(value = "id", required = false) Long id);

    @Override
    @PostMapping("/feign/signin/lotteryStatsByUserIds")
    List<SignInUserLotteryStatResult> lotteryStatsByUserIds(@RequestBody(required = false) List<Long> userIds);

    @Override
    @PostMapping("/feign/signin/poolAggregate")
    SignInPoolAggResult poolAggregate();

    @Override
    @PostMapping("/feign/signin/sumActiveRemain")
    BigDecimal sumActiveRemain();

    @Override
    @PostMapping("/feign/signin/countByStatus")
    long countByStatus(@RequestParam(value = "status", required = false) String status);

    @Override
    @PostMapping("/feign/signin/listActiveRemainUsers")
    List<SignInActiveRemainItemResult> listActiveRemainUsers(
            @RequestBody(required = false) SignInPackageQueryParam param);

    @Override
    @PostMapping("/feign/signin/transferPendingRedPacketQuota")
    BigDecimal transferPendingRedPacketQuota(
            @RequestParam(value = "holderUserId", required = false) Long holderUserId);

    @Override
    @PostMapping("/feign/signin/reassignByOrder")
    SignInReassignResult reassignByOrder(@RequestParam(value = "orderId", required = false) Long orderId,
                                         @RequestParam(value = "fromUserId", required = false) Long fromUserId,
                                         @RequestParam(value = "toUserId", required = false) Long toUserId);

    @Override
    @PostMapping("/feign/signin/pageUserDraw")
    Page<SignInUserDrawResult> pageUserDraw(@RequestBody(required = false) SignInUserDrawPageParam param);

    @Override
    @PostMapping("/feign/signin/saveUserDraw")
    void saveUserDraw(@RequestBody(required = false) SignInUserDrawSaveParam param);

    @Override
    @PostMapping("/feign/signin/deleteUserDraw")
    void deleteUserDraw(@RequestBody(required = false) SignInUserDrawSaveParam param);
}
