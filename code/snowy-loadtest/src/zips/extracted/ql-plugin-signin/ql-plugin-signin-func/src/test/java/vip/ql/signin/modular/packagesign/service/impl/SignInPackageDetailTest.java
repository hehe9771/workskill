/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vip.ql.signin.api.SignInSupport;
import vip.ql.signin.api.result.SignInChanceDrawRecordResult;
import vip.ql.signin.api.result.SignInOrderPackageDetailResult;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SignInPackageDetailTest {
    @Mock
    private MemberFirstOrderSignService firstOrderSignService;
    @Mock
    private SignInSupport signInSupport;
    @InjectMocks
    private SignInPackageServiceImpl service;

    @BeforeEach
    void initTable() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberFirstOrderSign.class);
    }

    @Test
    void nullOrderIdReturnsEmptyWithoutQuery() {
        assertTrue(service.listPackageDetails(null).isEmpty());
        verifyNoInteractions(firstOrderSignService);
    }

    @Test
    void mapsPackageAndRewardLog() {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setId(3L);
        sign.setUserId(1L);
        sign.setOrderId(9L);
        sign.setProductId(7L);
        sign.setStatus("ACTIVE");
        sign.setTotalBalanceAmount(new BigDecimal("10"));
        sign.setGrantedBalance(new BigDecimal("4"));
        sign.setTotalSignTimes(6);
        sign.setSignedTimes(1);
        sign.setActualAccount("SUBSIDY");
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));
        SignInChanceDrawRecordResult record = new SignInChanceDrawRecordResult();
        record.setId(8L);
        record.setAmount(new BigDecimal("1.20"));
        record.setCreateTime("2026-09-25 10:00:00");
        record.setDescription("签到红包");
        when(signInSupport.listRewardLogs(1L, 9L, 3L)).thenReturn(List.of(record));

        List<SignInOrderPackageDetailResult> details = service.listPackageDetails(9L);
        assertEquals(1, details.size());
        assertEquals(new BigDecimal("6"), details.get(0).getRemainBalance());
        assertEquals("SUBSIDY", details.get(0).getActualAccount());
        assertEquals(new BigDecimal("1.20"), details.get(0).getRecords().get(0).getAmount());
        assertEquals("签到红包", details.get(0).getRecords().get(0).getDescription());
    }
}
