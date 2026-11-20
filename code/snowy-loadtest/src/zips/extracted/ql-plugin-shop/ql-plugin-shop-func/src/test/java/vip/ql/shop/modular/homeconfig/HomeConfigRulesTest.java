package vip.ql.shop.modular.homeconfig;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.homeconfig.support.HomeConfigRules;

import static org.junit.jupiter.api.Assertions.*;

class HomeConfigRulesTest {

    @Test
    void blankType_ok() {
        assertDoesNotThrow(() -> HomeConfigRules.validateLink(null, null, null, null, null));
        assertDoesNotThrow(() -> HomeConfigRules.validateLink(" ", null, null, null, null));
    }

    @Test
    void page_requiresPath() {
        CommonException ex = assertThrows(CommonException.class,
                () -> HomeConfigRules.validateLink("PAGE", " ", null, null, null));
        assertTrue(ex.getMessage().contains("本小程序路径不能为空"));
        assertDoesNotThrow(() -> HomeConfigRules.validateLink("PAGE", "/pages/index/index", null, null, null));
    }

    @Test
    void miniProgram_requiresAppIdAndPath() {
        assertThrows(CommonException.class,
                () -> HomeConfigRules.validateLink("MINIPROGRAM", null, "wx123", null, null));
        assertThrows(CommonException.class,
                () -> HomeConfigRules.validateLink("MINIPROGRAM", null, null, "pages/a", null));
        assertDoesNotThrow(() -> HomeConfigRules.validateLink("MINIPROGRAM", null, "wx123", "pages/a", null));
    }

    @Test
    void h5_requiresUrl() {
        assertThrows(CommonException.class,
                () -> HomeConfigRules.validateLink("H5", null, null, null, " "));
        assertDoesNotThrow(() -> HomeConfigRules.validateLink("H5", null, null, null, "https://a.com"));
    }

    @Test
    void unknownType_rejected() {
        CommonException ex = assertThrows(CommonException.class,
                () -> HomeConfigRules.validateLink("HALF", null, null, null, null));
        assertTrue(ex.getMessage().contains("跳转类型不支持"));
    }

    @Test
    void weight_defaultsToZero() {
        assertEquals(0, HomeConfigRules.weight(null));
        assertEquals(-3, HomeConfigRules.weight(-3));
    }

    @Test
    void status_defaultsEnable_andRejectsOther() {
        assertEquals("ENABLE", HomeConfigRules.status(null));
        assertEquals("ENABLE", HomeConfigRules.status(" ENABLE "));
        assertEquals("DISABLE", HomeConfigRules.status("DISABLE"));
        CommonException ex = assertThrows(CommonException.class, () -> HomeConfigRules.status("ON"));
        assertTrue(ex.getMessage().contains("状态不正确"));
    }
}
