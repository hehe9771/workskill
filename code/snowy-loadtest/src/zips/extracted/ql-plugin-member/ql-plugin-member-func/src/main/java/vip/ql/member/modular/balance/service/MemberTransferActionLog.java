/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.service;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import vip.ql.actionlog.api.param.ActionLogRecordParam;
import vip.ql.actionlog.modular.log.enums.ActionLogResultEnum;
import vip.ql.actionlog.modular.log.enums.ActionLogTypeEnum;
import vip.ql.actionlog.modular.log.service.ActionLogService;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;

/**
 * 会员转账行为日志。
 *
 * @author lyq
 */
@Component
public class MemberTransferActionLog {

    private static final String STATUS_RISK_REJECTED = "RISK_REJECTED";

    @Resource
    private ActionLogService actionLogService;

    public void onTransfer(MemberBalanceTransfer transfer, String operatorId, String operatorName) {
        ActionLogRecordParam param = new ActionLogRecordParam();
        param.setUserId(transfer.getFromUserId());
        param.setActionType(ActionLogTypeEnum.TRANSFER.getValue());
        boolean riskRejected = STATUS_RISK_REJECTED.equals(transfer.getStatus());
        param.setActionResult(riskRejected
                ? ActionLogResultEnum.FAIL.getValue() : ActionLogResultEnum.SUCCESS.getValue());
        param.setBizId(transfer.getId());
        param.setBizNo(transfer.getTransferNo());
        param.setOpIp(transfer.getClientIp());
        param.setOpDevice(transfer.getDeviceId());
        param.setOperatorId(operatorId);
        param.setOperatorName(operatorName);
        param.setTenantId(transfer.getTenantId());
        if (riskRejected) {
            param.setFailureCode(STATUS_RISK_REJECTED);
        }
        param.setSummary((riskRejected ? "转账被风控拒绝，单号 " : "发起转账，单号 ") + transfer.getTransferNo());
        actionLogService.record(param);
    }
}
