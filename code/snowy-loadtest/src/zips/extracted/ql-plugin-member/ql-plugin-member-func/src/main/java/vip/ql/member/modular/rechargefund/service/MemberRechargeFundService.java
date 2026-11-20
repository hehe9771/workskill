/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.rechargefund.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.api.result.MemberWalletFlowView;
import vip.ql.member.modular.rechargefund.enums.MemberRechargeFundSceneEnum;
import vip.ql.member.modular.rechargefund.param.MemberRechargeFundLogPageParam;
import vip.ql.member.modular.rechargefund.param.MemberRechargeFundTransferParam;
import vip.ql.member.modular.rechargefund.result.MemberRechargeFundProfileResult;
import vip.ql.member.modular.rechargefund.result.MemberRechargeFundRecordResult;

import java.math.BigDecimal;

/**
 * 充值金加减
 *
 * @author lyq
 */
public interface MemberRechargeFundService {

    void change(Long userId, MemberRechargeFundSceneEnum scene, BigDecimal signedAmount, String bizId,
                String description, Long orderId, String orderNo);

    void debit(MemberWalletChangeParam param, MemberRechargeFundSceneEnum scene, String description);

    void debit(MemberWalletChangeParam param);

    void credit(MemberWalletChangeParam param, MemberRechargeFundSceneEnum scene, String description);

    void credit(MemberWalletChangeParam param);

    void freeze(MemberWalletChangeParam param);

    void unfreeze(MemberWalletChangeParam param);

    /** 拉起或支付失败：解冻充值金并作废冻结流水，不写解冻流水。 */
    void rollbackHold(MemberWalletChangeParam param);

    /** 冻结已经结转成消费时只作废冻结流水。 */
    void voidHold(MemberWalletChangeParam param);

    void captureOrderHold(MemberWalletChangeParam param);

    boolean logExists(String scene, String bizId);

    /** 按 scene+bizId 反查未删除流水的持有人与金额，代付单以此找到冻结/消费腿的真实归属。 */
    MemberWalletFlowView logInfo(String scene, String bizId);

    void adminAdjust(MemberWalletChangeParam param);

    /**
     * 同一事务内互转：转出负向、转入正向，bizId 都用 fromUserId:clientRequestId。
     */
    void transfer(Long fromUserId, MemberRechargeFundTransferParam param);

    MemberRechargeFundProfileResult profile(Long userId);

    Page<MemberRechargeFundRecordResult> page(Long userId, MemberRechargeFundLogPageParam pageParam);
}
