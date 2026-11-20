/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.provider;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import vip.ql.member.api.param.MemberBalanceLogQueryParam;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.api.result.MemberBalanceLogView;
import vip.ql.member.api.result.MemberBalanceTransferView;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.balance.service.MemberBalanceTransferService;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.user.service.MemberUserExtService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberWalletApiProviderTest {

    private MemberUserExtService extService;
    private MemberUserExtMapper extMapper;
    private MemberBalanceTransferService transferService;
    private MemberBalanceLogService logService;
    private MemberWalletApiProvider provider;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberBalanceLog.class);
        extService = mock(MemberUserExtService.class);
        extMapper = mock(MemberUserExtMapper.class);
        transferService = mock(MemberBalanceTransferService.class);
        logService = mock(MemberBalanceLogService.class);
        provider = new MemberWalletApiProvider();
        ReflectionTestUtils.setField(provider, "memberUserExtService", extService);
        ReflectionTestUtils.setField(provider, "memberUserExtMapper", extMapper);
        ReflectionTestUtils.setField(provider, "memberBalanceTransferService", transferService);
        ReflectionTestUtils.setField(provider, "memberBalanceLogService", logService);
    }

    @Test
    void consumeVoucherDelegates() {
        MemberWalletChangeParam p = new MemberWalletChangeParam();
        p.setUserId(1L);
        p.setAmount(new BigDecimal("2.00"));
        p.setOrderId(9L);
        p.setOrderNo("NO-9");
        p.setRemark("券");
        provider.consumeVoucherForOrder(p);
        verify(extService).consumeVoucherForOrder(1L, new BigDecimal("2.00"), 9L, "NO-9", "券");
    }

    @Test
    void getSnapshotCopiesBalances() {
        MemberUserExt ext = new MemberUserExt();
        ext.setId(1L);
        ext.setBalance(new BigDecimal("10.00"));
        ext.setVoucherBalance(new BigDecimal("1.00"));
        ext.setSubsidyBalance(new BigDecimal("3.00"));
        ext.setHealthVoucherBalance(new BigDecimal("4.00"));
        ext.setIdentityTag("AGENT");
        when(extService.getById(1L)).thenReturn(ext);
        var snap = provider.getSnapshot(1L);
        assertEquals(new BigDecimal("10.00"), snap.getBalance());
        assertEquals("AGENT", snap.getIdentityTag());
    }

    @Test
    void creditCommissionDelegatesToMapper() {
        when(extMapper.creditCommission(8L, new BigDecimal("3.50"))).thenReturn(1);
        assertEquals(1, provider.creditCommission(8L, new BigDecimal("3.50")));
        verify(extMapper).creditCommission(8L, new BigDecimal("3.50"));
    }

    @Test
    void saveTransferUsesSaveOrUpdate() {
        MemberBalanceTransferView view = new MemberBalanceTransferView();
        view.setId(11L);
        view.setAmount(new BigDecimal("20.00"));
        view.setStatus("SUCCESS");
        provider.saveTransfer(view);
        ArgumentCaptor<MemberBalanceTransfer> captor = ArgumentCaptor.forClass(MemberBalanceTransfer.class);
        verify(transferService).saveOrUpdate(captor.capture());
        assertEquals(11L, captor.getValue().getId());
        assertEquals(new BigDecimal("20.00"), captor.getValue().getAmount());
        assertEquals("SUCCESS", captor.getValue().getStatus());
    }

    @Test
    void listBalanceLogsAppliesSceneFilterAndMapsView() {
        MemberBalanceLog log = new MemberBalanceLog();
        log.setId(3L);
        log.setScene("REWARD");
        log.setAmount(new BigDecimal("5.00"));
        when(logService.list(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class))).thenReturn(List.of(log));

        MemberBalanceLogQueryParam param = new MemberBalanceLogQueryParam();
        param.setUserId(8L);
        param.setScene("REWARD");
        List<MemberBalanceLogView> views = provider.listBalanceLogs(param);

        assertEquals(1, views.size());
        assertEquals(3L, views.get(0).getId());
        assertEquals("REWARD", views.get(0).getScene());
        ArgumentCaptor<com.baomidou.mybatisplus.core.conditions.Wrapper<MemberBalanceLog>> captor =
                ArgumentCaptor.forClass(com.baomidou.mybatisplus.core.conditions.Wrapper.class);
        verify(logService).list(captor.capture());
        String sql = captor.getValue().getSqlSegment();
        assertTrue(sql.contains("scene"));
        assertTrue(sql.contains("user_id"));
    }
}
