package vip.ql.finance.modular.cash.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.param.FinanceUserCashPageParam;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FinanceUserCashRecordTest {
    private FinanceUserCashServiceImpl service;
    private MemberClientUserMapper users;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), FinanceUserCash.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), MemberClientUser.class);
        service = spy(new FinanceUserCashServiceImpl());
        users = mock(MemberClientUserMapper.class);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", users);
        ReflectionTestUtils.setField(service, "memberProfileApi", mock(MemberProfileApi.class));
    }

    @Test
    void combinesAccountAndPayeeFiltersWithBoundParameters() {
        when(users.selectIdsByAccount("user'01")).thenReturn(List.of(1001L));
        FinanceUserCashPageParam param = new FinanceUserCashPageParam();
        param.setAccount(" user'01 ");
        param.setPayeeAccountName(" 张三 ");
        param.setPayeeAccountNo(" 6222 ");
        param.setAssetType(" commission ");
        QueryWrapper<FinanceUserCash> query = wrapper(param, 2002L);
        String sql = query.getSqlSegment();
        assertTrue(sql.contains("user_id ="), "客户端请求必须保留本人限制");
        assertTrue(sql.contains("user_id IN"));
        assertTrue(sql.contains("payee_account_name LIKE"));
        assertTrue(sql.contains("payee_account_no LIKE"));
        assertTrue(sql.contains("role_id IS NOT NULL"), "佣金筛选必须涵盖旧角色记录");
        assertFalse(sql.contains("张三"));
        assertTrue(query.getParamNameValuePairs().values().containsAll(List.of(1001L, 2002L, "%张三%", "%6222%", "COMMISSION")));
        verify(users).selectIdsByAccount("user'01");
    }

    @Test
    void unmatchedAccountReturnsNoRecordsInsteadOfDroppingFilter() {
        when(users.selectIdsByAccount("does-not-exist")).thenReturn(List.of());
        FinanceUserCashPageParam param = new FinanceUserCashPageParam();
        param.setAccount("does-not-exist");
        assertTrue(wrapper(param, null).getSqlSegment().contains("1 = 0"));
    }

    @Test
    void clearingSearchRemovesNewFilters() {
        FinanceUserCashPageParam param = new FinanceUserCashPageParam();
        param.setAccount(" ");
        param.setPayeeAccountName(" ");
        param.setPayeeAccountNo(" ");
        param.setAssetType(" ");
        QueryWrapper<FinanceUserCash> query = wrapper(param, null);
        assertEquals("ORDER BY create_time DESC", query.getSqlSegment().trim());
        verifyNoInteractions(users);
    }

    @Test
    void pageAndExportUseSameSearchAndExportKeepsLegacyCommissionAndPayeeName() throws Exception {
        FinanceUserCash cash = new FinanceUserCash();
        cash.setId(1L);
        cash.setUserId(1001L);
        cash.setRoleId(99L);
        cash.setAssetType("BALANCE");
        cash.setPayeeAccountName("张三");
        cash.setPayeeAccountNo("6222");
        MemberClientUser user = new MemberClientUser();
        user.setId(1001L);
        user.setAccount("user01");
        when(users.selectBriefByIds(any())).thenReturn(List.of(user));
        doReturn(new Page<FinanceUserCash>().setRecords(List.of(cash))).when(service).page(any(Page.class), any(Wrapper.class));
        doReturn(List.of(cash)).when(service).list(any(Wrapper.class));

        FinanceUserCashPageParam param = new FinanceUserCashPageParam();
        param.setAssetType("COMMISSION");
        param.setPayeeAccountName("张三");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
        try {
            assertEquals("佣金", service.page(param).getRecords().get(0).getAssetTypeLabel());
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
        MockHttpServletResponse response = new MockHttpServletResponse();
        service.export(param, response);
        List<Map<Integer, String>> rows = EasyExcel.read(new ByteArrayInputStream(response.getContentAsByteArray()))
                .sheet().doReadSync();
        assertEquals(1, rows.size());
        assertTrue(rows.get(0).values().containsAll(List.of("佣金", "张三", "user01", "6222")));
        verify(service).page(any(Page.class), argThat(q -> q.getSqlSegment().contains("payee_account_name LIKE")));
        verify(service).list(argThat((Wrapper<FinanceUserCash> q) -> q.getSqlSegment().contains("payee_account_name LIKE") && q.getSqlSegment().contains("COMMISSION")));
    }

    @Test
    void memberPageKeepsUserAssetStatusAndTime() {
        doReturn(new Page<FinanceUserCash>()).when(service).page(any(Page.class), any(Wrapper.class));
        FinanceUserCashPageParam param = new FinanceUserCashPageParam();
        param.setAssetType("BALANCE");
        param.setApplyStatus("APPROVED");
        param.setPayStatus("WAIT");
        param.setCreateTimeStart("2026-11-01 00:00:00");
        param.setCreateTimeEnd("2026-11-01 23:59:59");

        service.pageForMember(9L, 2, 20, param);

        verify(service).page(argThat(page -> page.getCurrent() == 2 && page.getSize() == 20), argThat(query -> {
            QueryWrapper<FinanceUserCash> wrapper = (QueryWrapper<FinanceUserCash>) query;
            String sql = wrapper.getSqlSegment();
            return sql.contains("user_id =")
                    && sql.contains("apply_status")
                    && sql.contains("pay_status")
                    && sql.contains("create_time >=")
                    && sql.contains("create_time <=")
                    && wrapper.getParamNameValuePairs().values().containsAll(
                    List.of(9L, "BALANCE", "APPROVED", "WAIT", "2026-11-01 00:00:00", "2026-11-01 23:59:59"));
        }));
    }

    private QueryWrapper<FinanceUserCash> wrapper(FinanceUserCashPageParam param, Long userId) {
        return ReflectionTestUtils.invokeMethod(service, "buildWrapper", param, userId);
    }
}
