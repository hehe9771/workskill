/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.support;

import vip.ql.legacy.sync.fund.LegacyFundPayloads;
import vip.ql.legacy.sync.fund.LegacyFundPushCommand;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.signin.api.support.LotteryCreditSupport;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.math.BigDecimal;

/**
 * 一次成功签到对应一条抽奖回切。对不上代付归属、同一订单有多张签到包，或入账账户不是余额/补贴券时，返回 null。
 */
public final class LegacyLotterySignSync {
    private LegacyLotterySignSync() {
    }

    public static LegacyFundPushCommand command(ShopOrder order, MemberFirstOrderSign sign, BigDecimal reward,
                                                BigDecimal balanceBefore, int packageCount, String recordDate,
                                                String drawTime) {
        if (order == null || sign == null || sign.getId() == null || sign.getOrderId() == null || packageCount != 1) {
            return null;
        }
        int lotteryType = lotteryType(sign.getActualAccount());
        int payer = payer(order, sign.getUserId());
        int signedCount = sign.getSignedTimes() == null ? 0 : sign.getSignedTimes();
        if (lotteryType < 0 || payer < 0 || signedCount <= 0 || reward == null || reward.signum() <= 0
                || balanceBefore == null) {
            return null;
        }
        int complete = "COMPLETED".equals(sign.getStatus())
                || LotteryCreditSupport.remainPool(sign).signum() <= 0 ? 1 : 0;
        try {
            return LegacyFundPayloads.lottery(sign.getUserId(), lotteryType, recordDate, balanceBefore,
                    LotteryCreditSupport.grantedTotal(sign), signedCount, drawTime, complete, payer,
                    sign.getOrderId(), reward, null, "lottery:" + sign.getId() + ":" + signedCount);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    static int lotteryType(String actualAccount) {
        String dest = LotteryCreditSupport.destAccount(actualAccount);
        if (LotteryCreditSupport.COMMISSION.equals(dest)) {
            return -1;
        }
        if (LotteryCreditSupport.SUBSIDY.equals(dest)) {
            return 2;
        }
        return 0;
    }

    static int payer(ShopOrder order, Long signUserId) {
        if (order == null || signUserId == null) {
            return -1;
        }
        if (signUserId.equals(order.getUserId())) {
            return 0;
        }
        if ("Y".equalsIgnoreCase(order.getProxyPayLottery())
                && signUserId.equals(order.getProxyPayerId())) {
            return 1;
        }
        return -1;
    }
}
