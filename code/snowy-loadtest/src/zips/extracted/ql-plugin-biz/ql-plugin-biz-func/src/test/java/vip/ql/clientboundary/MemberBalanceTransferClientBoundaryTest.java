package vip.ql.clientboundary;

import org.junit.jupiter.api.Test;
import vip.ql.member.modular.balance.controller.MemberBalanceTransferController;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.param.MemberBalanceAsyncTransferParam;
import vip.ql.member.modular.balance.param.MemberBalanceClientTransferParam;
import vip.ql.member.modular.balance.param.MemberBalanceTransferPageParam;
import vip.ql.member.modular.balance.result.MemberBalanceTransferClientResult;
import vip.ql.role.modular.portal.controller.RolePortalUserBalanceController;
import vip.ql.role.modular.portal.controller.RolePortalController;
import vip.ql.role.modular.portal.param.RolePortalTransferParam;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberBalanceTransferClientBoundaryTest {

    @Test
    void clientRequestCannotSupplyFromUserId() {
        assertEquals(Set.of("clientRequestId", "toUserId", "amount", "remark"),
                fields(MemberBalanceClientTransferParam.class));
        assertFalse(fields(MemberBalanceClientTransferParam.class).contains("fromUserId"));
    }

    @Test
    void clientResultHasExactFinancialDisplayWhitelist() {
        assertEquals(Set.of("id", "transferNo", "direction", "amount", "beforeBalance", "afterBalance",
                "serviceFee", "arriveAmount", "status", "remark", "createTime"),
                fields(MemberBalanceTransferClientResult.class));
    }

    @Test
    void synchronousAndAsynchronousClientControllersReturnSafeResult() throws Exception {
        assertSafeReturn(MemberBalanceTransferController.class.getDeclaredMethod(
                "clientTransfer", MemberBalanceClientTransferParam.class, HttpServletRequest.class));
        assertSafeReturn(MemberBalanceTransferController.class.getDeclaredMethod(
                "clientPage", MemberBalanceTransferPageParam.class));
        assertSafeReturn(RolePortalUserBalanceController.class.getDeclaredMethod(
                "transfer", MemberBalanceAsyncTransferParam.class));
        assertSafeReturn(RolePortalUserBalanceController.class.getDeclaredMethod(
                "page", MemberBalanceTransferPageParam.class));
        assertSafeReturn(RolePortalUserBalanceController.class.getDeclaredMethod("detail", String.class));
        assertSafeReturn(RolePortalController.class.getDeclaredMethod("transfer", RolePortalTransferParam.class));
    }

    @Test
    void resultUsesOnlyCurrentUsersBalanceSide() {
        MemberBalanceTransfer transfer = new MemberBalanceTransfer();
        transfer.setFromUserId(1L);
        transfer.setToUserId(2L);
        transfer.setAmount(new BigDecimal("10.00"));
        transfer.setServiceFee(new BigDecimal("1.00"));
        transfer.setArriveAmount(new BigDecimal("9.00"));
        transfer.setFromBeforeBalance(new BigDecimal("100.00"));
        transfer.setFromAfterBalance(new BigDecimal("90.00"));
        transfer.setToBeforeBalance(new BigDecimal("20.00"));
        transfer.setToAfterBalance(new BigDecimal("30.00"));

        MemberBalanceTransferClientResult outgoing = MemberBalanceTransferClientResult.from(transfer, 1L);
        MemberBalanceTransferClientResult incoming = MemberBalanceTransferClientResult.from(transfer, 2L);

        assertEquals("OUT", outgoing.getDirection());
        assertEquals(new BigDecimal("1.00"), outgoing.getServiceFee());
        assertEquals(new BigDecimal("9.00"), outgoing.getArriveAmount());
        assertEquals(new BigDecimal("10.00"), outgoing.getAmount());
        assertEquals(new BigDecimal("90.00"), outgoing.getAfterBalance());
        assertEquals("IN", incoming.getDirection());
        assertEquals(new BigDecimal("1.00"), incoming.getServiceFee());
        assertEquals(new BigDecimal("9.00"), incoming.getArriveAmount());
        assertEquals(new BigDecimal("10.00"), incoming.getAmount());
        assertEquals(new BigDecimal("30.00"), incoming.getAfterBalance());
    }

    @Test
    void resultComputesArriveAmountWhenSourceDoesNotPersistIt() {
        MemberBalanceTransfer transfer = new MemberBalanceTransfer();
        transfer.setFromUserId(1L);
        transfer.setToUserId(2L);
        transfer.setAmount(new BigDecimal("10.00"));
        transfer.setServiceFee(new BigDecimal("1.00"));

        MemberBalanceTransferClientResult result =
                MemberBalanceTransferClientResult.from(transfer, 2L);

        assertEquals(new BigDecimal("9.00"), result.getArriveAmount());
    }

    @Test
    void resultComputesArriveAmountWhenSourceSnapshotIsMissing() {
        MemberBalanceTransfer transfer = new MemberBalanceTransfer();
        transfer.setFromUserId(1L);
        transfer.setToUserId(2L);
        transfer.setAmount(new BigDecimal("10.00"));
        transfer.setServiceFee(new BigDecimal("1.00"));

        MemberBalanceTransferClientResult result =
                MemberBalanceTransferClientResult.from(transfer, 2L);

        assertEquals("IN", result.getDirection());
        assertEquals(new BigDecimal("10.00"), result.getAmount());
        assertEquals(new BigDecimal("9.00"), result.getArriveAmount());
    }

    private static void assertSafeReturn(Method method) {
        String returnType = method.getGenericReturnType().getTypeName();
        assertTrue(returnType.contains(MemberBalanceTransferClientResult.class.getName()), returnType);
        assertFalse(returnType.contains("<" + MemberBalanceTransfer.class.getName() + ">"), returnType);
    }

    private static Set<String> fields(Class<?> type) {
        return Arrays.stream(type.getDeclaredFields()).map(Field::getName).collect(Collectors.toSet());
    }
}
