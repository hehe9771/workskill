/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.benefitadjust.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.biz.modular.investment.api.BenefitAdjustApi;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.result.BenefitAdjustApplyResult;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.benefitadjust.entity.FinanceBenefitAdjust;
import vip.ql.finance.modular.benefitadjust.mapper.FinanceBenefitAdjustMapper;
import vip.ql.finance.modular.benefitadjust.param.FinanceBenefitAdjustParam;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleResolveService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinanceBenefitAdjustServiceImplTest {

    @Mock
    private FinanceBenefitAdjustMapper financeBenefitAdjustMapper;
    @Mock
    private FinanceRoleResolveService financeRoleResolveService;
    @Mock
    private BenefitAdjustApi benefitAdjustApi;

    @InjectMocks
    private FinanceBenefitAdjustServiceImpl service;

    private BizRole role;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "baseMapper", financeBenefitAdjustMapper);

        role = new BizRole();
        role.setId(1L);
        role.setUserId(1L);
        role.setBeneficiaryCode("providerA");
        role.setStatus("active");
    }

    @Test
    void addWithoutMoneySavesNullPay() {
        stubPersist();
        FinanceBenefitAdjustParam p = validAdd();
        p.setAmount(null);
        p.setPayMethod(null);
        FinanceBenefitAdjust saved = service.add(p);
        assertNull(saved.getAmount());
        assertNull(saved.getPayMethod());
    }

    @Test
    void deductAmountWithoutPayMethodSavesAmount() {
        stubPersist();
        FinanceBenefitAdjustParam p = validDeduct();
        p.setAmount(new BigDecimal("10.00"));
        p.setPayMethod(null);
        FinanceBenefitAdjust saved = service.deduct(p);
        assertEquals(new BigDecimal("10.00"), saved.getAmount());
        assertNull(saved.getPayMethod());
    }

    @Test
    void deductWithoutMoneySavesNullPay() {
        stubPersist();
        FinanceBenefitAdjust saved = service.deduct(validDeduct()); // amount/payMethod null, qty=20
        assertNull(saved.getAmount());
        assertNull(saved.getPayMethod());
        assertEquals(40, saved.getQtyBefore());
        assertEquals(20, saved.getQtyAfter());
    }

    @Test
    void applyFailureDoesNotLeaveOrphanSave_whenTransactional() {
        when(financeRoleResolveService.requireOwnedActiveRole(1L, 1L)).thenReturn(role);
        when(benefitAdjustApi.applyAdjust(any())).thenThrow(new CommonException("发券失败"));
        assertThrows(CommonException.class, () -> service.add(validAdd()));
        verify(financeBenefitAdjustMapper, never()).insert(any());
    }

    private void stubPersist() {
        when(financeRoleResolveService.requireOwnedActiveRole(1L, 1L)).thenReturn(role);
        BenefitAdjustApplyResult applied = new BenefitAdjustApplyResult();
        applied.setQtyBefore(40);
        applied.setQtyAfter(20);
        applied.setBenefitType("QUOTA_PROMOTER");
        applied.setQuotaKind("PROMOTER");
        applied.setItemName("盟主名额");
        when(benefitAdjustApi.applyAdjust(any())).thenReturn(applied);
        when(financeBenefitAdjustMapper.insert(any())).thenReturn(1);
    }

    private static FinanceBenefitAdjustParam validAdd() {
        FinanceBenefitAdjustParam p = new FinanceBenefitAdjustParam();
        p.setUserId(1L);
        p.setRoleId(1L);
        p.setBenefitType("QUOTA_PROMOTER");
        p.setQuotaKind("PROMOTER");
        p.setQty(20);
        p.setAmount(new BigDecimal("1000.00"));
        p.setPayMethod("CASH");
        return p;
    }

    private static FinanceBenefitAdjustParam validDeduct() {
        FinanceBenefitAdjustParam p = new FinanceBenefitAdjustParam();
        p.setUserId(1L);
        p.setRoleId(1L);
        p.setBenefitType("QUOTA_PROMOTER");
        p.setQuotaKind("PROMOTER");
        p.setQty(20);
        return p;
    }
}
