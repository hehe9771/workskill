/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vip.ql.actionlog.api.param.ActionLogRecordParam;
import vip.ql.actionlog.modular.log.service.ActionLogService;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.service.MemberTransferActionLog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MemberTransferActionLogTest {
    @Mock ActionLogService actionLogService;
    @InjectMocks MemberTransferActionLog hooks;

    @Test
    void riskRejectedRecordsFail() {
        MemberBalanceTransfer t = new MemberBalanceTransfer();
        t.setFromUserId(1L);
        t.setId(5001L);
        t.setTransferNo("BT1");
        t.setStatus("RISK_REJECTED");
        hooks.onTransfer(t, null, null);
        ArgumentCaptor<ActionLogRecordParam> cap = ArgumentCaptor.forClass(ActionLogRecordParam.class);
        verify(actionLogService).record(cap.capture());
        assertEquals("TRANSFER", cap.getValue().getActionType());
        assertEquals("FAIL", cap.getValue().getActionResult());
        assertEquals("BT1", cap.getValue().getBizNo());
        assertEquals("RISK_REJECTED", cap.getValue().getFailureCode());
        String requestBody = cap.getValue().getRequestBody();
        assertTrue(requestBody == null || requestBody.isEmpty());
    }
}
