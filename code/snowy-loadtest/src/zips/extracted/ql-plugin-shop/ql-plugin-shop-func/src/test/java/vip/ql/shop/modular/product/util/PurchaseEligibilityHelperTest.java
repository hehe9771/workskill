package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PurchaseEligibilityHelperTest {

    @Test
    void allAllowsAnyone() {
        assertTrue(PurchaseEligibilityHelper.isAllowed("ALL", null));
        assertTrue(PurchaseEligibilityHelper.isAllowed("", "SERVICE_PROVIDER"));
    }

    @Test
    void providerBOnlyServiceProvider() {
        assertTrue(PurchaseEligibilityHelper.isAllowed("providerB",
                MemberIdentityTagEnum.SERVICE_PROVIDER.getValue()));
        assertFalse(PurchaseEligibilityHelper.isAllowed("providerB",
                MemberIdentityTagEnum.SHAREHOLDER.getValue()));
    }

    @Test
    void stationmasterCodesAllowAllianceLeader() {
        assertTrue(PurchaseEligibilityHelper.isAllowed("custom_stationmaster",
                MemberIdentityTagEnum.ALLIANCE_LEADER.getValue()));
        assertTrue(PurchaseEligibilityHelper.isAllowed("providerB,custom_stationmaster",
                MemberIdentityTagEnum.ALLIANCE_LEADER.getValue()));
        assertTrue(PurchaseEligibilityHelper.isAllowed("custom_stationmaster",
                MemberIdentityTagEnum.PROMOTER.getValue()));
        assertTrue(PurchaseEligibilityHelper.isAllowed("custom_meng",
                MemberIdentityTagEnum.ALLIANCE_LEADER.getValue()));
        assertTrue(PurchaseEligibilityHelper.isAllowed("providerA",
                MemberIdentityTagEnum.ALLIANCE_LEADER.getValue()));
        assertFalse(PurchaseEligibilityHelper.isAllowed("custom_stationmaster",
                MemberIdentityTagEnum.SERVICE_PROVIDER.getValue()));
    }

    @Test
    void legacyServiceAllianceOnly() {
        assertTrue(PurchaseEligibilityHelper.isAllowed("SERVICE_ALLIANCE_ONLY",
                MemberIdentityTagEnum.SERVICE_PROVIDER.getValue()));
        assertTrue(PurchaseEligibilityHelper.isAllowed("SERVICE_ALLIANCE_ONLY",
                MemberIdentityTagEnum.DELIVERY_STATION.getValue()));
        assertFalse(PurchaseEligibilityHelper.isAllowed("SERVICE_ALLIANCE_ONLY",
                MemberIdentityTagEnum.SHAREHOLDER.getValue()));
    }

    @Test
    void buildCrowdLabel() {
        assertEquals("全部", PurchaseEligibilityHelper.buildCrowdLabel("ALL", null));
        assertEquals("仅限：服务商", PurchaseEligibilityHelper.buildCrowdLabel("providerB",
                Map.of("providerB", "服务商")::get));
    }

    @Test
    void benefitLevelRequiresUserLevelAtLeastProductMinimum() {
        assertFalse(PurchaseEligibilityHelper.isBenefitLevelAllowed("V3", "V4"));
        assertTrue(PurchaseEligibilityHelper.isBenefitLevelAllowed("V4", "V4"));
        assertTrue(PurchaseEligibilityHelper.isBenefitLevelAllowed("V5", "V4"));
        assertTrue(PurchaseEligibilityHelper.isBenefitLevelAllowed("V10", "V6"));
        assertFalse(PurchaseEligibilityHelper.isBenefitLevelAllowed("V6", "V10"));
    }

    @Test
    void emptyBenefitLevelIsZeroAndBlankMinimumAllowsPurchase() {
        assertFalse(PurchaseEligibilityHelper.isBenefitLevelAllowed(null, "V1"));
        assertTrue(PurchaseEligibilityHelper.isBenefitLevelAllowed(null, null));
        assertTrue(PurchaseEligibilityHelper.isBenefitLevelAllowed("", ""));
        assertFalse(PurchaseEligibilityHelper.isBenefitLevelAllowed("V5", "VIP"));
    }
}
