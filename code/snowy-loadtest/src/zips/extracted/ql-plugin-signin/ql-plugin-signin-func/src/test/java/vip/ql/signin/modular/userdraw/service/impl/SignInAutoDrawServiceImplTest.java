/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.userdraw.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.signin.api.result.SignInResult;
import vip.ql.signin.modular.packagesign.service.SignInPackageService;
import vip.ql.signin.modular.userdraw.entity.MemberSignInUserDraw;
import vip.ql.signin.modular.userdraw.mapper.MemberSignInUserDrawMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SignInAutoDrawServiceImplTest {

    private static final Long USER_ID = 4547896799571L;
    private static final Long ROW_ID = 99L;
    private static final LocalDate TODAY = LocalDate.of(2026, 9, 19);
    private static final String TODAY_EXHAUSTED = "今日签到次数已用完，请明天再来";

    private SignInAutoDrawServiceImpl service;
    private MemberSignInUserDrawMapper mapper;
    private SignInPackageService signInPackageService;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberSignInUserDraw.class);
        service = new SignInAutoDrawServiceImpl();
        mapper = mock(MemberSignInUserDrawMapper.class);
        signInPackageService = mock(SignInPackageService.class);
        ReflectionTestUtils.setField(service, "memberSignInUserDrawMapper", mapper);
        ReflectionTestUtils.setField(service, "signInPackageService", signInPackageService);
    }

    @Test
    void runDue_claimsThenDrainsThreeZones() {
        MemberSignInUserDraw row = dueRow("09:00", null);
        stubSelectList(row);
        when(mapper.claimAutoDraw(ROW_ID, TODAY)).thenReturn(1);
        AtomicInteger balance = new AtomicInteger();
        AtomicInteger subsidy = new AtomicInteger();
        when(signInPackageService.signIn(eq(USER_ID), eq("BALANCE"))).thenAnswer(inv -> {
            if (balance.incrementAndGet() > 2) {
                throw new CommonException(TODAY_EXHAUSTED);
            }
            return new SignInResult();
        });
        when(signInPackageService.signIn(eq(USER_ID), eq("COMMISSION")))
                .thenThrow(new CommonException(TODAY_EXHAUSTED));
        when(signInPackageService.signIn(eq(USER_ID), eq("SUBSIDY"))).thenAnswer(inv -> {
            if (subsidy.incrementAndGet() > 1) {
                throw new CommonException(TODAY_EXHAUSTED);
            }
            return new SignInResult();
        });

        service.runDue(LocalDateTime.of(TODAY, LocalTime.of(9, 0)));

        InOrder order = inOrder(mapper, signInPackageService);
        order.verify(mapper).claimAutoDraw(ROW_ID, TODAY);
        order.verify(signInPackageService, times(3)).signIn(USER_ID, "BALANCE");
        order.verify(signInPackageService, times(1)).signIn(USER_ID, "COMMISSION");
        order.verify(signInPackageService, times(2)).signIn(USER_ID, "SUBSIDY");
        verify(signInPackageService, never()).oneClick(any(), any());
        verify(signInPackageService, never()).summaryChance(any());
    }

    @Test
    void runDue_skipsWhenClaimReturnsZero() {
        stubSelectList(dueRow("09:00", null));
        when(mapper.claimAutoDraw(ROW_ID, TODAY)).thenReturn(0);

        service.runDue(LocalDateTime.of(TODAY, LocalTime.of(9, 0)));

        verify(mapper).claimAutoDraw(ROW_ID, TODAY);
        verify(signInPackageService, never()).signIn(any(), any());
        verify(signInPackageService, never()).signIn(any());
    }

    @Test
    void runDue_skipsFutureTime() {
        stubSelectList(dueRow("18:00", null));

        service.runDue(LocalDateTime.of(TODAY, LocalTime.of(9, 0)));

        verify(mapper, never()).claimAutoDraw(any(), any());
        verify(signInPackageService, never()).signIn(any(), any());
    }

    @Test
    @SuppressWarnings("unchecked")
    void runDue_skipsWhenAlreadyToday() {
        MemberSignInUserDraw row = dueRow("09:00", TODAY);
        when(mapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        service.runDue(LocalDateTime.of(TODAY, LocalTime.of(9, 0)));

        ArgumentCaptor<LambdaQueryWrapper<MemberSignInUserDraw>> captor =
                ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(mapper).selectList(captor.capture());
        captor.getValue().getCustomSqlSegment();
        assertTrue(captor.getValue().getParamNameValuePairs().containsValue(TODAY));
        assertTrue(captor.getValue().getSqlSegment().contains("last_auto_draw_date"));
        verify(mapper, never()).claimAutoDraw(eq(row.getId()), any());
        verify(signInPackageService, never()).signIn(any(), any());
    }

    @SuppressWarnings("unchecked")
    private void stubSelectList(MemberSignInUserDraw row) {
        when(mapper.selectList(any(Wrapper.class))).thenReturn(List.of(row));
    }

    private static MemberSignInUserDraw dueRow(String autoDrawTime, LocalDate lastAutoDrawDate) {
        MemberSignInUserDraw row = new MemberSignInUserDraw();
        row.setId(ROW_ID);
        row.setUserId(USER_ID);
        row.setAutoDrawTime(autoDrawTime);
        row.setLastAutoDrawDate(lastAutoDrawDate);
        return row;
    }
}
