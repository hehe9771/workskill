/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.service.impl;

import org.junit.jupiter.api.Test;
import vip.ql.finance.modular.revenue.result.FinanceRevenueView;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.member.modular.user.entity.MemberClientUser;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FinanceRevenueProfileFillTest {

    @Test
    void usesSnapshotWhenLocalUserMissing() {
        FinanceRevenueView view = new FinanceRevenueView();
        MemberProfileSnapshot ext = new MemberProfileSnapshot();
        ext.setCid(900000123);
        ext.setName("张三");
        ext.setIdentityTag("SHAREHOLDER");
        ext.setRoleCodesJson("[{\"beneficiaryCode\":\"shareholder\"},{\"beneficiaryCode\":\"cofounder\"}]");
        ext.setSpecialIdentity("shareholder");

        FinanceRevenueServiceImpl.applyBeneficiaryProfile(view, null, ext);

        assertEquals(900000123, view.getCid());
        assertEquals("张三", view.getUserName());
        assertEquals("股东", view.getIdentityTagName());
        assertEquals(ext.getRoleCodesJson(), view.getRoleCodesJson());
        assertEquals("shareholder", view.getSpecialIdentity());
    }

    @Test
    void prefersRealNameThenNickname() {
        FinanceRevenueView view = new FinanceRevenueView();
        MemberClientUser user = new MemberClientUser();
        user.setCid(88);
        user.setNickname("昵称");

        FinanceRevenueServiceImpl.applyBeneficiaryProfile(view, user, null);

        assertEquals(88, view.getCid());
        assertEquals("昵称", view.getUserName());
    }
}
