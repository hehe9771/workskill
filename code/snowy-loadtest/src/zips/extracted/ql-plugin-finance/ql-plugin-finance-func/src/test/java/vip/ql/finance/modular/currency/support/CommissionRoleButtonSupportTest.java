package vip.ql.finance.modular.currency.support;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommissionRoleButtonSupportTest {

    @Test
    void ordinaryMemberMatchesUserOnly() {
        assertTrue(CommissionRoleButtonSupport.allows(List.of("USER"), "USER"));
        assertFalse(CommissionRoleButtonSupport.allows(List.of("USER"), "providerB"));
        assertFalse(CommissionRoleButtonSupport.allows(List.of(), "USER"));
    }

    @Test
    void servicerMatchesItsOwnCode() {
        assertTrue(CommissionRoleButtonSupport.allows(List.of("providerB"), "providerB"));
        assertFalse(CommissionRoleButtonSupport.allows(List.of("providerB"), "custom_stationmaster"));
    }

    @Test
    void allianceAndServicerConvertWholeCommission() {
        assertTrue(CommissionRoleButtonSupport.convertsFullCommission("providerB"));
        assertTrue(CommissionRoleButtonSupport.convertsFullCommission("providerA"));
        assertTrue(CommissionRoleButtonSupport.convertsFullCommission("custom_stationmaster"));
        assertTrue(CommissionRoleButtonSupport.convertsFullCommission("custom_meng"));
        assertFalse(CommissionRoleButtonSupport.convertsFullCommission("USER"));
        assertFalse(CommissionRoleButtonSupport.convertsFullCommission("deliveryStation"));
    }

    @Test
    void allianceAliasesShareOneSelection() {
        assertTrue(CommissionRoleButtonSupport.allows(List.of("custom_stationmaster"), "providerA"));
        assertTrue(CommissionRoleButtonSupport.allows(List.of("custom_meng"), "custom_stationmaster"));
        assertFalse(CommissionRoleButtonSupport.allows(List.of("custom_stationmaster"), "providerB"));
    }
}
