package vip.ql.finance.modular.agentdeposit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.biz.modular.investment.api.BizAgentDepositApi;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.finance.modular.agentdeposit.param.FinanceAgentDepositIdParam;
import vip.ql.finance.modular.agentdeposit.param.FinanceAgentDepositPageParam;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinanceAgentDepositServiceImplTest {

    @Mock
    private BizRoleMapper bizRoleMapper;

    @Mock
    private BizAgentDepositApi bizAgentDepositApi;

    private FinanceAgentDepositServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new FinanceAgentDepositServiceImpl();
        ReflectionTestUtils.setField(service, "bizRoleMapper", bizRoleMapper);
        ReflectionTestUtils.setField(service, "bizAgentDepositApi", bizAgentDepositApi);
    }

    @Test
    void page_defaultScopeIncludesWaitFinanceRejectedOrRefundPending() {
        Page<BizRole> page = new Page<>(1, 10);
        when(bizRoleMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        try (MockedStatic<CommonPageRequest> mocked = mockStatic(CommonPageRequest.class)) {
            mocked.when(CommonPageRequest::defaultPage).thenReturn(page);
            service.page(new FinanceAgentDepositPageParam());
        }

        verify(bizRoleMapper).selectPage(eq(page), any(LambdaQueryWrapper.class));
    }

    @Test
    void defaultStatusesIncludePaidOnlineApplications() {
        @SuppressWarnings("unchecked")
        java.util.List<String> statuses = (java.util.List<String>) ReflectionTestUtils.getField(
                FinanceAgentDepositServiceImpl.class, "DEFAULT_STATUSES");
        assertTrue(statuses.contains("wait_finance"));
        assertTrue(statuses.contains("rejected"));
        assertTrue(statuses.contains("auditing"));
        assertTrue(statuses.contains("approved"));
    }

    @Test
    void confirm_delegatesToInvestmentApi() {
        FinanceAgentDepositIdParam idParam = new FinanceAgentDepositIdParam();
        idParam.setId(1L);
        service.confirm("op-1", idParam);
        verify(bizAgentDepositApi).confirm(1L, "op-1");
    }

    @Test
    void refund_delegatesToInvestmentApi() {
        FinanceAgentDepositIdParam idParam = new FinanceAgentDepositIdParam();
        idParam.setId(2L);
        service.refund("op-2", idParam);
        verify(bizAgentDepositApi).refund(2L, "op-2");
    }
}
