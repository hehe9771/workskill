package vip.ql.member.modular.log.td;

import org.springframework.stereotype.Service;
import vip.ql.common.tdengine.TdengineLogClient;
import vip.ql.common.tdengine.TdengineOutboxService;
import vip.ql.common.tdengine.TdengineProperties;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.log.support.MemberLogMonthRouter;
import vip.ql.member.modular.points.entity.MemberPointsLog;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 月表写入成功后，把同一笔流水放进涛思补写队列。
 *
 * <p>只追加写：作废（{@code delete_flag=DELETED}）与复活（同号重新冻结改写原行）都不同步到涛思，
 * 涛思里同一流水仍是首次写入时的金额与时间。开启涛思读（QL_TDENGINE_ENABLED）前须统一处理这两类差异。
 */
@Service
public class TdengineAssetMirror {

    private final TdengineOutboxService outboxService;
    private final TdengineProperties properties;
    private final MemberLogMonthRouter monthRouter;

    public TdengineAssetMirror(TdengineOutboxService outboxService, TdengineProperties properties,
                               MemberLogMonthRouter monthRouter) {
        this.outboxService = outboxService;
        this.properties = properties;
        this.monthRouter = monthRouter;
    }

    public void mirrorBalance(MemberBalanceLog log) {
        mirror("member_balance_log", "BALANCE", log.getUserId(), log.getCreateTime(), log.getId(), log.getScene(),
                log.getAmount(), log.getAfterBalance(), log.getOrderId(), log.getOrderNo(), log.getSignPackageId(),
                log.getDescription());
    }

    public void mirrorSubsidy(MemberSubsidyLog log) {
        mirror("member_subsidy_log", "BTQ", log.getUserId(), log.getCreateTime(), log.getId(), log.getScene(),
                log.getAmount(), log.getAfterSubsidyBalance(), log.getOrderId(), log.getOrderNo(),
                log.getSignPackageId(), log.getDescription());
    }

    public void mirrorRefundFund(MemberRefundFundLog log) {
        mirror("member_refund_fund_log", "TKJ", log.getUserId(), log.getCreateTime(), log.getId(), log.getScene(),
                log.getAmount(), log.getAfterRefundCredit(), log.getOrderId(), log.getOrderNo(), null,
                log.getDescription());
    }

    public void mirrorPoints(MemberPointsLog log) {
        mirror("member_points_log", "POINTS", log.getUserId(), log.getCreateTime(), log.getId(), log.getScene(),
                log.getPointsChange() == null ? BigDecimal.ZERO : BigDecimal.valueOf(log.getPointsChange()),
                log.getAfterPoints() == null ? BigDecimal.ZERO : BigDecimal.valueOf(log.getAfterPoints()),
                log.getOrderId(), log.getOrderNo(), null, log.getDescription());
    }

    private void mirror(String baseTable, String assetType, Long userId, Date createTime, Long sourceId, String scene,
                        BigDecimal amount, BigDecimal afterAmount, Long orderId, String orderNo, Long packageId,
                        String description) {
        if (userId == null || sourceId == null) {
            return;
        }
        Date when = createTime == null ? new Date() : createTime;
        String sourceTable = monthRouter.monthTable(baseTable, when);
        long order = orderId == null ? 0L : orderId;
        TdengineLogClient.AssetRow row = new TdengineLogClient.AssetRow(
                userId, when, sourceId, sourceTable, assetType, scene, amount, afterAmount, order, orderNo,
                packageId == null ? 0L : packageId, description, 0, userId, order);
        String sql = TdengineLogClient.insertAssetSql(properties.getAppId(), row);
        outboxService.enqueue("asset_log", TdengineLogClient.child("al", properties.getAppId(), userId),
                sourceTable, sourceId, sql);
    }
}
