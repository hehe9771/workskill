/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.service.impl;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 角色解析映射单元测试
 */
class FinanceRoleResolveServiceImplTest {

    private final FinanceRoleResolveServiceImpl service = new FinanceRoleResolveServiceImpl();

    @Test
    void beneficiaryCodesForAllocRole_serviceProvider() {
        List<String> codes = service.beneficiaryCodesForAllocRole("DIRECT_SERVICE_PROVIDER");
        assertEquals(List.of("providerB"), codes);
    }

    @Test
    void beneficiaryCodesForAllocRole_promoter() {
        List<String> codes = service.beneficiaryCodesForAllocRole("DIRECT_ALLIANCE");
        assertEquals(List.of("providerA", "custom_stationmaster", "custom_meng"), codes);
    }

    @Test
    void beneficiaryCodesForAllocRole_provinceAgent() {
        List<String> codes = service.beneficiaryCodesForAllocRole("PROVINCE_AGENT");
        assertEquals(List.of("agentProvince"), codes);
    }

    @Test
    void beneficiaryCodesForAllocRole_unknown() {
        List<String> codes = service.beneficiaryCodesForAllocRole("UNKNOWN");
        assertTrue(codes.isEmpty());
    }

    @Test
    void allocRoleCodesForBeneficiary_coversIncomeRoles() {
        assertEquals(List.of("DIRECT_ALLIANCE", "DIRECT_REFERRER", "REFERRER_FIXED",
                        "providerA", "custom_stationmaster", "custom_meng"),
                service.allocRoleCodesForBeneficiary("custom_meng"));
        assertEquals(List.of("DELIVERY_STATION", "deliveryStation"),
                service.allocRoleCodesForBeneficiary("deliveryStation"));
        assertEquals(List.of("PARENT_SERVICE_PROVIDER", "BIND_SERVICE_PROVIDER", "DIRECT_SERVICE_PROVIDER", "providerB"),
                service.allocRoleCodesForBeneficiary("providerB"));
        assertEquals(List.of("DISTRICT_AGENT", "agentDistrict"),
                service.allocRoleCodesForBeneficiary("agentDistrict"));
        assertEquals(List.of("CITY_AGENT", "agentCity"), service.allocRoleCodesForBeneficiary("agentCity"));
        assertEquals(List.of("PROVINCE_AGENT", "agentProvince"),
                service.allocRoleCodesForBeneficiary("agentProvince"));
        assertEquals(List.of("INVESTMENT_CENTER", "investment"),
                service.allocRoleCodesForBeneficiary("investment"));
        assertEquals(List.of("WAREHOUSE", "deliveryWarehouse"),
                service.allocRoleCodesForBeneficiary("deliveryWarehouse"));
        assertTrue(service.allocRoleCodesForBeneficiary("unknown").isEmpty());
    }

    @Test
    void beneficiaryCodesForAllocRole_acceptsSignInBeneficiaryCode() {
        assertEquals(List.of("providerB"), service.beneficiaryCodesForAllocRole("providerB"));
        assertEquals(List.of("providerA", "custom_stationmaster", "custom_meng"),
                service.beneficiaryCodesForAllocRole("custom_stationmaster"));
    }

    @Test
    void beneficiaryCodesForAllocRole_acceptsLowercaseServicerCode() {
        assertEquals(List.of("providerB"), service.beneficiaryCodesForAllocRole("providerb"));
        assertEquals(List.of("deliveryStation"), service.beneficiaryCodesForAllocRole("deliverystation"));
        assertEquals(List.of("providerA", "custom_stationmaster", "custom_meng"),
                service.beneficiaryCodesForAllocRole("providera"));
    }
}
