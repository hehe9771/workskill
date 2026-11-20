package vip.ql.signin.modular.packagesign.td;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.springframework.stereotype.Component;
import vip.ql.common.tdengine.TdengineLogClient;
import vip.ql.common.tdengine.TdengineOutboxService;
import vip.ql.common.tdengine.TdengineProperties;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 红包签到入账成功后，把签到事件放进涛思补写队列。金额流水仍走资产队列。
 */
@Component
public class TdengineRedPacketSignMirror {

    static final String SOURCE_TABLE = "red_packet_sign_event";

    private final TdengineOutboxService outboxService;
    private final TdengineProperties properties;

    public TdengineRedPacketSignMirror(TdengineOutboxService outboxService, TdengineProperties properties) {
        this.outboxService = outboxService;
        this.properties = properties;
    }

    public void enqueue(long userId, String account, BigDecimal amount, long packageId, long orderId, String orderNo,
                        int signedTimes, int totalSignTimes) {
        if (userId <= 0 || packageId <= 0) {
            return;
        }
        long sourceId = IdWorker.getId();
        String resolvedAccount = switch (account == null ? "" : account) {
            case "SUBSIDY", "COMMISSION" -> account;
            default -> "BALANCE";
        };
        TdengineLogClient.RedPacketSignRow row = new TdengineLogClient.RedPacketSignRow(
                userId, new Date(), sourceId, SOURCE_TABLE, resolvedAccount,
                amount == null ? BigDecimal.ZERO : amount, packageId, orderId, orderNo, signedTimes, totalSignTimes);
        String child = TdengineLogClient.child("rp", properties.getAppId(), userId);
        String sql = TdengineLogClient.insertRedPacketSignSql(properties.getAppId(), row);
        outboxService.enqueue("red_packet_sign_log", child, SOURCE_TABLE, sourceId, sql);
    }
}
