/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.debt.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.debt.entity.FinanceDebt;
import vip.ql.finance.modular.debt.enums.FinanceDebtStatusEnum;
import vip.ql.finance.modular.debt.param.FinanceDebtWriteOffParam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

/**
 * 欠款核销单元测试
 */
@ExtendWith(MockitoExtension.class)
class FinanceDebtServiceImplWriteOffTest {

    @Test
    void writeOff_unpaidToPaid() {
        FinanceDebtServiceImpl service = spy(new FinanceDebtServiceImpl());
        FinanceDebt debt = new FinanceDebt();
        debt.setId(1L);
        debt.setStatus(FinanceDebtStatusEnum.UNPAID.getValue());
        doReturn(debt).when(service).getById(1L);
        doReturn(true).when(service).updateById(any(FinanceDebt.class));

        FinanceDebtWriteOffParam param = new FinanceDebtWriteOffParam();
        param.setId(1L);
        param.setRemark("手工核销");
        service.writeOff(param);

        ArgumentCaptor<FinanceDebt> captor = ArgumentCaptor.forClass(FinanceDebt.class);
        verify(service).updateById(captor.capture());
        assertEquals(FinanceDebtStatusEnum.PAID.getValue(), captor.getValue().getStatus());
    }

    @Test
    void writeOff_alreadyPaidThrows() {
        FinanceDebtServiceImpl service = spy(new FinanceDebtServiceImpl());
        FinanceDebt debt = new FinanceDebt();
        debt.setId(2L);
        debt.setStatus(FinanceDebtStatusEnum.PAID.getValue());
        doReturn(debt).when(service).getById(2L);

        FinanceDebtWriteOffParam param = new FinanceDebtWriteOffParam();
        param.setId(2L);
        param.setRemark("重复核销");

        CommonException ex = assertThrows(CommonException.class, () -> service.writeOff(param));
        assertEquals("该欠款不是未还清状态", ex.getMessage());
        verify(service, never()).updateById(any(FinanceDebt.class));
    }
}
